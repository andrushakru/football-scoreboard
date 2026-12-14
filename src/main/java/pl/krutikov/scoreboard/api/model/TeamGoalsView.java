package pl.krutikov.scoreboard.api.model;

import lombok.Builder;

@Builder
public record TeamGoalsView(String teamName, int goals) {
}
