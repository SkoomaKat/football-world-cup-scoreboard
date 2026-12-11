package io.github.skoomakat.scoreboard;

import java.util.List;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class LiveScoreboardTest {

    private final Scoreboard scoreboard = new LiveScoreboard();

    @Test
    void startedGameAppearsInSummaryWithZeroScore() {
        scoreboard.startGame("Mexico", "Canada");

        assertThat(summaryLines()).containsExactly("Mexico 0 - Canada 0");
    }

    @Test
    void updatedScoreAppearsInSummary() {
        MatchId match = scoreboard.startGame("Mexico", "Canada");

        scoreboard.updateScore(match, 0, 5);

        assertThat(summaryLines()).containsExactly("Mexico 0 - Canada 5");
    }

    @Test
    void updatingUnknownMatchThrows() {
        MatchId unknown = MatchId.random();

        assertThatThrownBy(() -> scoreboard.updateScore(unknown, 1, 0))
                .isInstanceOf(MatchNotFoundException.class);
    }

    @Test
    void finishedGameIsRemovedFromSummary() {
        MatchId mexicoCanada = scoreboard.startGame("Mexico", "Canada");
        scoreboard.startGame("Spain", "Brazil");

        scoreboard.finishGame(mexicoCanada);

        assertThat(summaryLines()).containsExactly("Spain 0 - Brazil 0");
    }

    @Test
    void finishingUnknownMatchThrows() {
        MatchId unknown = MatchId.random();

        assertThatThrownBy(() -> scoreboard.finishGame(unknown))
                .isInstanceOf(MatchNotFoundException.class);
    }

    @Test
    void finishingAlreadyFinishedMatchThrows() {
        MatchId match = scoreboard.startGame("Mexico", "Canada");
        scoreboard.finishGame(match);

        assertThatThrownBy(() -> scoreboard.finishGame(match))
                .isInstanceOf(MatchNotFoundException.class);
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
