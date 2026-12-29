package com.bartoszf4.plpredictor.scoring;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class PointsCalculatorTest {

    private final PointsCalculator calculator = new PointsCalculator();

    @Test
    void givesThreePointsForExactScore() {
        assertEquals(3, calculator.calculate(new Score(2, 1), new Score(2, 1)));
    }

    @Test
    void givesOnePointForCorrectWinner() {
        assertEquals(1, calculator.calculate(new Score(1, 0), new Score(3, 1)));
    }

    @Test
    void givesOnePointForCorrectDraw() {
        assertEquals(1, calculator.calculate(new Score(0, 0), new Score(2, 2)));
    }

    @Test
    void givesNoPointsForWrongOutcome() {
        assertEquals(0, calculator.calculate(new Score(2, 0), new Score(0, 1)));
    }

    @Test
    void rejectsNegativeGoals() {
        assertThrows(IllegalArgumentException.class, () -> new Score(-1, 0));
    }
}