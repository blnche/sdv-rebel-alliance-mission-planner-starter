package com.supdevinci.rebelalliancemissionplanner.api;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.assertj.MockMvcTester;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
@AutoConfigureMockMvc
class MissionScenarioIntegrationTest {

    @Autowired
    MockMvcTester mockMvc;

    @Test
    void createCompleteThenReengageShip() {
        // Créer une mission avec le Millennium Falcon
        var creation = mockMvc.post().uri("/api/missions")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {
                          "missionName": "Operation Tatooine",
                          "shipId": 10,
                          "planetId": 1,
                          "crewIds": [1]
                        }
                        """);

        assertThat(creation).hasStatus(201);
        String location = creation.exchange().getResponse().getHeader("Location");
        String id = location.substring(location.lastIndexOf("/") + 1);

        // Terminer la mission
        assertThat(mockMvc.post().uri("/api/missions/" + id + "/complete"))
                .hasStatus(200)
                .bodyJson().extractingPath("$.status").isEqualTo("COMPLETED");

        // Réengager le même vaisseau sur une nouvelle mission → doit réussir
        assertThat(mockMvc.post().uri("/api/missions")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {
                          "missionName": "Operation Alderaan",
                          "shipId": 10,
                          "planetId": 2,
                          "crewIds": [1]
                        }
                        """))
                .hasStatus(201);
    }

    @Test
    void cannotEngageSameShipTwice() {
        // Créer une première mission avec le X-wing
        assertThat(mockMvc.post().uri("/api/missions")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {
                          "missionName": "Operation Hoth",
                          "shipId": 12,
                          "planetId": 4,
                          "crewIds": [1]
                        }
                        """))
                .hasStatus(201);

        // Tenter d'engager le même vaisseau sur une autre mission → doit échouer avec 409
        assertThat(mockMvc.post().uri("/api/missions")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {
                          "missionName": "Operation Yavin",
                          "shipId": 12,
                          "planetId": 3,
                          "crewIds": [5]
                        }
                        """))
                .hasStatus(409);
    }
}
