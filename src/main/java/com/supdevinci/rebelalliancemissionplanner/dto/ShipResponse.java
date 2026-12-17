package com.supdevinci.rebelalliancemissionplanner.dto;

import com.supdevinci.rebelalliancemissionplanner.model.Vaisseau;

public record ShipResponse(
        int id,
        String shipName,
        int shipCapacity
) {
    public static ShipResponse fromModel(Vaisseau v) {
        return new ShipResponse(v.id(), v.nom(), v.capacitePassagers());
    }
}
