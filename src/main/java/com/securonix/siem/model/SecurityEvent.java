package com.securonix.siem.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Entity
@Table(name = "security_events")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class SecurityEvent {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Column(nullable = false)
    private LocalDateTime timestamp;
    
    @Column(nullable = false)
    private String username;
    
    @Column(nullable = false)
    private String action;
    
    @Column(nullable = false)
    private String ipAddress;
    
    @Column(nullable = false)
    private String status; // SUCCESS, FAILED, UNAUTHORIZED
    
    private String country;
    
    private String resource;
    
    @Column(nullable = false)
    private boolean processed = false;
    
    @Column(nullable = false)
    private LocalDateTime createdAt = LocalDateTime.now();
    
    public SecurityEvent(LocalDateTime timestamp, String username, String action, 
                        String ipAddress, String status) {
        this.timestamp = timestamp;
        this.username = username;
        this.action = action;
        this.ipAddress = ipAddress;
        this.status = status;
    }
}
