package com.sports.management.tournament.model;
import jakarta.persistence.*;
import java.time.Instant;

@Entity
@Table(name="registrations",uniqueConstraints={
    @UniqueConstraint(name="uq_registration_request",columnNames={"owner_username","request_key"}),
    @UniqueConstraint(name="uq_registration_athlete_tournament",columnNames={"athlete_id","tournament_id"})
})
public class Registration {
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
    @Column(nullable=false,updatable=false) private String ownerUsername;
    @ManyToOne(fetch=FetchType.LAZY,optional=false)
    @JoinColumn(name="tournament_id",nullable=false,updatable=false)
    private Tournament tournament;
    @Column(nullable=false) private String status;
    @Column(nullable=false,updatable=false) private Instant createdAt;
    @Version private Long version;
    @Column(name="athlete_id",updatable=false) private Long athleteId;
    @Column(name="request_key",length=100,updatable=false) private String requestKey;
    public Long getAthleteId(){return athleteId;}
    public Registration(String ownerUsername,Tournament tournament,Long athleteId,String requestKey){
        this(ownerUsername,tournament);this.athleteId=athleteId;this.requestKey=requestKey;
    }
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
