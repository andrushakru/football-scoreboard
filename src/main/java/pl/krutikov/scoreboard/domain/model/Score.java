package pl.krutikov.scoreboard.domain.model;

import lombok.EqualsAndHashCode;
import lombok.ToString;
import pl.krutikov.scoreboard.constants.Constants;
import pl.krutikov.scoreboard.exception.ErrorCodes;
import pl.krutikov.scoreboard.exception.ScoreboardException;

@EqualsAndHashCode
@ToString
public final class Score {

    private final int home;
    private final int away;

    public Score(int home, int away) {
        this(home, away, Constants.MAX_SCORE);
    }

    public Score(int home, int away, int maxScore) {
        if (home < 0 || home > maxScore || away < 0 || away > maxScore) {
            throw new ScoreboardException(ErrorCodes.INVALID_SCORE, maxScore, home, away);
        }
        this.home = home;
        this.away = away;
    }

    public int home() {
        return home;
    }

    public int away() {
        return away;
    }

    public long total() {
        return (long) home + away;
    }

}
