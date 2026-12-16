package com.supdevinci.rebelalliancemissionplanner.model;

import java.util.List;

public record Mission(int id, String name, Planete planet, Vaisseau ship, List<Personnage> crew) {
    public Mission {
        if(name == null || name.isBlank()) {
            throw new IllegalArgumentException("Mission name is null or blank");
        }
    }
}
