package com.supdevinci.rebelalliancemissionplanner.service;

import com.supdevinci.rebelalliancemissionplanner.model.Personnage;
import com.supdevinci.rebelalliancemissionplanner.model.Planete;
import com.supdevinci.rebelalliancemissionplanner.model.Vaisseau;
import com.supdevinci.rebelalliancemissionplanner.repository.PersonnageRepository;
import com.supdevinci.rebelalliancemissionplanner.repository.PlaneteRepository;
import com.supdevinci.rebelalliancemissionplanner.repository.VaisseauRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class CatalogService implements ICatalogService {
    private final VaisseauRepository shipsRepository;
    private final PersonnageRepository passengersRepository;
    private final PlaneteRepository planetsRepository;

    public CatalogService(VaisseauRepository shipsRepository, PersonnageRepository passengersRepository, PlaneteRepository planetsRepository) {
        this.shipsRepository = shipsRepository;
        this.passengersRepository = passengersRepository;
        this.planetsRepository = planetsRepository;
    }

    public List<Vaisseau> findAllShips() {
        return shipsRepository.findAll();
    }

    public List<Personnage> findAllPassengers() { return passengersRepository.findAll(); }

    public List<Planete> findAllPlanets() { return planetsRepository.findAll(); }
}
