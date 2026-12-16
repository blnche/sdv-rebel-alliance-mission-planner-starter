package com.supdevinci.rebelalliancemissionplanner.repository;

import com.supdevinci.rebelalliancemissionplanner.model.Mission;

import java.util.List;
import java.util.Optional;

public interface MissionRepository {
    List<Mission> findAll();

    Optional<Mission> findById(int id);

    Mission save(Mission mission);
}
