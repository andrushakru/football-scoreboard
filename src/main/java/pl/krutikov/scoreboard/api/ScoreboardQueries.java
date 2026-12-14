package pl.krutikov.scoreboard.api;

import pl.krutikov.scoreboard.api.model.MatchView;
import pl.krutikov.scoreboard.api.model.TeamGoalsView;
import pl.krutikov.scoreboard.api.query.GetHistoryQuery;
import pl.krutikov.scoreboard.api.query.GetTeamGoalsQuery;

import java.util.List;

public interface ScoreboardQueries {

    List<MatchView> getSummary();

    TeamGoalsView getTeamGoals(GetTeamGoalsQuery query);

    List<MatchView> getHistory(GetHistoryQuery query);

}
