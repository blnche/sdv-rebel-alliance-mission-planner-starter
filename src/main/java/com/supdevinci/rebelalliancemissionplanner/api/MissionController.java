package com.supdevinci.rebelalliancemissionplanner.api;

import com.supdevinci.rebelalliancemissionplanner.dto.MissionRequest;
import com.supdevinci.rebelalliancemissionplanner.dto.MissionResponse;
import com.supdevinci.rebelalliancemissionplanner.model.Mission;
import com.supdevinci.rebelalliancemissionplanner.service.MissionService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("api/missions")
public class MissionController {
    private final MissionService service;

    public MissionController(MissionService service) {
        this.service = service;
    }

    @GetMapping
    public List<MissionResponse> list() {
        return service.findAll().stream()
                .map(MissionResponse::fromModel)
                .toList();
    }

    @GetMapping("{id}")
    public MissionResponse detail(@PathVariable int id) {
        return MissionResponse.fromModel(service.findOne(id));
    }

    @PostMapping
    public ResponseEntity<MissionResponse> create(@RequestBody MissionRequest mission) {
        Mission created = service.create(mission.missionName(), mission.planetId(), mission.shipId(), mission.crewIds());
        URI adresse = URI.create("/api/missions/" + created.id());
        return ResponseEntity.created(adresse).body(MissionResponse.fromModel(created));
    }
}
