# Football World Cup Scoreboard

A small in-memory Java library that shows the matches currently being played and their scores.

It supports four operations:

1. **Start a game:** the match is added to the scoreboard with a 0-0 score.
2. **Update a score:** the caller gives the new absolute score for both teams.
3. **Finish a game:** the match is removed from the scoreboard.
4. **Get a summary:** the live matches, highest total score first. Matches with the same total
   are listed with the most recently started first.

## Build and test

Requires JDK 21 or newer and Maven 3.9 or newer.

```shell
mvn verify
```

## Usage

```java
Scoreboard scoreboard = Scoreboard.inMemory();

MatchId match = scoreboard.startGame("Mexico", "Canada");
scoreboard.updateScore(match, 0, 5);

for (Match live : scoreboard.getSummary()) {
    System.out.printf("%s %d - %s %d%n",
            live.homeTeam().name(), live.score().home(),
            live.awayTeam().name(), live.score().away());
}

scoreboard.finishGame(match);
```

## Rules

| Situation | Result |
|---|---|
| Team name is `null` | `NullPointerException` |
| Team name is blank | `IllegalArgumentException` |
| A team plays against itself, for example `Spain` vs `spain` | `IllegalArgumentException` |
| A team is already playing in a live match | `TeamAlreadyPlayingException` |
| A score is negative | `IllegalArgumentException`, and the previous score is kept |
| A score goes down, for example after a goal is disallowed | Allowed |
| Updating or finishing a match that is unknown or already finished | `MatchNotFoundException` |
| Starting the same pairing again after its match has finished | Allowed, as a new match |

All exceptions are unchecked: each one means the caller used the library incorrectly, so there is
nothing sensible to recover at the call site.

## Assumptions

- **Absolute scores:** an update sets the full score, as in the brief's example, rather than adding a goal.
- **Team names:** surrounding spaces are removed and names are compared ignoring case, so `Spain`,
  `spain` and ` SPAIN ` are the same team. The name is shown as it was given.
- **One live match per team:** a team cannot be in two live matches at the same time.
- **"Most recently started":** each match gets an increasing start number when it is started. Ties
  in the summary are broken by that number, not by the time on the clock, so two matches started
  in the same millisecond still have a clear order.
- **The summary is a snapshot:** the returned list cannot be changed, and later updates to the
  scoreboard do not change a list that was already returned.
- **In memory only:** nothing is persisted. Finished matches are not kept.

## Design

| Type | Responsibility |
|---|---|
| `Scoreboard` | The public API, and `Scoreboard.inMemory()` to create a ready-to-use scoreboard |
| `LiveScoreboard` | Applies the rules and keeps the live matches in a map. Not thread-safe |
| `SynchronizedScoreboard` | A decorator that lets one call through at a time |
| `Match`, `Score`, `Team`, `MatchId` | Immutable records that check their own values |
| `MatchNotFoundException`, `TeamAlreadyPlayingException` | Errors a caller can tell apart |

Decisions and the alternatives considered:

- **Matches are identified by a `MatchId`** returned from `startGame`. Looking a match up by its
  team names is not supported yet. It can be added later as extra methods without breaking callers,
  because a team can only be in one live match.
- **Thread safety lives in a decorator** instead of inside `LiveScoreboard`, so the rules and the
  locking can be read and tested separately. It uses `synchronized` methods, like the JDK's
  `Collections.synchronizedList`. A read-write lock would let summaries run in parallel, but it adds
  code that a scoreboard with a handful of live matches does not need.
- **No storage interface.** `LiveScoreboard` keeps its matches in a `HashMap`. A repository interface
  with only one in-memory implementation would add a layer without a second use for it.
- **Immutable records.** An update replaces the `Match` with a copy holding the new score, which is
  what makes the summary a safe snapshot.
- **Validation sits in the value types.** `Team` and `Score` reject bad values when they are created,
  so an invalid team or score cannot exist anywhere in the library.
- **No third-party runtime dependencies.** The checks are a few lines of plain JDK code. JUnit and
  AssertJ are used for tests only.

## Possible next steps

- Look up live matches by team names, as described above.
- Keep an index of the teams that are playing, if the number of live matches grows large enough for
  the current scan to matter.
- Keep finished matches as a history, or publish events when a score changes.
- Add other storage behind the `Scoreboard` interface, for example a database for a shared scoreboard.
