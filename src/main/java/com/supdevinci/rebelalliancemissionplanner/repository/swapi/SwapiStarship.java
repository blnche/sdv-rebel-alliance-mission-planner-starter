package com.supdevinci.rebelalliancemissionplanner.repository.swapi;

// Représentation brute d'un vaisseau SWAPI, tous les champs sont des String
public record SwapiStarship(
        String name,
        String passengers,
        String url
) {}
