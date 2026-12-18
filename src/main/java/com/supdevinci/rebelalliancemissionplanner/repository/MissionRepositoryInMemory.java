package com.supdevinci.rebelalliancemissionplanner.repository;

import com.supdevinci.rebelalliancemissionplanner.model.Mission;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Repository;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Repository
@ConditionalOnProperty(name = "app.missions.storage", havingValue = "memory", matchIfMissing = true)
public class MissionRepositoryInMemory implements MissionRepository {

    private final List<Mission> MISSIONS  = new ArrayList<>();

    @Override
    public List<Mission> findAll() {
        return List.copyOf(MISSIONS);
    }

    @Override
    public Optional<Mission> findById(int id) {
        return MISSIONS.stream().filter(p -> p.id() == id).findFirst();
    }

    @Override
    public Mission save(Mission mission) {
        MISSIONS.removeIf(m -> m.id() == mission.id());
        MISSIONS.add(mission);
        return mission;
    }
}
