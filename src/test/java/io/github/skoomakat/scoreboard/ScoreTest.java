package io.github.skoomakat.scoreboard;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class ScoreTest {

    @Test
    void negativeHomeScoreIsRejected() {
        assertThatThrownBy(() -> new Score(-1, 0))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void negativeAwayScoreIsRejected() {
        assertThatThrownBy(() -> new Score(0, -1))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void totalAddsBothScores() {
        assertThat(new Score(10, 2).total()).isEqualTo(12);
    }
}
