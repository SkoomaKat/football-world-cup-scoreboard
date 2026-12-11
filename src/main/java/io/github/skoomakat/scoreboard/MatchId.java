package io.github.skoomakat.scoreboard;

import java.util.UUID;

/**
 * Identifies one match on the scoreboard.
 */
public record MatchId(UUID value) {

    static MatchId random() {
        return new MatchId(UUID.randomUUID());
    }
}
