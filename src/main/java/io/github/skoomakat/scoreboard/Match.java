package io.github.skoomakat.scoreboard;

/**
 * A match on the scoreboard.
 */
public record Match(MatchId id, Team homeTeam, Team awayTeam, Score score) {
}
