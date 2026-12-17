package com.supdevinci.rebelalliancemissionplanner.api;

import com.supdevinci.rebelalliancemissionplanner.dto.MissionRequest;
import com.supdevinci.rebelalliancemissionplanner.dto.MissionResponse;
import com.supdevinci.rebelalliancemissionplanner.model.Mission;
import com.supdevinci.rebelalliancemissionplanner.service.IMissionService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("api/missions")
public class MissionController {
    private final IMissionService service;
    private final static Logger log = LoggerFactory.getLogger(MissionController.class);

    public MissionController(IMissionService service) {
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
        log.info("Mission created with success");
        return ResponseEntity.created(adresse).body(MissionResponse.fromModel(created));
    }

    @PostMapping("{id}/complete")
    public MissionResponse complete(@PathVariable int id) { return MissionResponse.fromModel(service.complete(id)); }
}
