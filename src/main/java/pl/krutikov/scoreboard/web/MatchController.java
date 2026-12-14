package pl.krutikov.scoreboard.web;

import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import pl.krutikov.scoreboard.api.Scoreboard;
import pl.krutikov.scoreboard.api.command.FinishMatchCommand;
import pl.krutikov.scoreboard.api.command.StartMatchCommand;
import pl.krutikov.scoreboard.api.command.UpdateScoreCommand;
import pl.krutikov.scoreboard.api.model.MatchView;
import pl.krutikov.scoreboard.api.query.GetHistoryQuery;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/matches")
@RequiredArgsConstructor
public class MatchController {

    private final Scoreboard scoreboard;

    @PostMapping
    public MatchView startMatch(@RequestBody StartMatchCommand command) {
        return scoreboard.startMatch(command);
    }

    @PutMapping("/score")
    public MatchView updateScore(@RequestBody UpdateScoreCommand command) {
        return scoreboard.updateScore(command);
    }

    @PostMapping("/{matchId}/finish")
    public MatchView finishMatch(@PathVariable UUID matchId) {
        return scoreboard.finishMatch(new FinishMatchCommand(matchId));
    }

    @GetMapping
    public List<MatchView> getSummary() {
        return scoreboard.getSummary();
    }

    @GetMapping("/history")
    public List<MatchView> getHistory(@RequestParam(defaultValue = "10") int limit) {
        return scoreboard.getHistory(new GetHistoryQuery(limit));
    }

}
