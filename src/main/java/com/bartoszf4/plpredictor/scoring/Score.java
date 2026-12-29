package com.bartoszf4.plpredictor.scoring;

public record Score(int home, int away) {

    public Score {
        if (home < 0 || away < 0) {
            throw new IllegalArgumentException("Goals cannot be negative");
        }
    }

    int outcome() {
        return Integer.compare(home, away);
    }
}