package io.github.skoomakat.scoreboard;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class TeamTest {

    @Test
    void nullNameIsRejected() {
        assertThatThrownBy(() -> new Team(null))
                .isInstanceOf(NullPointerException.class);
    }

    @ParameterizedTest
    @ValueSource(strings = {"", " ", "\t"})
    void blankNameIsRejected(String blankName) {
        assertThatThrownBy(() -> new Team(blankName))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void nameIsTrimmed() {
        assertThat(new Team("  Mexico ").name()).isEqualTo("Mexico");
    }

    @Test
    void nameKeepsItsCasingForDisplay() {
        assertThat(new Team("South Korea").name()).isEqualTo("South Korea");
    }

    @Test
    void teamsWithNamesThatDifferOnlyInCaseAreEqual() {
        assertThat(new Team("spain"))
                .isEqualTo(new Team("Spain"))
                .hasSameHashCodeAs(new Team("SPAIN"));
    }

    @Test
    void teamsWithDifferentNamesAreNotEqual() {
        assertThat(new Team("Spain")).isNotEqualTo(new Team("Brazil"));
    }
}
