package com.supdevinci.rebelalliancemissionplanner.repository.swapi;

import java.util.List;

// Enveloppe de la réponse paginée de SWAPI
record SwapiResponse(List<SwapiStarship> results) {}
