package com.supdevinci.rebelalliancemissionplanner.repository.swapi;

import java.util.List;

// Enveloppe de la réponse paginée de SWAPI
public record SwapiResponse(List<SwapiStarship> results) {}
