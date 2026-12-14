package pl.krutikov.scoreboard;

import jakarta.validation.Validation;
import jakarta.validation.Validator;
import pl.krutikov.scoreboard.api.Scoreboard;
import pl.krutikov.scoreboard.application.converter.ActiveMatchToViewConverter;
import pl.krutikov.scoreboard.application.converter.FinishMatchCommandToDomainConverter;
import pl.krutikov.scoreboard.application.converter.FinishedMatchToViewConverter;
import pl.krutikov.scoreboard.application.converter.GetTeamGoalsQueryToDomainConverter;
import pl.krutikov.scoreboard.application.converter.StartMatchCommandToDomainConverter;
import pl.krutikov.scoreboard.application.converter.TeamGoalsToViewConverter;
import pl.krutikov.scoreboard.application.converter.UpdateScoreCommandToDomainConverter;
import pl.krutikov.scoreboard.application.facade.ScoreboardFacade;
import pl.krutikov.scoreboard.application.service.ScoreboardCommandService;
import pl.krutikov.scoreboard.application.service.ScoreboardQueryService;
import pl.krutikov.scoreboard.config.ScoreboardProperties;
import pl.krutikov.scoreboard.constants.Constants;
import pl.krutikov.scoreboard.infrastructure.repository.SimpleActiveMatchRepository;
import pl.krutikov.scoreboard.infrastructure.repository.SimpleFinishedMatchRepository;

public final class Scoreboards {

    private static final Validator VALIDATOR = Validation.buildDefaultValidatorFactory().getValidator();

    private Scoreboards() {
    }

    public static Scoreboard create() {
        return create(Constants.MAX_FINISHED_MATCHES);
    }

    public static Scoreboard create(int maxFinishedMatches) {
        final var properties = new ScoreboardProperties(maxFinishedMatches, Constants.MAX_SCORE);
        final var active = new SimpleActiveMatchRepository();
        final var finished = new SimpleFinishedMatchRepository(properties);
        final var activeView = new ActiveMatchToViewConverter();
        final var finishedView = new FinishedMatchToViewConverter();

        final var commandService = new ScoreboardCommandService(
                new StartMatchCommandToDomainConverter(),
                new UpdateScoreCommandToDomainConverter(properties),
                new FinishMatchCommandToDomainConverter(),
                activeView, finishedView, active, finished);
        final var queryService = new ScoreboardQueryService(
                activeView, finishedView,
                new GetTeamGoalsQueryToDomainConverter(),
                new TeamGoalsToViewConverter(),
                active, finished);

        return new ScoreboardFacade(commandService, queryService, VALIDATOR);
    }

}
