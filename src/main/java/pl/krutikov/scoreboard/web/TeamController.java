package pl.krutikov.scoreboard.web;

import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import pl.krutikov.scoreboard.api.Scoreboard;
import pl.krutikov.scoreboard.api.model.TeamGoalsView;
import pl.krutikov.scoreboard.api.query.GetTeamGoalsQuery;

@RestController
@RequestMapping("/api/v1/teams")
@RequiredArgsConstructor
public class TeamController {

    private final Scoreboard scoreboard;

    @GetMapping("/goals")
    public TeamGoalsView getTeamGoals(@ModelAttribute GetTeamGoalsQuery query) {
        return scoreboard.getTeamGoals(query);
    }

}
