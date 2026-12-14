package pl.krutikov.scoreboard.domain.model;

import pl.krutikov.scoreboard.exception.ErrorCodes;
import pl.krutikov.scoreboard.exception.ScoreboardException;

import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NonNull;

import java.time.Instant;

@Getter
@AllArgsConstructor(access = AccessLevel.PRIVATE)
public final class ActiveMatch {

    private final MatchId id;
    private final Team homeTeam;
    private final Team awayTeam;
    private final Instant startedAt;
    private volatile Score score;

    public ActiveMatch(@NonNull MatchId id, @NonNull Team homeTeam, @NonNull Team awayTeam) {
        if (homeTeam.equals(awayTeam)) {
            throw new ScoreboardException(ErrorCodes.SAME_TEAM, homeTeam);
        }

        this.id = id;
        this.homeTeam = homeTeam;
        this.awayTeam = awayTeam;
        this.startedAt = Instant.now();
        this.score = new Score(0, 0);
    }

    public ActiveMatch updateScore(@NonNull Score score) {
        this.score = score;
        return this;
    }

    public int goalsFor(@NonNull Team team) {
        if (homeTeam.equals(team)) {
            return score.home();
        }
        if (awayTeam.equals(team)) {
            return score.away();
        }
        throw new ScoreboardException(ErrorCodes.TEAM_NOT_IN_MATCH, team.name());
    }

    public boolean hasTeam(@NonNull Team team) {
        return homeTeam.equals(team) || awayTeam.equals(team);
    }

    public boolean conflicts(@NonNull ActiveMatch other) {
        return hasTeam(other.homeTeam) || hasTeam(other.awayTeam);
    }

    public ActiveMatch copy() {
        return new ActiveMatch(id, homeTeam, awayTeam, startedAt, score);
    }

}
