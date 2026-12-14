package pl.krutikov.scoreboard.application.converter;

import org.springframework.stereotype.Component;
import pl.krutikov.scoreboard.api.model.MatchView;
import pl.krutikov.scoreboard.domain.model.FinishedMatch;

@Component
public final class FinishedMatchToViewConverter implements Converter<FinishedMatch, MatchView> {

    @Override
    public MatchView convert(FinishedMatch source) {
        final var score = source.getScore();

        return MatchView.builder()
                .matchId(source.getId().value())
                .homeTeam(source.getHomeTeam().name())
                .awayTeam(source.getAwayTeam().name())
                .homeScore(score.home())
                .awayScore(score.away())
                .startedAt(source.getStartedAt())
                .finishedAt(source.getFinishedAt())
                .build();
    }

}
