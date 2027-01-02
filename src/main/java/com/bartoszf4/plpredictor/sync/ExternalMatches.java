package com.bartoszf4.plpredictor.sync;

import java.time.Instant;
import java.util.List;

record ExternalMatches(List<ExternalMatch> matches) {

    record ExternalMatch(Long id, Instant utcDate, String status, Team homeTeam, Team awayTeam, ExternalScore score) {
    }

    record Team(String shortName) {
    }

    record ExternalScore(Goals fullTime) {
    }

    record Goals(Integer home, Integer away) {
    }
}