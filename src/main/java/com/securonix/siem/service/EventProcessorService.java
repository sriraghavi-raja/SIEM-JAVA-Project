package com.securonix.siem.service;

import com.securonix.siem.model.SecurityEvent;
import com.securonix.siem.repository.SecurityEventRepository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.*;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.PriorityBlockingQueue;

/**
 * Event Processor using Data Structures:
 * - HashMap<User, List<Event>> for user event tracking
 * - Queue<Event> for real-time event processing
 * - PriorityQueue for high-risk events
 */
@Service
@Slf4j
public class EventProcessorService {
    
    @Autowired
    private SecurityEventRepository eventRepository;
    
    // HashMap: Store events by user for fast lookup
    private final Map<String, List<SecurityEvent>> userEventMap = new ConcurrentHashMap<>();
    
    // Queue: For real-time event processing
    private final BlockingQueue<SecurityEvent> eventQueue = new LinkedBlockingQueue<>();
    
    // PriorityQueue: High-risk events sorted by risk score
    private final PriorityBlockingQueue<RiskEvent> highRiskQueue = new PriorityBlockingQueue<>(
        100, 
        (e1, e2) -> Integer.compare(e2.getRiskScore(), e1.getRiskScore())
    );
    
    /**
     * Process a single event
     */
    public void processEvent(SecurityEvent event) {
        log.debug("Processing event for user: {}", event.getUsername());
        
        // Add to user event map
        userEventMap.computeIfAbsent(event.getUsername(), k -> new ArrayList<>()).add(event);
        
        // Check if event is high-risk
        int riskScore = calculateEventRiskScore(event);
        if (riskScore >= 20) {
            highRiskQueue.offer(new RiskEvent(event, riskScore));
            log.warn("High-risk event detected: {} - Risk Score: {}", event.getAction(), riskScore);
        }
        
        // Mark as processed
        event.setProcessed(true);
        eventRepository.save(event);
    }
    
    /**
     * Process events from queue (used in multithreading)
     */
    public void processEventsFromQueue() {
        log.info("Event processor thread started");
        
        try {
            while (true) {
                SecurityEvent event = eventQueue.take(); // Blocking call
                
                // Check for poison pill (shutdown signal)
                if (event.getAction().equals("SHUTDOWN")) {
                    log.info("Received shutdown signal");
                    break;
                }
                
                processEvent(event);
            }
        } catch (InterruptedException e) {
            log.error("Event processor interrupted", e);
            Thread.currentThread().interrupt();
        }
        
        log.info("Event processor thread stopped");
    }
    
    /**
     * Get event queue for adding events
     */
    public BlockingQueue<SecurityEvent> getEventQueue() {
        return eventQueue;
    }
    
    /**
     * Get events for a specific user
     */
    public List<SecurityEvent> getUserEvents(String username) {
        return userEventMap.getOrDefault(username, new ArrayList<>());
    }
    
    /**
     * Get events for a user within a time window
     */
    public List<SecurityEvent> getUserEventsInTimeWindow(String username, int minutesBack) {
        List<SecurityEvent> events = userEventMap.get(username);
        if (events == null) {
            return new ArrayList<>();
        }
        
        LocalDateTime cutoff = LocalDateTime.now().minusMinutes(minutesBack);
        List<SecurityEvent> recentEvents = new ArrayList<>();
        
        for (SecurityEvent event : events) {
            if (event.getTimestamp().isAfter(cutoff)) {
                recentEvents.add(event);
            }
        }
        
        return recentEvents;
    }
    
    /**
     * Count failed logins for a user in a time window
     */
    public long countFailedLogins(String username, int minutesBack) {
        List<SecurityEvent> events = getUserEventsInTimeWindow(username, minutesBack);
        
        return events.stream()
            .filter(e -> e.getAction().contains("LOGIN") && e.getStatus().equals("FAILED"))
            .count();
    }
    
    /**
     * Get unique IPs for a user
     */
    public Set<String> getUserIpAddresses(String username) {
        List<SecurityEvent> events = userEventMap.get(username);
        if (events == null) {
            return new HashSet<>();
        }
        
        Set<String> ips = new HashSet<>();
        for (SecurityEvent event : events) {
            ips.add(event.getIpAddress());
        }
        
        return ips;
    }
    
    /**
     * Get unique countries for a user
     */
    public Set<String> getUserCountries(String username) {
        List<SecurityEvent> events = userEventMap.get(username);
        if (events == null) {
            return new HashSet<>();
        }
        
        Set<String> countries = new HashSet<>();
        for (SecurityEvent event : events) {
            if (event.getCountry() != null) {
                countries.add(event.getCountry());
            }
        }
        
        return countries;
    }
    
    /**
     * Get high-risk events
     */
    public List<RiskEvent> getHighRiskEvents(int limit) {
        List<RiskEvent> events = new ArrayList<>();
        
        for (int i = 0; i < limit && !highRiskQueue.isEmpty(); i++) {
            RiskEvent event = highRiskQueue.poll();
            if (event != null) {
                events.add(event);
            }
        }
        
        return events;
    }
    
    /**
     * Calculate risk score for an event
     */
    private int calculateEventRiskScore(SecurityEvent event) {
        int score = 0;
        
        // Failed login
        if (event.getStatus().equals("FAILED") && event.getAction().contains("LOGIN")) {
            score += 10;
        }
        
        // Admin/privileged access
        if (event.getAction().contains("ADMIN") || event.getResource() != null && 
            event.getResource().contains("admin")) {
            score += 30;
        }
        
        // Unauthorized
        if (event.getStatus().equals("UNAUTHORIZED")) {
            score += 20;
        }
        
        // Unknown IP (simple check)
        if (event.getIpAddress().startsWith("unknown") || event.getIpAddress().contains("suspicious")) {
            score += 20;
        }
        
        return score;
    }
    
    /**
     * Clear all in-memory data (for testing)
     */
    public void clearCache() {
        userEventMap.clear();
        eventQueue.clear();
        highRiskQueue.clear();
    }
    
    /**
     * Inner class for risk-scored events
     */
    public static class RiskEvent {
        private final SecurityEvent event;
        private final int riskScore;
        
        public RiskEvent(SecurityEvent event, int riskScore) {
            this.event = event;
            this.riskScore = riskScore;
        }
        
        public SecurityEvent getEvent() {
            return event;
        }
        
        public int getRiskScore() {
            return riskScore;
        }
    }
}
