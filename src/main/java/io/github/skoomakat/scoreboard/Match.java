package io.github.skoomakat.scoreboard;

/**
 * A match on the scoreboard.
 */
public record Match(MatchId id, Team homeTeam, Team awayTeam, Score score) {

    /**
     * Returns a copy of this match with the given score.
     */
    public Match withScore(Score newScore) {
        return new Match(id, homeTeam, awayTeam, newScore);
    }
}
