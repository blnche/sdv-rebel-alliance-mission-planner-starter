package com.supdevinci.rebelalliancemissionplanner.repository;

import com.supdevinci.rebelalliancemissionplanner.model.Mission;

import java.util.List;

// Enveloppe JSON : évite une liste nue dans le fichier et permet d'ajouter des données sans casser le format
record MissionStore(List<Mission> missions) {}
