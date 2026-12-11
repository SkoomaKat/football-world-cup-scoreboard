package io.github.skoomakat.scoreboard;

/**
 * Thrown when an operation names a match that is not on the scoreboard.
 */
public class MatchNotFoundException extends RuntimeException {

    public MatchNotFoundException(MatchId id) {
        super("No live match with id " + id.value());
    }
}
