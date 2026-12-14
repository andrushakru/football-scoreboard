package pl.krutikov.scoreboard.api.command;

import jakarta.validation.constraints.NotBlank;
import lombok.Builder;

@Builder
public record StartMatchCommand(@NotBlank String homeTeam,
                                @NotBlank String awayTeam) {
}
