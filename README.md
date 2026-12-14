# Live Football World Cup Scoreboard

An in-memory Java 17 scoreboard with a Spring Boot 4.1.2 REST API. It supports starting matches, updating scores, finishing matches, viewing the live summary, looking up a team's current goals, and retrieving finished results.

## Run the REST service

Run `mvn spring-boot:run` or build with `mvn clean verify` and run `java -jar target/football-scoreboard-1.0-SNAPSHOT.jar`. The default base URL is `http://localhost:8080`. Send request bodies as `application/json`.

| Method | Path | Request | Success |
|---|---|---|---|
| POST | `/api/v1/matches` | `{"homeTeam":"Mexico","awayTeam":"Canada"}` | 200 with the new match and its `matchId` |
| PUT | `/api/v1/matches/score` | `{"matchId":"<UUID>","homeScore":3,"awayScore":2}` | 200 with the updated match |
| GET | `/api/v1/matches` | | 200 with the ordered live summary |
| GET | `/api/v1/teams/goals?teamName=Canada` | Required team name | 200 with `{"teamName":"Canada","goals":2}` |
| POST | `/api/v1/matches/{matchId}/finish` | | 200 with the final result |
| GET | `/api/v1/matches/history?limit=10` | Positive limit, defaults to 10 | 200 with newest results first |

Spring injects the same in-memory repositories into both services. All clients share the scoreboard within one application instance. Restarting clears it. The service has no authentication.

Configure limits in [application.yml](src/main/resources/application.yml) and restart the service to apply changes.

```yaml
scoreboard:
  history-capacity: 200
  max-score: 50
```

`history-capacity` controls how many finished matches are retained. `max-score` is the inclusive goal limit per team. Both must be positive. The standalone Java factory uses its own defaults.

Controller advice returns JSON with `code` and `message` fields. Invalid input returns 400, an unknown match or inactive team returns 404, and a conflicting registration returns 409. A team playing with zero goals returns 200 with `goals` set to 0.

The REST API and `Scoreboards.create()` share validation in the scoreboard facade. Missing required fields and blank team names produce `INVALID_REQUEST`. Negative scores and scores above the configured maximum produce `INVALID_SCORE`.

## Java usage

Create an independent scoreboard with the default history capacity of 200 matches, or specify a custom capacity:

```java
Scoreboard scoreboard = Scoreboards.create();
Scoreboard custom = Scoreboards.create(20);
```

Example:

```java
var match = scoreboard.startMatch(
        StartMatchCommand.builder()
                .homeTeam("Mexico")
                .awayTeam("Canada")
                .build()
);

scoreboard.updateScore(
        UpdateScoreCommand.builder()
                .matchId(match.matchId())
                .homeScore(0)
                .awayScore(5)
                .build()
);

var summary = scoreboard.getSummary();

scoreboard.finishMatch(
        FinishMatchCommand.builder()
                .matchId(match.matchId())
                .build()
);

var history = scoreboard.getHistory(
        GetHistoryQuery.builder()
                .limit(10)
                .build()
);
```

`getSummary()` returns active matches ordered by total score descending, then by start time (most recent first).

Commands return immutable `MatchView` records, and queries return unmodifiable lists.

## Additional operation: Match history

I chose **finished match history** instead of a simple lookup by match ID because it introduces more interesting design decisions while providing useful functionality.

Finished matches disappear from the live scoreboard, but their final results may still be useful. `getHistory()` makes them available without mixing completed matches into the active summary.

History is ordered by completion time, newest first, and has a configurable storage capacity.

**Why limit history storage?**

The active scoreboard is naturally bounded: with 249 supported countries and each team allowed in only one active match, at most **124 matches** can be active simultaneously. No additional eviction mechanism is needed to keep active storage bounded.

Finished matches have no such natural limit. Without eviction, history would continue growing as more matches are completed.

For this reason, history uses a bounded collection with a default capacity of 200 matches. When full, the oldest inserted result is removed. The capacity can be configured using `Scoreboards.create(int)`.

The `GetHistoryQuery` limit controls how many retained matches are returned, independently of storage capacity.

## Business rules

- Matches start at 0–0 with a unique UUID.
- A team cannot play itself or participate in multiple active matches.
- Scores range from 0 to the configured maximum (default 50), inclusive. Updates replace the current score.
- Finishing removes a match from the active scoreboard, saves its final result, and releases both teams.
- Team names use an ISO 3166-1-based `Country` catalog, which does not cover every FIFA national team.
- Business errors from scoreboard operations throw `ScoreboardException` with the appropriate error code. Invalid factory history capacity is a configuration error and throws `IllegalArgumentException`.

## Architecture and concurrency

The implementation uses lightweight DDD and CQRS. `ScoreboardFacade` delegates commands and queries to separate services sharing the same repositories.

Active matches are mutable aggregates stored in a `ConcurrentHashMap`. Finished matches are immutable snapshots stored in a bounded `LinkedHashMap`.

**Reads do not require global synchronization.**

Starting a match is synchronized to prevent concurrent registrations involving the same team. Score updates and removals use atomic operations for individual match IDs.

`getSummary()` copies each active match before sorting, keeping its score stable within the result. The overall summary is intentionally **weakly consistent**, not a globally atomic snapshot.

`getHistory()` uses a short lock to copy the finished-match collection. Sorting and conversion happen outside the lock.

This is a deliberate trade-off: we favor simple concurrency and non-blocking active reads over globally consistent snapshots. Stronger synchronization could be introduced if required.

Moving a match from active storage to history is not transactional. Concurrent readers may briefly observe it in neither collection.

## Build and tests

Requires JDK 17+ and Maven.

```bash
mvn clean verify
```

The tests cover core behavior, business rules, ordering, repository limits, and concurrent match registration.

The Java factory remains available for callers that need independent scoreboards without starting a Spring context.

See `AI.md` for details of AI assistance during development.
