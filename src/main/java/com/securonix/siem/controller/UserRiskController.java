package com.securonix.siem.controller;

import com.securonix.siem.model.UserRiskScore;
import com.securonix.siem.repository.UserRiskScoreRepository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/users")
@Slf4j
public class UserRiskController {
    
    @Autowired
    private UserRiskScoreRepository riskScoreRepository;
    
    /**
     * GET /api/users/{username}/risk-score - Get risk score for specific user
     */
    @GetMapping("/{username}/risk-score")
    public ResponseEntity<UserRiskScore> getUserRiskScore(@PathVariable String username) {
        log.info("Fetching risk score for user: {}", username);
        
        return riskScoreRepository.findByUsername(username)
            .map(ResponseEntity::ok)
            .orElse(ResponseEntity.notFound().build());
    }
    
    /**
     * GET /api/users/risk-scores - Get all user risk scores
     */
    @GetMapping("/risk-scores")
    public ResponseEntity<List<UserRiskScore>> getAllRiskScores() {
        log.info("Fetching all user risk scores");
        List<UserRiskScore> scores = riskScoreRepository.findAll();
        return ResponseEntity.ok(scores);
    }
    
    /**
     * GET /api/users/high-risk - Get high-risk users
     */
    @GetMapping("/high-risk")
    public ResponseEntity<List<UserRiskScore>> getHighRiskUsers() {
        log.info("Fetching high-risk users");
        List<UserRiskScore> users = riskScoreRepository.findByRiskScoreGreaterThan(70);
        return ResponseEntity.ok(users);
    }
    
    /**
     * GET /api/users/risk-level/{level} - Get users by risk level
     */
    @GetMapping("/risk-level/{level}")
    public ResponseEntity<List<UserRiskScore>> getUsersByRiskLevel(@PathVariable String level) {
        log.info("Fetching users with risk level: {}", level);
        
        try {
            UserRiskScore.RiskLevel riskLevel = UserRiskScore.RiskLevel.valueOf(level.toUpperCase());
            List<UserRiskScore> users = riskScoreRepository.findByRiskLevel(riskLevel);
            return ResponseEntity.ok(users);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().build();
        }
    }
    
    /**
     * GET /api/users/stats - Get user risk statistics
     */
    @GetMapping("/stats")
    public ResponseEntity<Map<String, Object>> getRiskStats() {
        log.info("Fetching risk statistics");
        
        long total = riskScoreRepository.count();
        long low = riskScoreRepository.findByRiskLevel(UserRiskScore.RiskLevel.LOW).size();
        long medium = riskScoreRepository.findByRiskLevel(UserRiskScore.RiskLevel.MEDIUM).size();
        long high = riskScoreRepository.findByRiskLevel(UserRiskScore.RiskLevel.HIGH).size();
        long critical = riskScoreRepository.findByRiskLevel(UserRiskScore.RiskLevel.CRITICAL).size();
        
        Map<String, Object> stats = Map.of(
            "totalUsers", total,
            "lowRisk", low,
            "mediumRisk", medium,
            "highRisk", high,
            "criticalRisk", critical
        );
        
        return ResponseEntity.ok(stats);
    }
    
    /**
     * PUT /api/users/{username}/reset-score - Reset user risk score
     */
    @PutMapping("/{username}/reset-score")
    public ResponseEntity<UserRiskScore> resetRiskScore(@PathVariable String username) {
        log.info("Resetting risk score for user: {}", username);
        
        return riskScoreRepository.findByUsername(username)
            .map(score -> {
                score.setRiskScore(0);
                score.setFailedLoginCount(0);
                score.setUnauthorizedAccessCount(0);
                score.setPrivilegeEscalationCount(0);
                score.updateRiskLevel();
                UserRiskScore updated = riskScoreRepository.save(score);
                return ResponseEntity.ok(updated);
            })
            .orElse(ResponseEntity.notFound().build());
    }
}
