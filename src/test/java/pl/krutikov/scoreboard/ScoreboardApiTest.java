package pl.krutikov.scoreboard;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.NullSource;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.web.servlet.MockMvc;
import pl.krutikov.scoreboard.api.model.MatchView;
import tools.jackson.databind.ObjectMapper;

import static org.hamcrest.Matchers.containsString;
import static org.springframework.http.MediaType.APPLICATION_JSON;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class ScoreboardApiTest {

    @Autowired
    private MockMvc mvc;

    @Autowired
    private ObjectMapper mapper;

    @Test
    void matchLifecycle_sharesStateAcrossControllers() throws Exception {
        final var start = post("/api/v1/matches").contentType(APPLICATION_JSON).content("""
                {"homeTeam":"Mexico","awayTeam":"Canada"}
                """);
        final var response = mvc.perform(start)
                .andExpect(status().isOk())
                .andReturn().getResponse();
        final var id = mapper.readValue(response.getContentAsByteArray(), MatchView.class).matchId();

        mvc.perform(post("/api/v1/matches").contentType(APPLICATION_JSON).content("""
                        {"homeTeam":"Brazil","awayTeam":"Mexico"}
                        """))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.code").value("TEAM_ALREADY_PLAYING"));

        mvc.perform(put("/api/v1/matches/score").contentType(APPLICATION_JSON).content("""
                        {"matchId":"%s","homeScore":3,"awayScore":2}
                        """.formatted(id)))
                .andExpect(status().isOk());

        mvc.perform(get("/api/v1/teams/goals").param("teamName", "Canada"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.goals").value(2));

        mvc.perform(post("/api/v1/matches/{id}/finish", id))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.finishedAt").isNotEmpty());

        mvc.perform(get("/api/v1/matches"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isEmpty());

        mvc.perform(get("/api/v1/matches/history").param("limit", "1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].matchId").value(id.toString()))
                .andExpect(jsonPath("$[0].homeScore").value(3));

        mvc.perform(get("/api/v1/teams/goals").param("teamName", "Canada"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.code").value("TEAM_NOT_PLAYING"))
                .andExpect(jsonPath("$.message").isNotEmpty());
    }

    @ParameterizedTest
    @NullSource
    @ValueSource(strings = {"", "   "})
    void getTeamGoals_rejectsMissingOrBlankTeamName(String teamName) throws Exception {
        final var request = get("/api/v1/teams/goals");
        if (teamName != null) {
            request.param("teamName", teamName);
        }

        mvc.perform(request)
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("INVALID_REQUEST"))
                .andExpect(jsonPath("$.message").value(containsString("teamName")));
    }

    @Test
    void updateScore_rejectsMissingScore() throws Exception {
        mvc.perform(put("/api/v1/matches/score")
                        .contentType(APPLICATION_JSON).content("""
                                {"matchId":"00000000-0000-0000-0000-000000000001","homeScore":2}
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("INVALID_REQUEST"))
                .andExpect(jsonPath("$.message").value(containsString("awayScore")));
    }

    @ParameterizedTest
    @CsvSource({
            "null, 0, INVALID_REQUEST",
            "0, null, INVALID_REQUEST",
            "-1, 0, INVALID_SCORE",
            "0, -1, INVALID_SCORE",
            "0, 51, INVALID_SCORE"
    })
    void updateScore_rejectsMissingOrOutOfRangeScores(String home, String away, String code) throws Exception {
        mvc.perform(put("/api/v1/matches/score").contentType(APPLICATION_JSON).content("""
                        {"matchId":"00000000-0000-0000-0000-000000000001","homeScore":%s,"awayScore":%s}
                        """.formatted(home, away)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value(code));
    }

    @Test
    void startMatch_rejectsMissingTeamWithFieldName() throws Exception {
        mvc.perform(post("/api/v1/matches").contentType(APPLICATION_JSON).content("""
                        {"awayTeam":"Canada"}
                        """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("INVALID_REQUEST"))
                .andExpect(jsonPath("$.message").value(containsString("homeTeam")));
    }

}
