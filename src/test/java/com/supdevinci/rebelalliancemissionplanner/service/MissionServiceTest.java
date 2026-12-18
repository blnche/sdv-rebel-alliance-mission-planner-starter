package com.supdevinci.rebelalliancemissionplanner.service;

import com.supdevinci.rebelalliancemissionplanner.exception.CrewTooLargeException;
import com.supdevinci.rebelalliancemissionplanner.exception.NotFoundException;
import com.supdevinci.rebelalliancemissionplanner.exception.ShipAlreadyEngagedException;
import com.supdevinci.rebelalliancemissionplanner.model.*;
import com.supdevinci.rebelalliancemissionplanner.repository.MissionRepository;
import com.supdevinci.rebelalliancemissionplanner.repository.PersonnageRepository;
import com.supdevinci.rebelalliancemissionplanner.repository.PlaneteRepository;
import com.supdevinci.rebelalliancemissionplanner.repository.VaisseauRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class MissionServiceTest {

    @Mock MissionRepository missionRepository;
    @Mock VaisseauRepository shipsRepository;
    @Mock PersonnageRepository passengersRepository;
    @Mock PlaneteRepository planetsRepository;

    private MissionService service;

    private final Planete tatooine = new Planete(1, "Tatooine");
    private final Planete alderaan = new Planete(2, "Alderaan");
    private final Planete yavin   = new Planete(3, "Yavin IV");
    private final Vaisseau falcon = new Vaisseau(10, "Millennium Falcon", 6);
    private final Vaisseau xwing  = new Vaisseau(12, "X-wing", 0);
    private final Personnage chewie = new Personnage(13, "Chewbacca");
    private final Personnage han    = new Personnage(14, "Han Solo");
    private final Personnage luke   = new Personnage(1, "Luke Skywalker");
    private final Personnage leia   = new Personnage(5, "Leia Organa");
    private final Personnage biggs  = new Personnage(9, "Biggs Darklighter");
    private final Personnage wedge  = new Personnage(18, "Wedge Antilles");
    private final Personnage jek    = new Personnage(19, "Jek Tono Porkins");
    private final Personnage lando  = new Personnage(25, "Lando Calrissian");

    @BeforeEach
    void setUp() {
        service = new MissionService(missionRepository, shipsRepository, passengersRepository, planetsRepository);
    }

    // ---------- Valid missions ----------

    @Test
    void creates_a_valid_mission() {
        when(planetsRepository.findById(1)).thenReturn(Optional.of(tatooine));
        when(shipsRepository.findById(10)).thenReturn(Optional.of(falcon));
        when(passengersRepository.findById(13)).thenReturn(Optional.of(chewie));
        when(passengersRepository.findById(14)).thenReturn(Optional.of(han));
        when(missionRepository.findAll()).thenReturn(List.of());
        when(missionRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));

        Mission mission = service.create("Rescue", 1, 10, List.of(13, 14));

        assertThat(mission.name()).isEqualTo("Rescue");
        assertThat(mission.planet().id()).isEqualTo(1);
        assertThat(mission.ship().id()).isEqualTo(10);
        assertThat(mission.crew()).extracting("id").containsExactly(13, 14);
    }

    @Test
    void finds_a_mission_by_its_id() {
        Mission existing = new Mission(1, "Rescue", tatooine, falcon, List.of(chewie), MissionStatus.PLANNED);
        when(missionRepository.findById(1)).thenReturn(Optional.of(existing));

        assertThat(service.findOne(1)).isEqualTo(existing);
    }

    @Test
    void lists_all_missions() {
        Mission first  = new Mission(1, "Rescue", tatooine, falcon, List.of(chewie), MissionStatus.PLANNED);
        Mission second = new Mission(2, "Attack", yavin, xwing, List.of(luke), MissionStatus.PLANNED);
        when(missionRepository.findAll()).thenReturn(List.of(first, second));

        assertThat(service.findAll()).containsExactlyInAnyOrder(first, second);
    }

    @Test
    void unknown_mission_id_throws_not_found() {
        when(missionRepository.findById(999)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.findOne(999))
                .isInstanceOf(NotFoundException.class);
    }

    // ---------- R1: everything must exist in the catalogue ----------

    @Test
    void R1_refuses_unknown_planet() {
        when(planetsRepository.findById(999)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.create("Lost", 999, 10, List.of(13)))
                .isInstanceOf(NotFoundException.class)
                .hasMessageContaining("999");
    }

    @Test
    void R1_refuses_unknown_ship() {
        when(planetsRepository.findById(1)).thenReturn(Optional.of(tatooine));
        when(shipsRepository.findById(999)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.create("Lost", 1, 999, List.of(13)))
                .isInstanceOf(NotFoundException.class)
                .hasMessageContaining("999");
    }

    @Test
    void R1_refuses_unknown_crew_member() {
        when(planetsRepository.findById(1)).thenReturn(Optional.of(tatooine));
        when(shipsRepository.findById(10)).thenReturn(Optional.of(falcon));
        when(passengersRepository.findById(13)).thenReturn(Optional.of(chewie));
        when(passengersRepository.findById(999)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.create("Lost", 1, 10, List.of(13, 999)))
                .isInstanceOf(NotFoundException.class)
                .hasMessageContaining("999");
    }

    // ---------- R2: crew <= capacity + 1 (the pilot) ----------

    @Test
    void R2_accepts_crew_of_capacity_plus_one_xwing() {
        when(planetsRepository.findById(3)).thenReturn(Optional.of(yavin));
        when(shipsRepository.findById(12)).thenReturn(Optional.of(xwing));
        when(passengersRepository.findById(1)).thenReturn(Optional.of(luke));
        when(missionRepository.findAll()).thenReturn(List.of());
        when(missionRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));

        Mission mission = service.create("Solo flight", 3, 12, List.of(1));

        assertThat(mission.crew()).hasSize(1);
    }

    @Test
    void R2_refuses_crew_of_capacity_plus_two_xwing() {
        when(planetsRepository.findById(3)).thenReturn(Optional.of(yavin));
        when(shipsRepository.findById(12)).thenReturn(Optional.of(xwing));
        when(passengersRepository.findById(1)).thenReturn(Optional.of(luke));
        when(passengersRepository.findById(9)).thenReturn(Optional.of(biggs));

        assertThatThrownBy(() -> service.create("Too many", 3, 12, List.of(1, 9)))
                .isInstanceOf(CrewTooLargeException.class)
                .hasMessageContaining("X-wing");
    }

    @Test
    void R2_accepts_crew_of_capacity_plus_one_falcon() {
        when(planetsRepository.findById(1)).thenReturn(Optional.of(tatooine));
        when(shipsRepository.findById(10)).thenReturn(Optional.of(falcon));
        when(passengersRepository.findById(1)).thenReturn(Optional.of(luke));
        when(passengersRepository.findById(5)).thenReturn(Optional.of(leia));
        when(passengersRepository.findById(9)).thenReturn(Optional.of(biggs));
        when(passengersRepository.findById(13)).thenReturn(Optional.of(chewie));
        when(passengersRepository.findById(14)).thenReturn(Optional.of(han));
        when(passengersRepository.findById(18)).thenReturn(Optional.of(wedge));
        when(passengersRepository.findById(19)).thenReturn(Optional.of(jek));
        when(missionRepository.findAll()).thenReturn(List.of());
        when(missionRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));

        Mission mission = service.create("Full falcon", 1, 10, List.of(1, 5, 9, 13, 14, 18, 19));

        assertThat(mission.crew()).hasSize(7);
    }

    @Test
    void R2_refuses_crew_of_capacity_plus_two_falcon() {
        when(planetsRepository.findById(1)).thenReturn(Optional.of(tatooine));
        when(shipsRepository.findById(10)).thenReturn(Optional.of(falcon));
        when(passengersRepository.findById(1)).thenReturn(Optional.of(luke));
        when(passengersRepository.findById(5)).thenReturn(Optional.of(leia));
        when(passengersRepository.findById(9)).thenReturn(Optional.of(biggs));
        when(passengersRepository.findById(13)).thenReturn(Optional.of(chewie));
        when(passengersRepository.findById(14)).thenReturn(Optional.of(han));
        when(passengersRepository.findById(18)).thenReturn(Optional.of(wedge));
        when(passengersRepository.findById(19)).thenReturn(Optional.of(jek));
        when(passengersRepository.findById(25)).thenReturn(Optional.of(lando));

        assertThatThrownBy(() -> service.create("Overloaded falcon", 1, 10, List.of(1, 5, 9, 13, 14, 18, 19, 25)))
                .isInstanceOf(CrewTooLargeException.class)
                .hasMessageContaining("Millennium Falcon");
    }

    // ---------- R3: a ship can't be on two missions ----------

    @Test
    void R3_refuses_second_mission_on_same_ship() {
        Mission existing = new Mission(1, "First", tatooine, falcon, List.of(chewie), MissionStatus.PLANNED);
        when(planetsRepository.findById(2)).thenReturn(Optional.of(alderaan));
        when(shipsRepository.findById(10)).thenReturn(Optional.of(falcon));
        when(passengersRepository.findById(25)).thenReturn(Optional.of(lando));
        when(missionRepository.findAll()).thenReturn(List.of(existing));

        assertThatThrownBy(() -> service.create("Second", 2, 10, List.of(25)))
                .isInstanceOf(ShipAlreadyEngagedException.class)
                .hasMessageContaining("Millennium Falcon");
    }

    @Test
    void R3_refused_mission_is_not_saved() {
        Mission existing = new Mission(1, "First", tatooine, falcon, List.of(chewie), MissionStatus.PLANNED);
        when(planetsRepository.findById(2)).thenReturn(Optional.of(alderaan));
        when(shipsRepository.findById(10)).thenReturn(Optional.of(falcon));
        when(passengersRepository.findById(25)).thenReturn(Optional.of(lando));
        when(missionRepository.findAll()).thenReturn(List.of(existing));

        assertThatThrownBy(() -> service.create("Second", 2, 10, List.of(25)))
                .isInstanceOf(ShipAlreadyEngagedException.class);

        assertThat(service.findAll()).hasSize(1);
    }
}
