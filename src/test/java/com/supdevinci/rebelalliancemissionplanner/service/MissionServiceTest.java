package com.supdevinci.rebelalliancemissionplanner.service;

import com.supdevinci.rebelalliancemissionplanner.exception.CrewTooLargeException;
import com.supdevinci.rebelalliancemissionplanner.exception.NotFoundException;
import com.supdevinci.rebelalliancemissionplanner.exception.ShipAlreadyEngagedException;
import com.supdevinci.rebelalliancemissionplanner.model.Mission;
import com.supdevinci.rebelalliancemissionplanner.repository.MissionRepositoryInMemory;
import com.supdevinci.rebelalliancemissionplanner.repository.PersonnageRepositoryInMemory;
import com.supdevinci.rebelalliancemissionplanner.repository.PlaneteRepositoryInMemory;
import com.supdevinci.rebelalliancemissionplanner.repository.VaisseauRepositoryInMemory;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class MissionServiceTest {

    private MissionService service;

    // Runs before EACH test: every test starts with no missions.
    @BeforeEach
    void setUp() {
        service = new MissionService(
                new MissionRepositoryInMemory(),
                new VaisseauRepositoryInMemory(),
                new PersonnageRepositoryInMemory(),
                new PlaneteRepositoryInMemory());
    }

    // ---------- Valid missions ----------

    @Test
    void creates_a_valid_mission() {
        Mission mission = service.create("Rescue", 1, 10, List.of(13, 14));

        assertThat(mission.name()).isEqualTo("Rescue");
        assertThat(mission.planet().id()).isEqualTo(1);
        assertThat(mission.ship().id()).isEqualTo(10);
        assertThat(mission.crew()).extracting("id").containsExactly(13, 14);
    }

    @Test
    void finds_a_mission_by_its_id() {
        Mission created = service.create("Rescue", 1, 10, List.of(13, 14));

        assertThat(service.findOne(created.id())).isEqualTo(created);
    }

    @Test
    void lists_all_missions() {
        Mission first = service.create("Rescue", 1, 10, List.of(13, 14));
        Mission second = service.create("Attack", 3, 12, List.of(1));

        assertThat(service.findAll()).containsExactlyInAnyOrder(first, second);
    }

    @Test
    void unknown_mission_id_throws_not_found() {
        assertThatThrownBy(() -> service.findOne(999))
                .isInstanceOf(NotFoundException.class);
    }

    // ---------- R1: everything must exist in the catalogue ----------

    @Test
    void R1_refuses_unknown_planet() {
        assertThatThrownBy(() -> service.create("Lost", 999, 10, List.of(13)))
                .isInstanceOf(NotFoundException.class)
                .hasMessageContaining("999");
    }

    @Test
    void R1_refuses_unknown_ship() {
        assertThatThrownBy(() -> service.create("Lost", 1, 999, List.of(13)))
                .isInstanceOf(NotFoundException.class)
                .hasMessageContaining("999");
    }

    @Test
    void R1_refuses_unknown_crew_member() {
        assertThatThrownBy(() -> service.create("Lost", 1, 10, List.of(13, 999)))
                .isInstanceOf(NotFoundException.class)
                .hasMessageContaining("999");
    }

    // ---------- R2: crew <= capacity + 1 (the pilot) ----------

    @Test
    void R2_accepts_crew_of_capacity_plus_one_xwing() {
        // X-wing: capacity 0 -> the pilot alone is allowed
        Mission mission = service.create("Solo flight", 3, 12, List.of(1));

        assertThat(mission.crew()).hasSize(1);
    }

    @Test
    void R2_refuses_crew_of_capacity_plus_two_xwing() {
        assertThatThrownBy(() -> service.create("Too many", 3, 12, List.of(1, 9)))
                .isInstanceOf(CrewTooLargeException.class)
                .hasMessageContaining("X-wing");
    }

    @Test
    void R2_accepts_crew_of_capacity_plus_one_falcon() {
        // Millennium Falcon: capacity 6 -> 7 crew members allowed
        Mission mission = service.create("Full falcon", 1, 10, List.of(1, 5, 9, 13, 14, 18, 19));

        assertThat(mission.crew()).hasSize(7);
    }

    @Test
    void R2_refuses_crew_of_capacity_plus_two_falcon() {
        assertThatThrownBy(() -> service.create("Overloaded falcon", 1, 10, List.of(1, 5, 9, 13, 14, 18, 19, 25)))
                .isInstanceOf(CrewTooLargeException.class)
                .hasMessageContaining("Millennium Falcon");
    }

    // ---------- R3: a ship can't be on two missions ----------

    @Test
    void R3_refuses_second_mission_on_same_ship() {
        service.create("First", 1, 10, List.of(13, 14));

        assertThatThrownBy(() -> service.create("Second", 2, 10, List.of(25)))
                .isInstanceOf(ShipAlreadyEngagedException.class)
                .hasMessageContaining("Millennium Falcon");
    }

    @Test
    void R3_refused_mission_is_not_saved() {
        service.create("First", 1, 10, List.of(13, 14));

        assertThatThrownBy(() -> service.create("Second", 2, 10, List.of(25)))
                .isInstanceOf(ShipAlreadyEngagedException.class);

        assertThat(service.findAll()).hasSize(1);
    }
}
