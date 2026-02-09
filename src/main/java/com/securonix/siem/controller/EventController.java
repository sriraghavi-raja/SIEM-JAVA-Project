package com.securonix.siem.controller;

import com.securonix.siem.model.SecurityEvent;
import com.securonix.siem.repository.SecurityEventRepository;
import com.securonix.siem.service.EventProcessorService;
import com.securonix.siem.service.ThreatDetectionService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/events")
@Slf4j
public class EventController {
    
    @Autowired
    private SecurityEventRepository eventRepository;
    
    @Autowired
    private EventProcessorService eventProcessorService;
    
    @Autowired
    private ThreatDetectionService threatDetectionService;
    
    /**
     * GET /api/events - Get all events
     */
    @GetMapping
    public ResponseEntity<List<SecurityEvent>> getAllEvents(
            @RequestParam(required = false, defaultValue = "100") int limit) {
        log.info("Fetching events (limit: {})", limit);
        
        List<SecurityEvent> events = eventRepository.findAll();
        if (events.size() > limit) {
            events = events.subList(0, limit);
        }
        
        return ResponseEntity.ok(events);
    }
    
    /**
     * GET /api/events/user/{username} - Get events for specific user
     */
    @GetMapping("/user/{username}")
    public ResponseEntity<List<SecurityEvent>> getEventsByUser(@PathVariable String username) {
        log.info("Fetching events for user: {}", username);
        List<SecurityEvent> events = eventRepository.findByUsername(username);
        return ResponseEntity.ok(events);
    }
    
    /**
     * GET /api/events/status/{status} - Get events by status
     */
    @GetMapping("/status/{status}")
    public ResponseEntity<List<SecurityEvent>> getEventsByStatus(@PathVariable String status) {
        log.info("Fetching events with status: {}", status);
        
        List<SecurityEvent> events = eventRepository.findAll().stream()
            .filter(e -> e.getStatus().equalsIgnoreCase(status))
            .toList();
        
        return ResponseEntity.ok(events);
    }
    
    /**
     * GET /api/events/unprocessed - Get unprocessed events
     */
    @GetMapping("/unprocessed")
    public ResponseEntity<List<SecurityEvent>> getUnprocessedEvents() {
        log.info("Fetching unprocessed events");
        List<SecurityEvent> events = eventRepository.findByProcessedFalse();
        return ResponseEntity.ok(events);
    }
    
    /**
     * GET /api/events/stats - Get event statistics
     */
    @GetMapping("/stats")
    public ResponseEntity<Map<String, Object>> getEventStats() {
        log.info("Fetching event statistics");
        
        long total = eventRepository.count();
        long processed = eventRepository.findAll().stream()
            .filter(SecurityEvent::isProcessed)
            .count();
        long failed = eventRepository.findAll().stream()
            .filter(e -> e.getStatus().equals("FAILED"))
            .count();
        
        Map<String, Object> stats = Map.of(
            "total", total,
            "processed", processed,
            "unprocessed", total - processed,
            "failed", failed
        );
        
        return ResponseEntity.ok(stats);
    }
    
    /**
     * POST /api/events/process - Manually trigger event processing
     */
    @PostMapping("/process")
    public ResponseEntity<Map<String, String>> processEvents() {
        log.info("Manually triggering event processing");
        
        List<SecurityEvent> unprocessed = eventRepository.findByProcessedFalse();
        
        for (SecurityEvent event : unprocessed) {
            threatDetectionService.analyzeEvent(event);
            eventProcessorService.processEvent(event);
        }
        
        return ResponseEntity.ok(Map.of(
            "message", "Processing completed",
            "eventsProcessed", String.valueOf(unprocessed.size())
        ));
    }
    
    /**
     * GET /api/events/{id} - Get specific event
     */
    @GetMapping("/{id}")
    public ResponseEntity<SecurityEvent> getEvent(@PathVariable Long id) {
        log.info("Fetching event: {}", id);
        
        return eventRepository.findById(id)
            .map(ResponseEntity::ok)
            .orElse(ResponseEntity.notFound().build());
    }
}
