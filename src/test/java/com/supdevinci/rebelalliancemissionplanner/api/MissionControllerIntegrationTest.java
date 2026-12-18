package com.supdevinci.rebelalliancemissionplanner.api;

import com.supdevinci.rebelalliancemissionplanner.model.*;
import com.supdevinci.rebelalliancemissionplanner.service.ICatalogService;
import com.supdevinci.rebelalliancemissionplanner.service.IMissionService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.assertj.MockMvcTester;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.when;

@WebMvcTest(MissionController.class)
@ActiveProfiles("test")
class MissionControllerIntegrationTest {

    @Autowired
    MockMvcTester mockMvc;

    @MockitoBean
    IMissionService service;

    @MockitoBean
    ICatalogService catalogService;

    @Test
    void returnExistingMission() {
        // Given
        Planete planete = new Planete(1, "Tatooine");
        Vaisseau vaisseau = new Vaisseau(10, "Millennium Falcon", 6);
        List<Personnage> crew = List.of(new Personnage(1, "Luke Skywalker"));
        Mission mission = new Mission(1, "Operation Marie", planete, vaisseau, crew, MissionStatus.PLANNED);

        when(service.findOne(1)).thenReturn(mission);

        // When / Then
        assertThat(mockMvc.get().uri("/api/missions/1"))
                .hasStatus(200)
                .bodyJson().extractingPath("$.missionId").isEqualTo(1);
    }
}
