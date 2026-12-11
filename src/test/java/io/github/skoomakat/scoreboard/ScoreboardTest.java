package io.github.skoomakat.scoreboard;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.stream.IntStream;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class ScoreboardTest {

    private static final int GAMES = 1_000;

    private final Scoreboard scoreboard = Scoreboard.inMemory();

    @Test
    void inMemoryScoreboardStartsEmpty() {
        assertThat(scoreboard.getSummary()).isEmpty();
    }

    @Test
    void inMemoryScoreboardPlaysAMatchFromStartToFinish() {
        MatchId match = scoreboard.startGame("Mexico", "Canada");
        scoreboard.updateScore(match, 0, 5);
        assertThat(scoreboard.getSummary()).extracting(Match::score).containsExactly(new Score(0, 5));

        scoreboard.finishGame(match);

        assertThat(scoreboard.getSummary()).isEmpty();
    }

    @Test
    void gamesStartedFromManyThreadsAreAllOnTheScoreboard() {
        try (ExecutorService executor = Executors.newVirtualThreadPerTaskExecutor()) {
            IntStream.range(0, GAMES).forEach(game ->
                    executor.submit(() -> scoreboard.startGame("Home " + game, "Away " + game)));
        }

        assertThat(scoreboard.getSummary())
                .hasSize(GAMES)
                .extracting(Match::startSequence)
                .doesNotHaveDuplicates();
    }
}
