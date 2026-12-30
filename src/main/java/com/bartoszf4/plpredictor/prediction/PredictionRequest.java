package com.bartoszf4.plpredictor.prediction;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

public record PredictionRequest(
        @NotNull @Min(0) @Max(20) Integer homeGoals,
        @NotNull @Min(0) @Max(20) Integer awayGoals) {
}