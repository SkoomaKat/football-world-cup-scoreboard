package io.github.skoomakat.scoreboard;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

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
    public void updateScore(MatchId id, int homeScore, int awayScore) {
        Match match = findMatch(id);
        matches.put(id, match.withScore(new Score(homeScore, awayScore)));
    }

    @Override
    public void finishGame(MatchId id) {
        Match match = findMatch(id);
        matches.remove(match.id());
    }

    @Override
    public List<Match> getSummary() {
        return List.copyOf(matches.values());
    }

    private Match findMatch(MatchId id) {
        return Optional.ofNullable(matches.get(id))
                .orElseThrow(() -> new MatchNotFoundException(id));
    }
}
