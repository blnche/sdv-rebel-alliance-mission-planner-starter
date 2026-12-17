package com.supdevinci.rebelalliancemissionplanner.model;

import java.util.List;

public record Mission(int id, String name, Planete planet, Vaisseau ship, List<Personnage> crew, MissionStatus status) {
    public Mission {
        if(name == null || name.isBlank()) {
            throw new IllegalArgumentException("Mission name is null or blank");
        }
    }

    public Mission complete() {
        return new Mission(id, name, planet, ship, crew, MissionStatus.COMPLETED);
    }
}
