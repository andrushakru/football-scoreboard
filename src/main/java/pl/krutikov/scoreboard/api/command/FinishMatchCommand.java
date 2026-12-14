package pl.krutikov.scoreboard.api.command;

import jakarta.validation.constraints.NotNull;
import lombok.Builder;

import java.util.UUID;

@Builder
public record FinishMatchCommand(@NotNull UUID matchId) {
}
