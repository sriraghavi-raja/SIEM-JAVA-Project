package com.securonix.siem.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Entity
@Table(name = "alerts")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Alert {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Column(nullable = false)
    private String username;
    
    @Column(nullable = false)
    @Enumerated(EnumType.STRING)
    private AlertType alertType;
    
    @Column(nullable = false)
    @Enumerated(EnumType.STRING)
    private Severity severity;
    
    @Column(length = 1000)
    private String description;
    
    @Column(nullable = false)
    private LocalDateTime detectedAt;
    
    private Integer riskScore;
    
    private String ipAddress;
    
    @Column(nullable = false)
    private boolean acknowledged = false;
    
    public enum AlertType {
        MULTIPLE_FAILED_LOGINS,
        GEO_ANOMALY,
        PRIVILEGE_ESCALATION,
        UNUSUAL_IP,
        BRUTE_FORCE_ATTACK,
        UNAUTHORIZED_ACCESS
    }
    
    public enum Severity {
        LOW,
        MEDIUM,
        HIGH,
        CRITICAL
    }
    
    public Alert(String username, AlertType alertType, Severity severity, 
                 String description, Integer riskScore) {
        this.username = username;
        this.alertType = alertType;
        this.severity = severity;
        this.description = description;
        this.riskScore = riskScore;
        this.detectedAt = LocalDateTime.now();
    }
}
