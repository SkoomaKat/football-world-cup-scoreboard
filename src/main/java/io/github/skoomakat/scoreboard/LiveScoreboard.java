package io.github.skoomakat.scoreboard;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Keeps the live matches in memory. Not thread-safe.
 */
final class LiveScoreboard implements Scoreboard {

    private final Map<MatchId, Match> matches = new HashMap<>();

    @Override
    public MatchId startGame(String homeTeam, String awayTeam) {
        Match match = new Match(MatchId.random(), new Team(homeTeam), new Team(awayTeam), Score.ZERO);
        matches.put(match.id(), match);
        return match.id();
    }

    @Override
    public List<Match> getSummary() {
        return List.copyOf(matches.values());
    }
}
