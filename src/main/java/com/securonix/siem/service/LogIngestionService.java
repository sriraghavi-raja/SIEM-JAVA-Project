package com.securonix.siem.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.securonix.siem.model.SecurityEvent;
import com.securonix.siem.repository.SecurityEventRepository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.concurrent.BlockingQueue;

@Service
@Slf4j
public class LogIngestionService {
    
    @Autowired
    private SecurityEventRepository eventRepository;
    
    private final ObjectMapper objectMapper = new ObjectMapper();
    private final DateTimeFormatter dateFormatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
    
    /**
     * Ingest logs from CSV file
     * Format: timestamp,username,action,ip,status,country,resource
     */
    public int ingestCsvLogs(String filePath) {
        log.info("Starting CSV log ingestion from: {}", filePath);
        int count = 0;
        
        try (BufferedReader reader = new BufferedReader(new FileReader(filePath))) {
            String line;
            boolean isFirstLine = true;
            
            while ((line = reader.readLine()) != null) {
                // Skip header
                if (isFirstLine) {
                    isFirstLine = false;
                    continue;
                }
                
                if (line.trim().isEmpty()) {
                    continue;
                }
                
                try {
                    SecurityEvent event = parseCsvLine(line);
                    eventRepository.save(event);
                    count++;
                    
                    if (count % 100 == 0) {
                        log.debug("Processed {} events", count);
                    }
                } catch (Exception e) {
                    log.error("Error parsing CSV line: {}", line, e);
                }
            }
            
            log.info("Successfully ingested {} events from CSV", count);
        } catch (IOException e) {
            log.error("Error reading CSV file: {}", filePath, e);
        }
        
        return count;
    }
    
    /**
     * Ingest logs from JSON file
     * Format: Array of JSON objects with event properties
     */
    public int ingestJsonLogs(String filePath) {
        log.info("Starting JSON log ingestion from: {}", filePath);
        int count = 0;
        
        try (BufferedReader reader = new BufferedReader(new FileReader(filePath))) {
            String line;
            
            while ((line = reader.readLine()) != null) {
                if (line.trim().isEmpty()) {
                    continue;
                }
                
                try {
                    SecurityEvent event = parseJsonLine(line);
                    eventRepository.save(event);
                    count++;
                    
                    if (count % 100 == 0) {
                        log.debug("Processed {} events", count);
                    }
                } catch (Exception e) {
                    log.error("Error parsing JSON line: {}", line, e);
                }
            }
            
            log.info("Successfully ingested {} events from JSON", count);
        } catch (IOException e) {
            log.error("Error reading JSON file: {}", filePath, e);
        }
        
        return count;
    }
    
    /**
     * Ingest logs to a queue for real-time processing (multithreading)
     */
    public void ingestLogsToQueue(String filePath, BlockingQueue<SecurityEvent> queue, String format) {
        log.info("Starting real-time log ingestion from: {}", filePath);
        
        try (BufferedReader reader = new BufferedReader(new FileReader(filePath))) {
            String line;
            boolean isFirstLine = format.equalsIgnoreCase("csv");
            
            while ((line = reader.readLine()) != null) {
                // Skip CSV header
                if (isFirstLine) {
                    isFirstLine = false;
                    continue;
                }
                
                if (line.trim().isEmpty()) {
                    continue;
                }
                
                try {
                    SecurityEvent event;
                    if (format.equalsIgnoreCase("csv")) {
                        event = parseCsvLine(line);
                    } else {
                        event = parseJsonLine(line);
                    }
                    
                    // Add to queue for processing
                    queue.put(event);
                    
                } catch (Exception e) {
                    log.error("Error parsing line: {}", line, e);
                }
            }
            
            log.info("Finished reading log file");
        } catch (IOException e) {
            log.error("Error reading file: {}", filePath, e);
        }
    }
    
    /**
     * Parse CSV line
     * Format: timestamp,username,action,ip,status,country,resource
     */
    private SecurityEvent parseCsvLine(String line) {
        String[] parts = line.split(",");
        
        LocalDateTime timestamp = LocalDateTime.parse(parts[0].trim(), dateFormatter);
        String username = parts[1].trim();
        String action = parts[2].trim();
        String ip = parts[3].trim();
        String status = parts[4].trim();
        
        SecurityEvent event = new SecurityEvent(timestamp, username, action, ip, status);
        
        if (parts.length > 5) {
            event.setCountry(parts[5].trim());
        }
        if (parts.length > 6) {
            event.setResource(parts[6].trim());
        }
        
        return event;
    }
    
    /**
     * Parse JSON line
     * Format: {"timestamp":"2026-02-09 10:00:00","username":"john","action":"LOGIN",...}
     */
    private SecurityEvent parseJsonLine(String line) throws IOException {
        JsonNode node = objectMapper.readTree(line);
        
        LocalDateTime timestamp = LocalDateTime.parse(
            node.get("timestamp").asText(), dateFormatter);
        String username = node.get("username").asText();
        String action = node.get("action").asText();
        String ip = node.get("ip").asText();
        String status = node.get("status").asText();
        
        SecurityEvent event = new SecurityEvent(timestamp, username, action, ip, status);
        
        if (node.has("country")) {
            event.setCountry(node.get("country").asText());
        }
        if (node.has("resource")) {
            event.setResource(node.get("resource").asText());
        }
        
        return event;
    }
    
    /**
     * Get all unprocessed events from database
     */
    public List<SecurityEvent> getUnprocessedEvents() {
        return eventRepository.findByProcessedFalse();
    }
}
