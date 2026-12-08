package com.sports.management.match.repository;

import com.sports.management.match.model.MatchAudit;
import org.springframework.data.jpa.repository.JpaRepository;

public interface MatchAuditRepository extends JpaRepository<MatchAudit, Long> {
    long countByMatchId(Long matchId);
    void deleteByMatchId(Long matchId);
}
