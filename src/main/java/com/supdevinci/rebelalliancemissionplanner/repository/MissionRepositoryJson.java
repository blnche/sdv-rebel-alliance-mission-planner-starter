package com.supdevinci.rebelalliancemissionplanner.repository;

import com.supdevinci.rebelalliancemissionplanner.exception.StorageException;
import com.supdevinci.rebelalliancemissionplanner.model.Mission;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Repository;
import tools.jackson.core.JacksonException;
import tools.jackson.databind.json.JsonMapper;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Repository
@ConditionalOnProperty(name = "app.missions.storage", havingValue = "file")
public class MissionRepositoryJson implements MissionRepository {

    private static final Logger log = LoggerFactory.getLogger(MissionRepositoryJson.class);

    private final Path file;
    private final JsonMapper mapper;

    public MissionRepositoryJson(@Value("${app.missions.file}") Path file, JsonMapper mapper) {
        this.file = file;
        this.mapper = mapper;
    }

    @Override
    public List<Mission> findAll() {
        if (!Files.exists(file)) {
            return List.of();
        }
        try {
            return mapper.readValue(file, MissionStore.class).missions();
        } catch (JacksonException e) {
            log.error("Corrupted missions file: {}", file, e);
            throw new StorageException("Lecture impossible : " + file, e);
        }
    }

    @Override
    public Optional<Mission> findById(int id) {
        return findAll().stream().filter(m -> m.id() == id).findFirst();
    }

    @Override
    public Mission save(Mission mission) {
        try {
            Files.createDirectories(file.getParent());
            // Récupérer la liste existante
            List<Mission> missions = new ArrayList<>(findAll());
            missions.removeIf(m -> m.id() == mission.id());
            missions.add(mission);
            // Ecrire le fichier
            mapper.writeValue(file.toFile(), new MissionStore(missions));
        } catch (IOException e) {
            log.error("Failed to write missions file: {}", file, e);
            throw new StorageException("Impossible d'écrire : " + file, e);
        }
        return mission;
    }
}
