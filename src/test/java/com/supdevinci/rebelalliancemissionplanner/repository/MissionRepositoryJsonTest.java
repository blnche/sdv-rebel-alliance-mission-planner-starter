package com.supdevinci.rebelalliancemissionplanner.repository;

import com.supdevinci.rebelalliancemissionplanner.exception.StorageException;
import com.supdevinci.rebelalliancemissionplanner.model.*;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import tools.jackson.databind.json.JsonMapper;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

public class MissionRepositoryJsonTest {

    @TempDir
    Path dossier;

    private MissionRepositoryJson repo(Path fichier) {
        return new MissionRepositoryJson(fichier, JsonMapper.builder().build());
    }

    @Test
    void writeThenReadTheSameMission() {
        Path fichier = dossier.resolve("missions.json");
        Mission mission = new Mission(1, "Operation Tatooine",
                new Planete(1, "Tatooine"),
                new Vaisseau(10, "Millennium Falcon", 6),
                List.of(new Personnage(1, "Luke Skywalker")),
                MissionStatus.PLANNED);

        repo(fichier).save(mission);

        assertThat(repo(fichier).findAll()).containsExactly(mission);
    }

    @Test
    void emptyListWhenFileDoesNotExist() {
        Path fichier = dossier.resolve("missions.json");

        assertThat(repo(fichier).findAll()).isEmpty();
    }

    @Test
    void corruptedFileThrowsException() throws IOException {
        Path fichier = dossier.resolve("missions.json");
        Files.writeString(fichier, "{ pas du json");

        assertThatThrownBy(() -> repo(fichier).findAll())
                .isInstanceOf(StorageException.class)
                .hasMessageContaining("missions.json");
    }
}
