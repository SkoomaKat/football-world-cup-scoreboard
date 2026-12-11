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
    void startingWithBlankTeamNameThrows() {
        assertThatThrownBy(() -> scoreboard.startGame(" ", "Canada"))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void startingTeamAgainstItselfThrows() {
        assertThatThrownBy(() -> scoreboard.startGame("Spain", "spain"))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void startingWithHomeTeamAlreadyPlayingThrows() {
        scoreboard.startGame("Spain", "Brazil");

        assertThatThrownBy(() -> scoreboard.startGame("Brazil", "Italy"))
                .isInstanceOf(TeamAlreadyPlayingException.class);
    }

    @Test
    void startingWithAwayTeamAlreadyPlayingThrows() {
        scoreboard.startGame("Spain", "Brazil");

        assertThatThrownBy(() -> scoreboard.startGame("Italy", "Spain"))
                .isInstanceOf(TeamAlreadyPlayingException.class);
    }

    @Test
    void teamAlreadyPlayingIsFoundIgnoringCaseAndSpaces() {
        scoreboard.startGame("Spain", "Brazil");

        assertThatThrownBy(() -> scoreboard.startGame(" spain ", "Italy"))
                .isInstanceOf(TeamAlreadyPlayingException.class);
    }

    @Test
    void rejectedStartLeavesSummaryUnchanged() {
        scoreboard.startGame("Spain", "Brazil");

        assertThatThrownBy(() -> scoreboard.startGame("Italy", "Spain"))
                .isInstanceOf(TeamAlreadyPlayingException.class);
        assertThat(summaryLines()).containsExactly("Spain 0 - Brazil 0");
    }

    @Test
    void teamsCanPlayAgainAfterTheirMatchFinishes() {
        MatchId firstMatch = scoreboard.startGame("Spain", "Brazil");
        scoreboard.finishGame(firstMatch);

        MatchId rematch = scoreboard.startGame("Spain", "Brazil");

        assertThat(rematch).isNotEqualTo(firstMatch);
        assertThat(summaryLines()).containsExactly("Spain 0 - Brazil 0");
    }

    @Test
    void scoreCanGoDownWhenAGoalIsDisallowed() {
        MatchId match = scoreboard.startGame("Mexico", "Canada");
        scoreboard.updateScore(match, 2, 1);

        scoreboard.updateScore(match, 1, 1);

        assertThat(summaryLines()).containsExactly("Mexico 1 - Canada 1");
    }

    @Test
    void negativeScoreIsRejectedAndPreviousScoreIsKept() {
        MatchId match = scoreboard.startGame("Mexico", "Canada");
        scoreboard.updateScore(match, 1, 0);

        assertThatThrownBy(() -> scoreboard.updateScore(match, -1, 0))
                .isInstanceOf(IllegalArgumentException.class);
        assertThat(summaryLines()).containsExactly("Mexico 1 - Canada 0");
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

    @Test
    void summaryShowsHighestTotalScoreFirst() {
        play("Mexico", 1, "Canada", 0);
        play("Spain", 2, "Brazil", 1);

        assertThat(summaryLines()).containsExactly(
                "Spain 2 - Brazil 1",
                "Mexico 1 - Canada 0");
    }

    @Test
    void summaryShowsMostRecentlyStartedFirstWhenTotalsAreEqual() {
        play("Mexico", 1, "Canada", 1);
        play("Spain", 2, "Brazil", 0);

        assertThat(summaryLines()).containsExactly(
                "Spain 2 - Brazil 0",
                "Mexico 1 - Canada 1");
    }

    @Test
    void summaryMatchesTheExampleInTheBrief() {
        play("Mexico", 0, "Canada", 5);
        play("Spain", 10, "Brazil", 2);
        play("Germany", 2, "France", 2);
        play("Uruguay", 6, "Italy", 6);
        play("Argentina", 3, "Australia", 1);

        assertThat(summaryLines()).containsExactly(
                "Uruguay 6 - Italy 6",
                "Spain 10 - Brazil 2",
                "Mexico 0 - Canada 5",
                "Argentina 3 - Australia 1",
                "Germany 2 - France 2");
    }

    @Test
    void summaryIsNotChangedByLaterUpdates() {
        MatchId match = scoreboard.startGame("Mexico", "Canada");
        List<Match> summary = scoreboard.getSummary();

        scoreboard.updateScore(match, 1, 0);

        assertThat(summary).extracting(Match::score).containsExactly(Score.ZERO);
    }

    @Test
    void summaryCannotBeModified() {
        scoreboard.startGame("Mexico", "Canada");
        List<Match> summary = scoreboard.getSummary();

        assertThatThrownBy(summary::clear)
                .isInstanceOf(UnsupportedOperationException.class);
    }

    private void play(String homeTeam, int homeScore, String awayTeam, int awayScore) {
        MatchId match = scoreboard.startGame(homeTeam, awayTeam);
        scoreboard.updateScore(match, homeScore, awayScore);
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
