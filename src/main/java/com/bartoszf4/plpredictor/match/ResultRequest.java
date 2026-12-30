package com.bartoszf4.plpredictor.match;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

public record ResultRequest(
        @NotNull @Min(0) @Max(20) Integer homeGoals,
        @NotNull @Min(0) @Max(20) Integer awayGoals) {
}