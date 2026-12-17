package com.supdevinci.rebelalliancemissionplanner.api;

import com.supdevinci.rebelalliancemissionplanner.dto.PassengerResponse;
import com.supdevinci.rebelalliancemissionplanner.dto.PlanetResponse;
import com.supdevinci.rebelalliancemissionplanner.dto.ShipResponse;
import com.supdevinci.rebelalliancemissionplanner.service.ICatalogService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("api")
public class CatalogController {
    private final ICatalogService service;

    public CatalogController(ICatalogService service) {
        this.service = service;
    }

    @GetMapping("ships")
    public List<ShipResponse> ships() {
        return service.findAllShips().stream()
                .map(ShipResponse::fromModel)
                .toList();
    }

    @GetMapping("planets")
    public List<PlanetResponse> planets() {
        return service.findAllPlanets().stream()
                .map(PlanetResponse::fromModel)
                .toList();
    }

    @GetMapping("passengers")
    public List<PassengerResponse> passengers() {
        return service.findAllPassengers().stream()
                .map(PassengerResponse::fromModel)
                .toList();
    }
}
