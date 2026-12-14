package pl.krutikov.scoreboard.application.converter;

import org.springframework.stereotype.Component;
import pl.krutikov.scoreboard.api.model.TeamGoalsView;
import pl.krutikov.scoreboard.domain.model.ActiveMatch;
import pl.krutikov.scoreboard.domain.model.Team;

import java.util.function.BiFunction;

@Component
public final class TeamGoalsToViewConverter implements BiFunction<ActiveMatch, Team, TeamGoalsView> {

    @Override
    public TeamGoalsView apply(ActiveMatch match, Team team) {
        return new TeamGoalsView(team.name(), match.goalsFor(team));
    }

}
