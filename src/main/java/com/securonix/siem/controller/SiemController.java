package com.securonix.siem.controller;

import com.securonix.siem.service.LogIngestionService;
import com.securonix.siem.service.SiemThreadingService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/siem")
@Slf4j
public class SiemController {
    
    @Autowired
    private LogIngestionService logIngestionService;
    
    @Autowired
    private SiemThreadingService threadingService;
    
    /**
     * POST /api/siem/ingest - Ingest logs from a file
     */
    @PostMapping("/ingest")
    public ResponseEntity<Map<String, Object>> ingestLogs(
            @RequestParam String filePath,
            @RequestParam(defaultValue = "csv") String format) {
        
        log.info("Ingesting logs from: {} (format: {})", filePath, format);
        
        int count;
        if (format.equalsIgnoreCase("csv")) {
            count = logIngestionService.ingestCsvLogs(filePath);
        } else if (format.equalsIgnoreCase("json")) {
            count = logIngestionService.ingestJsonLogs(filePath);
        } else {
            return ResponseEntity.badRequest()
                .body(Map.of("error", "Invalid format. Use 'csv' or 'json'"));
        }
        
        return ResponseEntity.ok(Map.of(
            "message", "Logs ingested successfully",
            "eventsIngested", count,
            "format", format
        ));
    }
    
    /**
     * POST /api/siem/start-multithreading - Start multithreaded processing
     */
    @PostMapping("/start-multithreading")
    public ResponseEntity<Map<String, String>> startMultithreading(
            @RequestParam String filePath,
            @RequestParam(defaultValue = "csv") String format) {
        
        log.info("Starting multithreaded processing for: {}", filePath);
        
        if (threadingService.isActive()) {
            return ResponseEntity.badRequest()
                .body(Map.of("error", "Multithreading already active"));
        }
        
        threadingService.startMultithreadedProcessing(filePath, format);
        
        return ResponseEntity.ok(Map.of(
            "message", "Multithreaded processing started",
            "filePath", filePath
        ));
    }
    
    /**
     * POST /api/siem/stop-multithreading - Stop multithreaded processing
     */
    @PostMapping("/stop-multithreading")
    public ResponseEntity<Map<String, String>> stopMultithreading() {
        log.info("Stopping multithreaded processing");
        
        threadingService.shutdown();
        
        return ResponseEntity.ok(Map.of("message", "Multithreaded processing stopped"));
    }
    
    /**
     * GET /api/siem/status - Get SIEM system status
     */
    @GetMapping("/status")
    public ResponseEntity<Map<String, Object>> getStatus() {
        log.info("Fetching SIEM status");
        
        Map<String, Object> status = Map.of(
            "status", "running",
            "multithreadingActive", threadingService.isActive(),
            "queueSize", threadingService.getQueueSize()
        );
        
        return ResponseEntity.ok(status);
    }
    
    /**
     * GET /api/siem/health - Health check endpoint
     */
    @GetMapping("/health")
    public ResponseEntity<Map<String, String>> healthCheck() {
        return ResponseEntity.ok(Map.of(
            "status", "UP",
            "service", "Security Event Log Analyzer"
        ));
    }
}
