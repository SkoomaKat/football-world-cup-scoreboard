package io.github.skoomakat.scoreboard;

import java.util.List;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class LiveScoreboardTest {

    private final Scoreboard scoreboard = new LiveScoreboard();

    @Test
    void startedGameAppearsInSummaryWithZeroScore() {
        scoreboard.startGame("Mexico", "Canada");

        assertThat(summaryLines()).containsExactly("Mexico 0 - Canada 0");
    }

    private List<String> summaryLines() {
        return scoreboard.getSummary().stream()
                .map(LiveScoreboardTest::line)
                .toList();
    }

    private static String line(Match match) {
        return "%s %d - %s %d".formatted(
                match.homeTeam().name(), match.score().home(),
                match.awayTeam().name(), match.score().away());
    }
}
