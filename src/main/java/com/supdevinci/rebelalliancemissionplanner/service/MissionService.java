package com.supdevinci.rebelalliancemissionplanner.service;

import com.supdevinci.rebelalliancemissionplanner.exception.*;
import com.supdevinci.rebelalliancemissionplanner.model.*;
import com.supdevinci.rebelalliancemissionplanner.repository.MissionRepository;
import com.supdevinci.rebelalliancemissionplanner.repository.PersonnageRepository;
import com.supdevinci.rebelalliancemissionplanner.repository.PlaneteRepository;
import com.supdevinci.rebelalliancemissionplanner.repository.VaisseauRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class MissionService implements IMissionService {

    private final MissionRepository missionRepository;
    private final VaisseauRepository shipsRepository;
    private final PersonnageRepository passengersRepository;
    private final PlaneteRepository planetsRepository;

    public MissionService(MissionRepository missionRepository, VaisseauRepository shipsRepository, PersonnageRepository passengersRepository, PlaneteRepository planetsRepository) {
        this.missionRepository = missionRepository;
        this.shipsRepository = shipsRepository;
        this.passengersRepository = passengersRepository;
        this.planetsRepository = planetsRepository;
    }

    public List<Mission> findAll() {
        return missionRepository.findAll();
    }

    public Mission findOne(int id) {
        return missionRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Mission", id));
    }

    public Mission create(String missionName, int planetId, int shipId, List<Integer> crewIds) {
        // STEP 1: R1
        Planete planet = findPlanet(planetId);
        Vaisseau ship = findShip(shipId);
        List<Personnage> crew = findCrew(crewIds);
        // STEP 2: R2
        checkCapacity(ship, crew);
        // STEP 3: R3
        checkShipAvailable(ship);
        // STEP 4: Check ongoing missions
        checkOngoingMissions();
        // STEP 5: Create
        Mission mission = new Mission(nextId(), missionName, planet, ship, crew, MissionStatus.PLANNED);
        return missionRepository.save(mission);
    }

    private Planete findPlanet(int id) {
        return planetsRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Planet", id));
    }

    private Vaisseau findShip(int id) {
        return shipsRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Ship", id));
    }

    private List<Personnage> findCrew(List<Integer> ids) {
        return ids.stream()
                .map(id -> passengersRepository.findById(id)
                        .orElseThrow(() -> new NotFoundException("Character", id)))
                .toList();
    }

    private void checkCapacity(Vaisseau ship, List<Personnage> crew) {
        int maxCrew = ship.capacitePassagers() + 1;
        if (crew.size() > maxCrew) {
            throw new CrewTooLargeException(ship.nom(), maxCrew, crew.size());
        }
    }

    private void checkShipAvailable(Vaisseau ship) {
        missionRepository.findAll().stream()
                .filter(m -> m.ship().id() == ship.id() && m.status() != MissionStatus.COMPLETED)
                .findFirst()
                .ifPresent(m -> {
                    throw new ShipAlreadyEngagedException(ship.nom(), m.name());
                });
    }

    private int nextId() {
        return missionRepository.findAll().stream()
                .mapToInt(Mission::id)
                .max()
                .orElse(0) + 1;
    }

    public Mission complete(int id) {
        Mission mission = findOne(id);
        if (mission.status() == MissionStatus.COMPLETED) {
            throw new MissionAlreadyCompletedException(id);
        }
        return missionRepository.save(mission.complete());
    }

    public void checkOngoingMissions() {
        long count = missionRepository.findAll().stream()
                .filter(m -> m.status() == MissionStatus.PLANNED)
                .count();
        if (count >= 4) {
            throw new TooManyMissionsException();
        }
    }
}
