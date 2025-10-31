package com.restaurant.reservation.service;

import com.restaurant.reservation.entity.Waitlist;
import com.restaurant.reservation.repository.WaitlistRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
public class WaitlistService {
    private final WaitlistRepository waitlistRepository;

    @Transactional
    public Waitlist addToWaitlist(String customerId, String tableId, List<String> preferences) {
        log.debug("Adding customer {} to waitlist for table {}", customerId, tableId);
        
        // Check if customer is already on waitlist for this table
        waitlistRepository.findByCustomerIdAndTableId(customerId, tableId)
                .ifPresent(existing -> {
                    throw new IllegalStateException("Customer already on waitlist for this table");
                });

        // Get next position
        Integer maxPosition = waitlistRepository.findMaxPositionByTableId(tableId);
        int nextPosition = (maxPosition == null) ? 1 : maxPosition + 1;

        Waitlist waitlistEntry = Waitlist.builder()
                .customerId(customerId)
                .tableId(tableId)
                .preferences(preferences)
                .position(nextPosition)
                .build();

        Waitlist saved = waitlistRepository.save(waitlistEntry);
        log.info("Customer {} added to waitlist for table {} at position {}", customerId, tableId, nextPosition);
        return saved;
    }

    public List<Waitlist> getWaitlistByTableId(String tableId) {
        return waitlistRepository.findByTableIdOrderByPositionAsc(tableId);
    }

    @Transactional
    public void removeFromWaitlist(Long waitlistId) {
        Waitlist waitlist = waitlistRepository.findById(waitlistId)
                .orElseThrow(() -> new IllegalArgumentException("Waitlist entry not found"));
        
        String tableId = waitlist.getTableId();
        int removedPosition = waitlist.getPosition();
        
        waitlistRepository.deleteById(waitlistId);
        
        // Reorder remaining entries
        List<Waitlist> remaining = waitlistRepository.findByTableIdOrderByPositionAsc(tableId);
        for (int i = 0; i < remaining.size(); i++) {
            Waitlist entry = remaining.get(i);
            if (entry.getPosition() != i + 1) {
                entry.setPosition(i + 1);
                waitlistRepository.save(entry);
            }
        }
        
        log.info("Removed waitlist entry {} for table {}, reordered remaining entries", waitlistId, tableId);
    }

    @Transactional
    public void removeFromWaitlistByCustomerAndTable(String customerId, String tableId) {
        Waitlist waitlist = waitlistRepository.findByCustomerIdAndTableId(customerId, tableId)
                .orElseThrow(() -> new IllegalArgumentException("Waitlist entry not found"));
        removeFromWaitlist(waitlist.getId());
    }
}


