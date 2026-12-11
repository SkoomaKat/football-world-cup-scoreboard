package io.github.skoomakat.scoreboard;

import java.util.List;
import java.util.Objects;

/**
 * Makes another scoreboard thread-safe by letting only one call through at a time.
 */
final class SynchronizedScoreboard implements Scoreboard {

    private final Scoreboard scoreboard;

    SynchronizedScoreboard(Scoreboard scoreboard) {
        this.scoreboard = Objects.requireNonNull(scoreboard);
    }

    @Override
    public synchronized MatchId startGame(String homeTeam, String awayTeam) {
        return scoreboard.startGame(homeTeam, awayTeam);
    }

    @Override
    public synchronized void updateScore(MatchId id, int homeScore, int awayScore) {
        scoreboard.updateScore(id, homeScore, awayScore);
    }

    @Override
    public synchronized void finishGame(MatchId id) {
        scoreboard.finishGame(id);
    }

    @Override
    public synchronized List<Match> getSummary() {
        return scoreboard.getSummary();
    }
}
