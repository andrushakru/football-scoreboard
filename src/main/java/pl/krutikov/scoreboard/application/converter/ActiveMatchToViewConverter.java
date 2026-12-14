package pl.krutikov.scoreboard.application.converter;

import org.springframework.stereotype.Component;
import pl.krutikov.scoreboard.api.model.MatchView;
import pl.krutikov.scoreboard.domain.model.ActiveMatch;

@Component
public final class ActiveMatchToViewConverter implements Converter<ActiveMatch, MatchView> {

    @Override
    public MatchView convert(ActiveMatch source) {
        final var score = source.getScore();

        return MatchView.builder()
                .matchId(source.getId().value())
                .homeTeam(source.getHomeTeam().name())
                .awayTeam(source.getAwayTeam().name())
                .homeScore(score.home())
                .awayScore(score.away())
                .startedAt(source.getStartedAt())
                .build();
    }

}
