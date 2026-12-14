package pl.krutikov.scoreboard.application.converter;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import pl.krutikov.scoreboard.api.command.UpdateScoreCommand;
import pl.krutikov.scoreboard.config.ScoreboardProperties;
import pl.krutikov.scoreboard.domain.model.Score;

@Component
@RequiredArgsConstructor
public final class UpdateScoreCommandToDomainConverter implements Converter<UpdateScoreCommand, Score> {

    private final ScoreboardProperties properties;

    @Override
    public Score convert(UpdateScoreCommand source) {
        return new Score(source.homeScore(), source.awayScore(), properties.maxScore());
    }

}
