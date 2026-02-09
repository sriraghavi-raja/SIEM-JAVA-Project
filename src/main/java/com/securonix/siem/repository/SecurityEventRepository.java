package com.securonix.siem.repository;

import com.securonix.siem.model.SecurityEvent;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface SecurityEventRepository extends JpaRepository<SecurityEvent, Long> {
    
    List<SecurityEvent> findByUsername(String username);
    
    List<SecurityEvent> findByUsernameAndTimestampBetween(
        String username, LocalDateTime start, LocalDateTime end);
    
    List<SecurityEvent> findByUsernameAndStatus(String username, String status);
    
    List<SecurityEvent> findByProcessedFalse();
    
    Long countByUsernameAndStatusAndTimestampAfter(
        String username, String status, LocalDateTime timestamp);
}
