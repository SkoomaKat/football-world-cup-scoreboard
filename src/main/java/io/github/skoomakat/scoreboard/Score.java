package io.github.skoomakat.scoreboard;

/**
 * The goals scored by the home and away teams. Neither can be negative.
 */
public record Score(int home, int away) {

    public static final Score ZERO = new Score(0, 0);

    public Score {
        if (home < 0 || away < 0) {
            throw new IllegalArgumentException("Scores must not be negative: " + home + "-" + away);
        }
    }

    public int total() {
        return home + away;
    }
}
