package com.supdevinci.rebelalliancemissionplanner.dto;

import java.util.List;

public record MissionRequest(
        String missionName,
        Integer shipId,
        Integer planetId,
        List<Integer> crewIds
) {}
