package io.github.skoomakat.scoreboard;

import java.util.List;

/**
 * A live scoreboard for the matches currently being played.
 */
public interface Scoreboard {

    /**
     * Starts a new match with a 0-0 score and adds it to the scoreboard.
     *
     * @return the id to use when updating or finishing this match
     */
    MatchId startGame(String homeTeam, String awayTeam);

    /**
     * Replaces the score of a live match with the given absolute score.
     *
     * @throws MatchNotFoundException if no live match has this id
     */
    void updateScore(MatchId id, int homeScore, int awayScore);

    /**
     * Removes a live match from the scoreboard.
     *
     * @throws MatchNotFoundException if no live match has this id
     */
    void finishGame(MatchId id);

    /**
     * Returns the live matches, highest total score first. Matches with the same total
     * are listed with the most recently started first.
     * The list is an unmodifiable snapshot: later changes to the scoreboard do not affect it.
     */
    List<Match> getSummary();
}
