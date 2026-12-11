package io.github.skoomakat.scoreboard;

/**
 * A match on the scoreboard.
 *
 * @param startSequence the order in which the match was started; a later match has a higher number
 */
public record Match(MatchId id, Team homeTeam, Team awayTeam, Score score, long startSequence) {

    public Match {
        if (homeTeam.equals(awayTeam)) {
            throw new IllegalArgumentException("A team cannot play against itself: " + homeTeam.name());
        }
    }

    /**
     * Returns whether the given team plays in this match, at home or away.
     */
    public boolean involves(Team team) {
        return homeTeam.equals(team) || awayTeam.equals(team);
    }

    /**
     * Returns a copy of this match with the given score.
     */
    public Match withScore(Score newScore) {
        return new Match(id, homeTeam, awayTeam, newScore, startSequence);
    }
}
