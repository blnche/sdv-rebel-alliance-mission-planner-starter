package com.supdevinci.rebelalliancemissionplanner.dto;

import com.supdevinci.rebelalliancemissionplanner.model.Mission;

import java.util.List;

public record MissionResponse(
        int missionId,
        String missionName,
        String planetName,
        String shipName,
        List<String> crewNames,
        String status
) {
    public static MissionResponse fromModel(Mission m) {
        List<String> crewNames = new java.util.ArrayList<>();
        for (var p : m.crew()) {
            crewNames.add(p.nom());
        }
        return new MissionResponse(m.id(), m.name(), m.planet().nom(), m.ship().nom(), crewNames, m.status().name());
    }
}
