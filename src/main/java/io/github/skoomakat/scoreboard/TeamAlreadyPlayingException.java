package io.github.skoomakat.scoreboard;

/**
 * Thrown when a match is started for a team that is already playing in a live match.
 */
public class TeamAlreadyPlayingException extends RuntimeException {

    public TeamAlreadyPlayingException(Team team) {
        super(team.name() + " is already playing in a live match");
    }
}
