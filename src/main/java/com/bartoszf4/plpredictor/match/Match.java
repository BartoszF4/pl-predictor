package com.bartoszf4.plpredictor.match;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.time.Instant;

@Entity
@Table(name = "matches")
public class Match {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private Long externalId;

    private String homeTeam;
    private String awayTeam;
    private Instant kickoff;
    private Integer homeGoals;
    private Integer awayGoals;

    protected Match() {
    }

    public Match(String homeTeam, String awayTeam, Instant kickoff) {
        this.homeTeam = homeTeam;
        this.awayTeam = awayTeam;
        this.kickoff = kickoff;
    }

    public Long getId() {
        return id;
    }

    public String getHomeTeam() {
        return homeTeam;
    }

    public String getAwayTeam() {
        return awayTeam;
    }

    public Instant getKickoff() {
        return kickoff;
    }

    public Integer getHomeGoals() {
        return homeGoals;
    }

    public Integer getAwayGoals() {
        return awayGoals;
    }
    public boolean hasStarted() {
        return !kickoff.isAfter(Instant.now());
    }

    public boolean hasResult() {
        return homeGoals != null && awayGoals != null;
    }

    public void setResult(int homeGoals, int awayGoals) {
        this.homeGoals = homeGoals;
        this.awayGoals = awayGoals;
    }
    public Long getExternalId() {
        return externalId;
    }

    public void linkTo(Long externalId) {
        this.externalId = externalId;
    }

    public void reschedule(Instant kickoff) {
        this.kickoff = kickoff;
    }
}