package com.securonix.siem.service;

import com.securonix.siem.model.Alert;
import com.securonix.siem.model.SecurityEvent;
import com.securonix.siem.repository.AlertRepository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.concurrent.*;

/**
 * Multithreading Service using ExecutorService
 * Three threads:
 * 1. Log Reader Thread - Reads logs from file
 * 2. Event Processor Thread - Processes events
 * 3. Alert Generator Thread - Generates and manages alerts
 */
@Service
@Slf4j
public class SiemThreadingService {
    
    @Autowired
    private LogIngestionService logIngestionService;
    
    @Autowired
    private EventProcessorService eventProcessorService;
    
    @Autowired
    private AlertRepository alertRepository;
    
    private ExecutorService executorService;
    private final BlockingQueue<SecurityEvent> eventQueue = new LinkedBlockingQueue<>();
    
    /**
     * Start multithreaded log processing
     */
    public void startMultithreadedProcessing(String logFilePath, String format) {
        log.info("Starting multithreaded SIEM processing...");
        
        // Create thread pool with 3 threads
        executorService = Executors.newFixedThreadPool(3);
        
        // Thread 1: Log Reader
        executorService.submit(new LogReaderTask(logFilePath, format));
        
        // Thread 2: Event Processor
        executorService.submit(new EventProcessorTask());
        
        // Thread 3: Alert Generator
        executorService.submit(new AlertGeneratorTask());
        
        log.info("All threads started successfully");
    }
    
    /**
     * Shutdown threading service
     */
    public void shutdown() {
        log.info("Shutting down threading service...");
        
        try {
            // Send poison pill to stop processor
            SecurityEvent shutdownEvent = new SecurityEvent();
            shutdownEvent.setAction("SHUTDOWN");
            eventQueue.put(shutdownEvent);
            
            executorService.shutdown();
            if (!executorService.awaitTermination(30, TimeUnit.SECONDS)) {
                executorService.shutdownNow();
            }
        } catch (InterruptedException e) {
            executorService.shutdownNow();
            Thread.currentThread().interrupt();
        }
        
        log.info("Threading service stopped");
    }
    
    /**
     * Task 1: Log Reader - Reads logs from file and adds to queue
     */
    private class LogReaderTask implements Runnable {
        private final String filePath;
        private final String format;
        
        public LogReaderTask(String filePath, String format) {
            this.filePath = filePath;
            this.format = format;
        }
        
        @Override
        public void run() {
            log.info("Log Reader Thread started - Reading from: {}", filePath);
            
            try {
                logIngestionService.ingestLogsToQueue(filePath, eventQueue, format);
                
                // Send poison pill when done
                SecurityEvent shutdownEvent = new SecurityEvent();
                shutdownEvent.setAction("SHUTDOWN");
                eventQueue.put(shutdownEvent);
                
            } catch (Exception e) {
                log.error("Error in Log Reader Thread", e);
            }
            
            log.info("Log Reader Thread finished");
        }
    }
    
    /**
     * Task 2: Event Processor - Processes events from queue
     */
    private class EventProcessorTask implements Runnable {
        
        @Override
        public void run() {
            log.info("Event Processor Thread started");
            
            try {
                while (true) {
                    SecurityEvent event = eventQueue.take(); // Blocking
                    
                    // Check for shutdown signal
                    if (event.getAction() != null && event.getAction().equals("SHUTDOWN")) {
                        log.info("Event Processor received shutdown signal");
                        break;
                    }
                    
                    // Process event
                    eventProcessorService.processEvent(event);
                    
                }
            } catch (InterruptedException e) {
                log.error("Event Processor Thread interrupted", e);
                Thread.currentThread().interrupt();
            }
            
            log.info("Event Processor Thread finished");
        }
    }
    
    /**
     * Task 3: Alert Generator - Periodically checks and reports alerts
     */
    private class AlertGeneratorTask implements Runnable {
        
        @Override
        public void run() {
            log.info("Alert Generator Thread started");
            
            try {
                while (!Thread.currentThread().isInterrupted()) {
                    // Sleep for 5 seconds between checks
                    Thread.sleep(5000);
                    
                    // Check for new alerts
                    List<Alert> unacknowledgedAlerts = alertRepository.findByAcknowledgedFalse();
                    
                    if (!unacknowledgedAlerts.isEmpty()) {
                        log.warn("========================================");
                        log.warn("ALERT SUMMARY - {} unacknowledged alerts", 
                            unacknowledgedAlerts.size());
                        
                        for (Alert alert : unacknowledgedAlerts) {
                            log.warn("[{}] {} - {} - {}", 
                                alert.getSeverity(),
                                alert.getAlertType(),
                                alert.getUsername(),
                                alert.getDescription());
                        }
                        log.warn("========================================");
                    }
                    
                    // Check high-risk events
                    List<EventProcessorService.RiskEvent> highRiskEvents = 
                        eventProcessorService.getHighRiskEvents(5);
                    
                    if (!highRiskEvents.isEmpty()) {
                        log.info("High-Risk Events: {}", highRiskEvents.size());
                        for (EventProcessorService.RiskEvent re : highRiskEvents) {
                            log.info("Risk Score: {} - User: {} - Action: {}",
                                re.getRiskScore(),
                                re.getEvent().getUsername(),
                                re.getEvent().getAction());
                        }
                    }
                }
            } catch (InterruptedException e) {
                log.info("Alert Generator Thread interrupted");
                Thread.currentThread().interrupt();
            }
            
            log.info("Alert Generator Thread finished");
        }
    }
    
    /**
     * Get current queue size
     */
    public int getQueueSize() {
        return eventQueue.size();
    }
    
    /**
     * Check if processing is active
     */
    public boolean isActive() {
        return executorService != null && !executorService.isShutdown();
    }
}
