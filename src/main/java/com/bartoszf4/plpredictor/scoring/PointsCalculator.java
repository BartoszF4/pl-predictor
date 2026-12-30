package com.bartoszf4.plpredictor.scoring;

import org.springframework.stereotype.Component;

@Component
public class PointsCalculator {

    private static final int EXACT_SCORE_POINTS = 3;
    private static final int OUTCOME_POINTS = 1;

    public int calculate(Score prediction, Score result) {
        if (prediction.equals(result)) {
            return EXACT_SCORE_POINTS;
        }
        if (prediction.outcome() == result.outcome()) {
            return OUTCOME_POINTS;
        }
        return 0;
    }
}