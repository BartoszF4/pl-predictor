package com.bartoszf4.plpredictor.match;

import java.time.Instant;

public record MatchResponse(
        Long id,
        String homeTeam,
        String awayTeam,
        Instant kickoff,
        Integer homeGoals,
        Integer awayGoals) {

    static MatchResponse from(Match match) {
        return new MatchResponse(
                match.getId(),
                match.getHomeTeam(),
                match.getAwayTeam(),
                match.getKickoff(),
                match.getHomeGoals(),
                match.getAwayGoals());
    }
}