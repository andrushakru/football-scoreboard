package pl.krutikov.scoreboard.config;

import jakarta.validation.constraints.Positive;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.validation.annotation.Validated;

@Validated
@ConfigurationProperties("scoreboard")
public record ScoreboardProperties(
        @Positive int historyCapacity,
        @Positive int maxScore) {
}
