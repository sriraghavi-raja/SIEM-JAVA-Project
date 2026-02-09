package com.securonix.siem.service;

import com.securonix.siem.model.Alert;
import com.securonix.siem.model.SecurityEvent;
import com.securonix.siem.model.UserRiskScore;
import com.securonix.siem.repository.AlertRepository;
import com.securonix.siem.repository.SecurityEventRepository;
import com.securonix.siem.repository.UserRiskScoreRepository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * Threat Detection Engine with Multiple Rules
 */
@Service
@Slf4j
public class ThreatDetectionService {
    
    @Autowired
    private SecurityEventRepository eventRepository;
    
    @Autowired
    private AlertRepository alertRepository;
    
    @Autowired
    private UserRiskScoreRepository riskScoreRepository;
    
    private static final int FAILED_LOGIN_THRESHOLD = 5;
    private static final int TIME_WINDOW_MINUTES = 10;
    
    /**
     * Analyze event and detect threats
     */
    public void analyzeEvent(SecurityEvent event) {
        // Rule 1: Multiple Failed Logins
        checkMultipleFailedLogins(event);
        
        // Rule 2: Geographic Anomaly
        checkGeographicAnomaly(event);
        
        // Rule 3: Privilege Escalation
        checkPrivilegeEscalation(event);
        
        // Rule 4: Unusual IP
        checkUnusualIp(event);
        
        // Update user risk score
        updateUserRiskScore(event);
    }
    
    /**
     * Rule 1: Detect multiple failed login attempts
     * 5 failed logins in 10 minutes → ALERT
     */
    private void checkMultipleFailedLogins(SecurityEvent event) {
        if (!event.getAction().contains("LOGIN") || !event.getStatus().equals("FAILED")) {
            return;
        }
        
        String username = event.getUsername();
        LocalDateTime cutoff = LocalDateTime.now().minusMinutes(TIME_WINDOW_MINUTES);
        
        Long failedCount = eventRepository.countByUsernameAndStatusAndTimestampAfter(
            username, "FAILED", cutoff);
        
        if (failedCount >= FAILED_LOGIN_THRESHOLD) {
            log.warn("THREAT DETECTED: Multiple failed logins for user: {} (Count: {})", 
                username, failedCount);
            
            createAlert(
                username,
                Alert.AlertType.MULTIPLE_FAILED_LOGINS,
                Alert.Severity.HIGH,
                String.format("%d failed login attempts in %d minutes from IP: %s",
                    failedCount, TIME_WINDOW_MINUTES, event.getIpAddress()),
                50
            );
        }
    }
    
    /**
     * Rule 2: Detect geographic anomalies
     * Login from 2 different countries within short time
     */
    private void checkGeographicAnomaly(SecurityEvent event) {
        if (!event.getAction().contains("LOGIN") || event.getCountry() == null) {
            return;
        }
        
        String username = event.getUsername();
        
        // Get user's countries from database
        List<SecurityEvent> userEvents = eventRepository.findByUsername(username);
        Set<String> countries = new HashSet<>();
        for (SecurityEvent e : userEvents) {
            if (e.getCountry() != null) {
                countries.add(e.getCountry());
            }
        }
        
        if (countries.size() >= 2) {
            log.warn("THREAT DETECTED: Geographic anomaly for user: {} - Countries: {}", 
                username, countries);
            
            createAlert(
                username,
                Alert.AlertType.GEO_ANOMALY,
                Alert.Severity.CRITICAL,
                String.format("Login detected from multiple countries: %s", countries),
                70
            );
        }
    }
    
    /**
     * Rule 3: Detect privilege escalation attempts
     * Normal user accessing admin resources
     */
    private void checkPrivilegeEscalation(SecurityEvent event) {
        if (event.getAction().contains("ADMIN") || 
            (event.getResource() != null && event.getResource().toLowerCase().contains("admin"))) {
            
            // Check if user has admin role (simplified check)
            if (!event.getUsername().toLowerCase().contains("admin")) {
                log.warn("THREAT DETECTED: Privilege escalation attempt by user: {}", 
                    event.getUsername());
                
                createAlert(
                    event.getUsername(),
                    Alert.AlertType.PRIVILEGE_ESCALATION,
                    Alert.Severity.CRITICAL,
                    String.format("Unauthorized access to admin resource: %s from IP: %s",
                        event.getResource(), event.getIpAddress()),
                    80
                );
            }
        }
    }
    
    /**
     * Rule 4: Detect unusual/unknown IP addresses
     */
    private void checkUnusualIp(SecurityEvent event) {
        String ip = event.getIpAddress();
        String username = event.getUsername();
        
        // Check if IP is marked as suspicious
        if (ip.contains("suspicious") || ip.contains("unknown") || ip.startsWith("0.0.0")) {
            log.warn("THREAT DETECTED: Login from suspicious IP: {} for user: {}", 
                ip, username);
            
            createAlert(
                username,
                Alert.AlertType.UNUSUAL_IP,
                Alert.Severity.MEDIUM,
                String.format("Login from suspicious IP address: %s", ip),
                40
            );
        }
        
        // Check if IP is new for this user
        List<SecurityEvent> userEvents = eventRepository.findByUsername(username);
        Set<String> userIps = new HashSet<>();
        for (SecurityEvent e : userEvents) {
            userIps.add(e.getIpAddress());
        }
        if (userIps.size() > 3) {
            log.info("User {} has logged in from multiple IPs: {}", username, userIps.size());
        }
    }
    
    /**
     * Create and save an alert
     */
    private void createAlert(String username, Alert.AlertType type, Alert.Severity severity,
                            String description, int riskScore) {
        Alert alert = new Alert(username, type, severity, description, riskScore);
        alertRepository.save(alert);
        
        log.info("Alert created: {} - {} for user: {}", type, severity, username);
    }
    
    /**
     * Update user risk score based on event
     */
    private void updateUserRiskScore(SecurityEvent event) {
        String username = event.getUsername();
        
        UserRiskScore riskScore = riskScoreRepository.findByUsername(username)
            .orElse(new UserRiskScore(username));
        
        // Update last known location
        riskScore.setLastKnownIp(event.getIpAddress());
        if (event.getCountry() != null) {
            riskScore.setLastKnownCountry(event.getCountry());
        }
        
        // Increment risk based on event type
        if (event.getStatus().equals("FAILED")) {
            riskScore.setFailedLoginCount(riskScore.getFailedLoginCount() + 1);
            riskScore.incrementRiskScore(10); // Failed login = +10
        }
        
        if (event.getStatus().equals("UNAUTHORIZED")) {
            riskScore.setUnauthorizedAccessCount(riskScore.getUnauthorizedAccessCount() + 1);
            riskScore.incrementRiskScore(20); // Unauthorized = +20
        }
        
        if (event.getAction().contains("ADMIN")) {
            riskScore.setPrivilegeEscalationCount(riskScore.getPrivilegeEscalationCount() + 1);
            riskScore.incrementRiskScore(30); // Admin access = +30
        }
        
        riskScoreRepository.save(riskScore);
        
        log.debug("Updated risk score for {}: {} ({})", 
            username, riskScore.getRiskScore(), riskScore.getRiskLevel());
    }
    
    /**
     * Get all unacknowledged alerts
     */
    public long getUnacknowledgedAlertCount() {
        return alertRepository.count() - 
               alertRepository.findByAcknowledgedFalse().size();
    }
}
