package io.github.skoomakat.scoreboard;

import java.util.Locale;
import java.util.Objects;

/**
 * A team playing in a match. The name is trimmed and kept as given for display,
 * but two teams are equal when their names match ignoring case.
 */
public record Team(String name) {

    public Team {
        Objects.requireNonNull(name, "Team name must not be null");
        name = name.strip();
        if (name.isEmpty()) {
            throw new IllegalArgumentException("Team name must not be blank");
        }
    }

    @Override
    public boolean equals(Object other) {
        return other instanceof Team team && comparisonKey().equals(team.comparisonKey());
    }

    @Override
    public int hashCode() {
        return comparisonKey().hashCode();
    }

    private String comparisonKey() {
        return name.toLowerCase(Locale.ROOT);
    }
}
