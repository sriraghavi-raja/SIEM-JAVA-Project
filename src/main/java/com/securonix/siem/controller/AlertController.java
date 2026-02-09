package com.securonix.siem.controller;

import com.securonix.siem.model.Alert;
import com.securonix.siem.repository.AlertRepository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/alerts")
@Slf4j
public class AlertController {
    
    @Autowired
    private AlertRepository alertRepository;
    
    /**
     * GET /api/alerts - Get all alerts
     */
    @GetMapping
    public ResponseEntity<List<Alert>> getAllAlerts() {
        log.info("Fetching all alerts");
        List<Alert> alerts = alertRepository.findAll();
        return ResponseEntity.ok(alerts);
    }
    
    /**
     * GET /api/alerts/unacknowledged - Get unacknowledged alerts
     */
    @GetMapping("/unacknowledged")
    public ResponseEntity<List<Alert>> getUnacknowledgedAlerts() {
        log.info("Fetching unacknowledged alerts");
        List<Alert> alerts = alertRepository.findByAcknowledgedFalse();
        return ResponseEntity.ok(alerts);
    }
    
    /**
     * GET /api/alerts/severity/{severity} - Get alerts by severity
     */
    @GetMapping("/severity/{severity}")
    public ResponseEntity<List<Alert>> getAlertsBySeverity(@PathVariable String severity) {
        log.info("Fetching alerts with severity: {}", severity);
        
        try {
            Alert.Severity sev = Alert.Severity.valueOf(severity.toUpperCase());
            List<Alert> alerts = alertRepository.findBySeverity(sev);
            return ResponseEntity.ok(alerts);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().build();
        }
    }
    
    /**
     * GET /api/alerts/user/{username} - Get alerts for specific user
     */
    @GetMapping("/user/{username}")
    public ResponseEntity<List<Alert>> getAlertsByUser(@PathVariable String username) {
        log.info("Fetching alerts for user: {}", username);
        List<Alert> alerts = alertRepository.findByUsername(username);
        return ResponseEntity.ok(alerts);
    }
    
    /**
     * GET /api/alerts/recent - Get recent alerts (last 24 hours)
     */
    @GetMapping("/recent")
    public ResponseEntity<List<Alert>> getRecentAlerts() {
        log.info("Fetching recent alerts");
        LocalDateTime yesterday = LocalDateTime.now().minusDays(1);
        List<Alert> alerts = alertRepository.findByDetectedAtAfter(yesterday);
        return ResponseEntity.ok(alerts);
    }
    
    /**
     * PUT /api/alerts/{id}/acknowledge - Acknowledge an alert
     */
    @PutMapping("/{id}/acknowledge")
    public ResponseEntity<Alert> acknowledgeAlert(@PathVariable Long id) {
        log.info("Acknowledging alert: {}", id);
        
        return alertRepository.findById(id)
            .map(alert -> {
                alert.setAcknowledged(true);
                Alert updated = alertRepository.save(alert);
                return ResponseEntity.ok(updated);
            })
            .orElse(ResponseEntity.notFound().build());
    }
    
    /**
     * GET /api/alerts/stats - Get alert statistics
     */
    @GetMapping("/stats")
    public ResponseEntity<Map<String, Object>> getAlertStats() {
        log.info("Fetching alert statistics");
        
        long total = alertRepository.count();
        long unacknowledged = alertRepository.findByAcknowledgedFalse().size();
        long critical = alertRepository.findBySeverity(Alert.Severity.CRITICAL).size();
        long high = alertRepository.findBySeverity(Alert.Severity.HIGH).size();
        
        Map<String, Object> stats = Map.of(
            "total", total,
            "unacknowledged", unacknowledged,
            "critical", critical,
            "high", high
        );
        
        return ResponseEntity.ok(stats);
    }
    
    /**
     * DELETE /api/alerts/{id} - Delete an alert
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteAlert(@PathVariable Long id) {
        log.info("Deleting alert: {}", id);
        
        if (alertRepository.existsById(id)) {
            alertRepository.deleteById(id);
            return ResponseEntity.noContent().build();
        }
        
        return ResponseEntity.notFound().build();
    }
}
