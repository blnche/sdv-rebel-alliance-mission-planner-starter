package com.supdevinci.rebelalliancemissionplanner.dto;

import com.supdevinci.rebelalliancemissionplanner.model.Planete;

public record PlanetResponse(
        int id,
        String planetName
) {
    public static PlanetResponse fromModel(Planete p) {
        return new PlanetResponse(p.id(), p.nom());
    }
}
