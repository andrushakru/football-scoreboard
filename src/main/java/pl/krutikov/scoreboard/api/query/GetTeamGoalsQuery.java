package pl.krutikov.scoreboard.api.query;

import lombok.Builder;
import lombok.NonNull;

@Builder
public record GetTeamGoalsQuery(@NonNull String teamName) {
}
