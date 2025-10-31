package com.restaurant.reservation.repository;

import com.restaurant.reservation.entity.Reservation;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ReservationRepository extends JpaRepository<Reservation, Long> {
    Optional<Reservation> findByReservationId(String reservationId);
    List<Reservation> findByCustomerId(String customerId);
    List<Reservation> findByTableId(String tableId);
    List<Reservation> findByTableIdAndStatus(String tableId, String status);
}


