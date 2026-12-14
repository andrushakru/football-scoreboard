package pl.krutikov.scoreboard.application.facade;

import jakarta.validation.Validator;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import pl.krutikov.scoreboard.api.Scoreboard;
import pl.krutikov.scoreboard.api.command.FinishMatchCommand;
import pl.krutikov.scoreboard.api.command.StartMatchCommand;
import pl.krutikov.scoreboard.api.command.UpdateScoreCommand;
import pl.krutikov.scoreboard.api.model.MatchView;
import pl.krutikov.scoreboard.api.model.TeamGoalsView;
import pl.krutikov.scoreboard.api.query.GetHistoryQuery;
import pl.krutikov.scoreboard.api.query.GetTeamGoalsQuery;
import pl.krutikov.scoreboard.application.service.ScoreboardCommandService;
import pl.krutikov.scoreboard.application.service.ScoreboardQueryService;
import pl.krutikov.scoreboard.exception.ErrorCodes;
import pl.krutikov.scoreboard.exception.ScoreboardException;

import java.util.List;
import java.util.stream.Collectors;

@Component
@RequiredArgsConstructor
public final class ScoreboardFacade implements Scoreboard {

    private final ScoreboardCommandService commandService;
    private final ScoreboardQueryService queryService;
    private final Validator validator;

    @Override
    public MatchView startMatch(StartMatchCommand command) {
        return commandService.startMatch(validate(command));
    }

    @Override
    public MatchView updateScore(UpdateScoreCommand command) {
        return commandService.updateScore(validate(command));
    }

    @Override
    public MatchView finishMatch(FinishMatchCommand command) {
        return commandService.finishMatch(validate(command));
    }

    @Override
    public List<MatchView> getSummary() {
        return queryService.getSummary();
    }

    @Override
    public TeamGoalsView getTeamGoals(GetTeamGoalsQuery query) {
        return queryService.getTeamGoals(validate(query));
    }

    @Override
    public List<MatchView> getHistory(GetHistoryQuery query) {
        return queryService.getHistory(validate(query));
    }

    private <T> T validate(T request) {
        if (request == null) {
            throw new ScoreboardException(ErrorCodes.INVALID_REQUEST, "Request must not be null");
        }

        final var violations = validator.validate(request);
        if (!violations.isEmpty()) {
            final var message = violations.stream()
                    .map(error -> error.getPropertyPath() + " " + error.getMessage())
                    .sorted()
                    .collect(Collectors.joining(", "));
            throw new ScoreboardException(ErrorCodes.INVALID_REQUEST, message);
        }

        return request;
    }

}
