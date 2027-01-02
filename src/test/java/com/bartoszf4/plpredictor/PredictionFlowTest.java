package com.bartoszf4.plpredictor;

import com.bartoszf4.plpredictor.match.Match;
import com.bartoszf4.plpredictor.match.MatchRepository;
import com.bartoszf4.plpredictor.prediction.PredictionRepository;
import com.bartoszf4.plpredictor.user.AppUser;
import com.bartoszf4.plpredictor.user.AppUserRepository;
import com.bartoszf4.plpredictor.user.Role;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.postgresql.PostgreSQLContainer;

import java.time.Instant;
import java.time.temporal.ChronoUnit;

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest(properties = "football.api.key=")
@AutoConfigureMockMvc
@Testcontainers
class PredictionFlowTest {

    @Container
    @ServiceConnection
    static PostgreSQLContainer postgres = new PostgreSQLContainer("postgres:18");

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private MatchRepository matches;

    @Autowired
    private AppUserRepository users;

    @Autowired
    private PredictionRepository predictions;

    @BeforeEach
    void setUp() {
        predictions.deleteAll();
        matches.deleteAll();
        users.deleteAll();
        users.save(new AppUser("player", "unused", Role.USER));
    }

    @Test
    void savesPredictionBeforeKickoff() throws Exception {
        Match match = matchStartingAt(Instant.now().plus(1, ChronoUnit.DAYS));

        mockMvc.perform(prediction(match).with(user("player")))
                .andExpect(status().isNoContent());
    }

    @Test
    void rejectsPredictionAfterKickoff() throws Exception {
        Match match = matchStartingAt(Instant.now().minus(1, ChronoUnit.HOURS));

        mockMvc.perform(prediction(match).with(user("player")))
                .andExpect(status().isConflict());
    }

    @Test
    void rejectsAnonymousPrediction() throws Exception {
        Match match = matchStartingAt(Instant.now().plus(1, ChronoUnit.DAYS));

        mockMvc.perform(prediction(match))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void forbidsRegularUserFromAddingMatches() throws Exception {
        mockMvc.perform(post("/api/matches")
                        .with(user("player"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"homeTeam":"Chelsea","awayTeam":"Arsenal","kickoff":"2030-01-01T15:00:00Z"}
                                """))
                .andExpect(status().isForbidden());
    }

    @Test
    void countsPointsOnLeaderboard() throws Exception {
        Match match = matchStartingAt(Instant.now().plus(1, ChronoUnit.DAYS));
        mockMvc.perform(prediction(match).with(user("player")))
                .andExpect(status().isNoContent());
        match.setResult(2, 1);
        matches.save(match);

        mockMvc.perform(get("/api/leaderboard"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].username").value("player"))
                .andExpect(jsonPath("$[0].points").value(3));
    }

    private Match matchStartingAt(Instant kickoff) {
        return matches.save(new Match("Chelsea", "Arsenal", kickoff));
    }

    private MockHttpServletRequestBuilder prediction(Match match) {
        return put("/api/matches/{id}/prediction", match.getId())
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {"homeGoals":2,"awayGoals":1}
                        """);
    }
}