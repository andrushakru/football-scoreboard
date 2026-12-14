package pl.krutikov.scoreboard.application.service;

import lombok.NonNull;
import lombok.RequiredArgsConstructor;
import pl.krutikov.scoreboard.api.ScoreboardQueries;
import pl.krutikov.scoreboard.api.model.MatchView;
import pl.krutikov.scoreboard.api.model.TeamGoalsView;
import pl.krutikov.scoreboard.api.query.GetHistoryQuery;
import pl.krutikov.scoreboard.api.query.GetTeamGoalsQuery;
import pl.krutikov.scoreboard.application.converter.ActiveMatchToViewConverter;
import pl.krutikov.scoreboard.application.converter.FinishedMatchToViewConverter;
import pl.krutikov.scoreboard.application.converter.GetTeamGoalsQueryToDomainConverter;
import pl.krutikov.scoreboard.application.converter.TeamGoalsToViewConverter;
import pl.krutikov.scoreboard.domain.model.ActiveMatch;
import pl.krutikov.scoreboard.domain.model.FinishedMatch;
import pl.krutikov.scoreboard.domain.model.Team;
import pl.krutikov.scoreboard.domain.repository.ActiveMatchRepository;
import pl.krutikov.scoreboard.domain.repository.FinishedMatchRepository;
import pl.krutikov.scoreboard.exception.ErrorCodes;
import pl.krutikov.scoreboard.exception.ScoreboardException;

import java.util.Comparator;
import java.util.List;
import java.util.Optional;

@RequiredArgsConstructor
public final class ScoreboardQueryService implements ScoreboardQueries {

    private final ActiveMatchToViewConverter activeMatchToViewConverter = new ActiveMatchToViewConverter();
    private final FinishedMatchToViewConverter finishedMatchToViewConverter = new FinishedMatchToViewConverter();
    private final GetTeamGoalsQueryToDomainConverter teamGoalsQueryConverter = new GetTeamGoalsQueryToDomainConverter();

    private final ActiveMatchRepository activeMatchRepository;
    private final FinishedMatchRepository finishedMatchRepository;

    @Override
    public List<MatchView> getSummary() {
        return activeMatchRepository.findAll()
                .stream()
                .map(ActiveMatch::copy)
                .sorted(summaryComparator())
                .map(activeMatchToViewConverter::convert)
                .toList();
    }

    @Override
    public TeamGoalsView getTeamGoals(@NonNull GetTeamGoalsQuery query) {
        return Optional.of(query)
                .map(teamGoalsQueryConverter::convert)
                .map(this::getActiveTeamGoals)
                .orElseThrow();
    }

    @Override
    public List<MatchView> getHistory(@NonNull GetHistoryQuery query) {
        return finishedMatchRepository.findAll()
                .stream()
                .sorted(historyComparator())
                .limit(query.limit())
                .map(finishedMatchToViewConverter::convert)
                .toList();
    }

    private TeamGoalsView getActiveTeamGoals(Team team) {
        final var converter = new TeamGoalsToViewConverter(team);

        return activeMatchRepository.findByTeam(team)
                .map(converter::convert)
                .orElseThrow(() -> new ScoreboardException(ErrorCodes.TEAM_NOT_PLAYING, team.name()));
    }

    private Comparator<FinishedMatch> historyComparator() {
        return Comparator.comparing(FinishedMatch::getFinishedAt).reversed();
    }

    private Comparator<ActiveMatch> summaryComparator() {
        return Comparator.comparingInt((ActiveMatch activeMatch) -> activeMatch.getScore().total())
                .reversed()
                .thenComparing(ActiveMatch::getStartedAt, Comparator.reverseOrder());
    }

}
