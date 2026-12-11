package io.github.skoomakat.scoreboard;

import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * Keeps the live matches in memory. Not thread-safe.
 */
final class LiveScoreboard implements Scoreboard {

    private static final Comparator<Match> SUMMARY_ORDER =
            Comparator.comparingInt((Match match) -> match.score().total()).reversed()
                    .thenComparing(Comparator.comparingLong(Match::startSequence).reversed());

    private final Map<MatchId, Match> matches = new HashMap<>();
    private long nextStartSequence;

    @Override
    public MatchId startGame(String homeTeam, String awayTeam) {
        Team home = new Team(homeTeam);
        Team away = new Team(awayTeam);
        requireNotPlaying(home);
        requireNotPlaying(away);

        Match match = new Match(MatchId.random(), home, away, Score.ZERO, nextStartSequence++);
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
        return matches.values().stream()
                .sorted(SUMMARY_ORDER)
                .toList();
    }

    private void requireNotPlaying(Team team) {
        if (matches.values().stream().anyMatch(match -> match.involves(team))) {
            throw new TeamAlreadyPlayingException(team);
        }
    }

    private Match findMatch(MatchId id) {
        return Optional.ofNullable(matches.get(id))
                .orElseThrow(() -> new MatchNotFoundException(id));
    }
}
