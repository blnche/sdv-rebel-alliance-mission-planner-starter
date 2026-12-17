package com.supdevinci.rebelalliancemissionplanner.dto;

import com.supdevinci.rebelalliancemissionplanner.model.Personnage;

public record PassengerResponse(
        int id,
        String crewName
) {
    public static PassengerResponse fromModel(Personnage p) {
        return new PassengerResponse(p.id(), p.nom());
    }
}
