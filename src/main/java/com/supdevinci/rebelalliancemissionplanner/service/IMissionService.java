package com.supdevinci.rebelalliancemissionplanner.service;

import com.supdevinci.rebelalliancemissionplanner.model.Mission;

import java.util.List;

public interface IMissionService {
    List<Mission> findAll();
    Mission findOne(int id);
    Mission create(String missionName, int planetId, int shipId, List<Integer> crewIds);
    Mission complete(int id);
    void checkOngoingMissions();
}
