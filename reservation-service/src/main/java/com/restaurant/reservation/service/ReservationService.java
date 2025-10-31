package com.restaurant.reservation.service;

import com.restaurant.reservation.client.TableServiceClient;
import com.restaurant.reservation.dto.ReservationRequest;
import com.restaurant.reservation.dto.ReservationResponse;
import com.restaurant.reservation.entity.Reservation;
import com.restaurant.reservation.entity.Waitlist;
import com.restaurant.reservation.repository.ReservationRepository;
import com.restaurant.reservation.strategy.PreferenceMatcher;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Slf4j
public class ReservationService {
    private final ReservationRepository reservationRepository;
    private final WaitlistService waitlistService;
    private final TableServiceClient tableServiceClient;
    private final PreferenceMatcher preferenceMatcher;

    private static final String RESERVATION_TYPE_RESERVE = "reserve";
    private static final String RESERVATION_TYPE_CANCEL = "cancel";
    private static final String STATUS_ACTIVE = "ACTIVE";
    private static final String STATUS_CANCELLED = "CANCELLED";
    private static final String STATUS_SUCCESS = "success";
    private static final String STATUS_WAITLISTED = "waitlisted";

    @Transactional
    public ReservationResponse processReservation(ReservationRequest request) {
        log.info("Processing reservation request: type={}, tableId={}, customerId={}", 
                request.getReservationType(), request.getTableId(), request.getCustomerId());

        String reservationType = request.getReservationType().toLowerCase();
        
        if (RESERVATION_TYPE_RESERVE.equals(reservationType)) {
            return createReservation(request);
        } else if (RESERVATION_TYPE_CANCEL.equals(reservationType)) {
            return cancelReservation(request);
        } else {
            throw new IllegalArgumentException("Invalid reservation type");
        }
    }

    @Transactional
    private ReservationResponse createReservation(ReservationRequest request) {
        String tableId = request.getTableId();
        String customerId = request.getCustomerId();

        // Get table availability from Table Service
        var tableDTO = tableServiceClient.getTableById(tableId);

        if (Boolean.TRUE.equals(tableDTO.getAvailable())) {
            // Table is available - create reservation
            String reservationId = generateReservationId();
            Reservation reservation = Reservation.builder()
                    .reservationId(reservationId)
                    .tableId(tableId)
                    .customerId(customerId)
                    .status(STATUS_ACTIVE)
                    .preferences(request.getPreferences())
                    .build();

            reservation = reservationRepository.save(reservation);

            // Update table availability
            tableServiceClient.updateTableAvailability(tableId, false);

            log.info("Reservation created: reservationId={}, tableId={}, customerId={}", 
                    reservationId, tableId, customerId);

            return ReservationResponse.builder()
                    .reservationId(reservationId)
                    .status(STATUS_SUCCESS)
                    .tableId(tableId)
                    .waitlistMessage(null)
                    .build();
        } else {
            // Table is not available - add to waitlist
            Waitlist waitlistEntry = waitlistService.addToWaitlist(
                    customerId, tableId, request.getPreferences());
            
            int position = waitlistEntry.getPosition();

            log.info("Customer added to waitlist: customerId={}, tableId={}, position={}", 
                    customerId, tableId, position);

            return ReservationResponse.builder()
                    .reservationId(null)
                    .status(STATUS_WAITLISTED)
                    .tableId(tableId)
                    .waitlistMessage(String.format("You are #%d in the queue.", position))
                    .build();
        }
    }

    @Transactional
    private ReservationResponse cancelReservation(ReservationRequest request) {
        String tableId = request.getTableId();
        String customerId = request.getCustomerId();

        // Find active reservation for this customer and table
        List<Reservation> reservations = reservationRepository.findByTableId(tableId);
        Reservation reservation = reservations.stream()
                .filter(r -> r.getCustomerId().equals(customerId) && STATUS_ACTIVE.equals(r.getStatus()))
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException(
                        "No active reservation found for customer " + customerId + " and table " + tableId));

        // Cancel reservation
        reservation.setStatus(STATUS_CANCELLED);
        reservationRepository.save(reservation);

        // Check waitlist and fulfill next reservation if available
        List<Waitlist> waitlist = waitlistService.getWaitlistByTableId(tableId);
        
        if (!waitlist.isEmpty()) {
            // Find best match based on preferences
            Waitlist bestMatch = preferenceMatcher.findBestMatch(tableId, waitlist);
            
            if (bestMatch != null) {
                // Fulfill reservation for waitlist customer
                String reservationId = generateReservationId();
                Reservation newReservation = Reservation.builder()
                        .reservationId(reservationId)
                        .tableId(tableId)
                        .customerId(bestMatch.getCustomerId())
                        .status(STATUS_ACTIVE)
                        .preferences(bestMatch.getPreferences())
                        .build();
                reservationRepository.save(newReservation);

                // Remove from waitlist
                waitlistService.removeFromWaitlist(bestMatch.getId());

                log.info("Waitlist fulfilled: reservationId={}, tableId={}, customerId={}", 
                        reservationId, tableId, bestMatch.getCustomerId());

                return ReservationResponse.builder()
                        .reservationId(reservationId)
                        .status(STATUS_SUCCESS)
                        .tableId(tableId)
                        .waitlistMessage(null)
                        .build();
            }
        }

        // No waitlist - update table availability
        tableServiceClient.updateTableAvailability(tableId, true);

        log.info("Reservation cancelled: tableId={}, customerId={}, table availability updated", 
                tableId, customerId);

        return ReservationResponse.builder()
                .reservationId(reservation.getReservationId())
                .status(STATUS_SUCCESS)
                .tableId(tableId)
                .waitlistMessage(null)
                .build();
    }

    private String generateReservationId() {
        // Generate reservation ID in format R001, R002, etc.
        int randomNum = Math.abs(UUID.randomUUID().hashCode() % 1000);
        return "R" + String.format("%03d", randomNum);
    }
}
