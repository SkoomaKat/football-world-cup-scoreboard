package io.github.skoomakat.scoreboard;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class MatchTest {

    private static final Team MEXICO = new Team("Mexico");
    private static final Team CANADA = new Team("Canada");

    @Test
    void teamCannotPlayAgainstItself() {
        assertThatThrownBy(() -> match(MEXICO, new Team("mexico")))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void involvesHomeAndAwayTeams() {
        Match match = match(MEXICO, CANADA);

        assertThat(match.involves(MEXICO)).isTrue();
        assertThat(match.involves(CANADA)).isTrue();
        assertThat(match.involves(new Team("Spain"))).isFalse();
    }

    private static Match match(Team homeTeam, Team awayTeam) {
        return new Match(MatchId.random(), homeTeam, awayTeam, Score.ZERO, 0);
    }
}
