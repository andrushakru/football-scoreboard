package pl.krutikov.scoreboard.application.converter;

import pl.krutikov.scoreboard.api.query.GetTeamGoalsQuery;
import pl.krutikov.scoreboard.domain.model.Team;

public final class GetTeamGoalsQueryToDomainConverter implements Converter<GetTeamGoalsQuery, Team> {

    @Override
    public Team convert(GetTeamGoalsQuery source) {
        return Team.of(source.teamName());
    }

}
