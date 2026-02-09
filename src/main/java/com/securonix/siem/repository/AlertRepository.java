package com.securonix.siem.repository;

import com.securonix.siem.model.Alert;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface AlertRepository extends JpaRepository<Alert, Long> {
    
    List<Alert> findByUsername(String username);
    
    List<Alert> findBySeverity(Alert.Severity severity);
    
    List<Alert> findByAcknowledgedFalse();
    
    List<Alert> findByDetectedAtAfter(LocalDateTime timestamp);
    
    Long countByUsernameAndAcknowledgedFalse(String username);
}
