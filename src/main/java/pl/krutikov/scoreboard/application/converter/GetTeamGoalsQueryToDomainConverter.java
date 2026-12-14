package pl.krutikov.scoreboard.application.converter;

import org.springframework.stereotype.Component;
import pl.krutikov.scoreboard.api.query.GetTeamGoalsQuery;
import pl.krutikov.scoreboard.domain.model.Team;

@Component
public final class GetTeamGoalsQueryToDomainConverter implements Converter<GetTeamGoalsQuery, Team> {

    @Override
    public Team convert(GetTeamGoalsQuery source) {
        return Team.of(source.teamName());
    }

}
