package pl.krutikov.scoreboard.application.converter;

import lombok.NonNull;
import lombok.RequiredArgsConstructor;
import pl.krutikov.scoreboard.api.model.TeamGoalsView;
import pl.krutikov.scoreboard.domain.model.ActiveMatch;
import pl.krutikov.scoreboard.domain.model.Team;

@RequiredArgsConstructor
public final class TeamGoalsToViewConverter implements Converter<ActiveMatch, TeamGoalsView> {

    @NonNull
    private final Team team;

    @Override
    public TeamGoalsView convert(ActiveMatch source) {
        return TeamGoalsView.builder()
                .teamName(team.name())
                .goals(source.goalsFor(team))
                .build();
    }

}
