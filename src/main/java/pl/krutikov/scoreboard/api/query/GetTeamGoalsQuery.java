package pl.krutikov.scoreboard.api.query;

import jakarta.validation.constraints.NotBlank;
import lombok.Builder;

@Builder
public record GetTeamGoalsQuery(@NotBlank String teamName) {
}
