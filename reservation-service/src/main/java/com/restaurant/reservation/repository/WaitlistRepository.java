package com.restaurant.reservation.repository;

import com.restaurant.reservation.entity.Waitlist;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface WaitlistRepository extends JpaRepository<Waitlist, Long> {
    List<Waitlist> findByTableIdOrderByPositionAsc(String tableId);
    Optional<Waitlist> findByCustomerIdAndTableId(String customerId, String tableId);
    
    @Query("SELECT MAX(w.position) FROM Waitlist w WHERE w.tableId = :tableId")
    Integer findMaxPositionByTableId(String tableId);
}


