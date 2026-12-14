package pl.krutikov.scoreboard;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.ConfigurationPropertiesScan;

@SpringBootApplication
@ConfigurationPropertiesScan
public class ScoreboardApplication {

    public static void main(String[] args) {
        SpringApplication.run(ScoreboardApplication.class, args);
    }

}
