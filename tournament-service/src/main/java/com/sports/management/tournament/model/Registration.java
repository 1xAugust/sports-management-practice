package com.sports.management.tournament.model;
import jakarta.persistence.*;
import java.time.Instant;

@Entity
@Table(name="registrations")
public class Registration {
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
    @Column(nullable=false,updatable=false) private String ownerUsername;
    @ManyToOne(fetch=FetchType.LAZY,optional=false)
    @JoinColumn(name="tournament_id",nullable=false,updatable=false)
    private Tournament tournament;
    @Column(nullable=false) private String status;
    @Column(nullable=false,updatable=false) private Instant createdAt;
    @Version private Long version;
    protected Registration(){}
    public Registration(String ownerUsername,Tournament tournament){
        this.ownerUsername=ownerUsername; this.tournament=tournament;
        this.status="PENDING"; this.createdAt=Instant.now();
    }
    public Long getId(){return id;}
    public String getOwnerUsername(){return ownerUsername;}
    public Long getTournamentId(){return tournament.getId();}
    public String getStatus(){return status;}
    public Instant getCreatedAt(){return createdAt;}
    public void confirm(){status="CONFIRMED";}
    public void cancel(){status="CANCELLED";}
}
