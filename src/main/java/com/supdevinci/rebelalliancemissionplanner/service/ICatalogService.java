package com.supdevinci.rebelalliancemissionplanner.service;

import com.supdevinci.rebelalliancemissionplanner.model.Personnage;
import com.supdevinci.rebelalliancemissionplanner.model.Planete;
import com.supdevinci.rebelalliancemissionplanner.model.Vaisseau;

import java.util.List;

public interface ICatalogService {
    List<Vaisseau> findAllShips();
    List<Personnage> findAllPassengers();
    List<Planete> findAllPlanets();
}
