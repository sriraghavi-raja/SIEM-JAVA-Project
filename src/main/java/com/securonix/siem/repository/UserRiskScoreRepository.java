package com.securonix.siem.repository;

import com.securonix.siem.model.UserRiskScore;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface UserRiskScoreRepository extends JpaRepository<UserRiskScore, Long> {
    
    Optional<UserRiskScore> findByUsername(String username);
    
    List<UserRiskScore> findByRiskLevel(UserRiskScore.RiskLevel riskLevel);
    
    List<UserRiskScore> findByRiskScoreGreaterThan(Integer score);
}
