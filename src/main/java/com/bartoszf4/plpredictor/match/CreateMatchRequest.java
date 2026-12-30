package com.bartoszf4.plpredictor.match;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.time.Instant;

public record CreateMatchRequest(
        @NotBlank String homeTeam,
        @NotBlank String awayTeam,
        @NotNull Instant kickoff) {
}