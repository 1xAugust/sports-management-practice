package com.sports.management.match.model;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "match_audits")
public class MatchAudit {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "match_id", nullable = false)
    private Match match;
    @Column(nullable = false)
    private String eventType;
    @Column(nullable = false)
    private LocalDateTime createdAt;

    protected MatchAudit() {}
    public MatchAudit(Match match, String eventType) {
        this.match = match;
        this.eventType = eventType;
        this.createdAt = LocalDateTime.now();
    }
    public Long getId() { return id; }
    public Match getMatch() { return match; }
    public String getEventType() { return eventType; }
    public LocalDateTime getCreatedAt() { return createdAt; }
}
