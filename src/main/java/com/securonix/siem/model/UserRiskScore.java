package com.securonix.siem.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Entity
@Table(name = "user_risk_scores")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class UserRiskScore {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Column(nullable = false, unique = true)
    private String username;
    
    @Column(nullable = false)
    private Integer riskScore = 0;
    
    @Column(nullable = false)
    @Enumerated(EnumType.STRING)
    private RiskLevel riskLevel = RiskLevel.LOW;
    
    private Integer failedLoginCount = 0;
    
    private Integer unauthorizedAccessCount = 0;
    
    private Integer privilegeEscalationCount = 0;
    
    private String lastKnownIp;
    
    private String lastKnownCountry;
    
    @Column(nullable = false)
    private LocalDateTime lastUpdated = LocalDateTime.now();
    
    public enum RiskLevel {
        LOW,      // 0-30
        MEDIUM,   // 31-70
        HIGH,     // 71-100
        CRITICAL  // >100
    }
    
    public UserRiskScore(String username) {
        this.username = username;
        this.riskScore = 0;
        this.riskLevel = RiskLevel.LOW;
    }
    
    public void updateRiskLevel() {
        if (riskScore <= 30) {
            this.riskLevel = RiskLevel.LOW;
        } else if (riskScore <= 70) {
            this.riskLevel = RiskLevel.MEDIUM;
        } else if (riskScore <= 100) {
            this.riskLevel = RiskLevel.HIGH;
        } else {
            this.riskLevel = RiskLevel.CRITICAL;
        }
        this.lastUpdated = LocalDateTime.now();
    }
    
    public void incrementRiskScore(int points) {
        this.riskScore += points;
        updateRiskLevel();
    }
}
