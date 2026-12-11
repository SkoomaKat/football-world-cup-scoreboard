package io.github.skoomakat.scoreboard;

/**
 * The goals scored by the home and away teams.
 */
public record Score(int home, int away) {

    public static final Score ZERO = new Score(0, 0);

    public int total() {
        return home + away;
    }
}
