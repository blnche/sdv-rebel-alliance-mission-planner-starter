package com.supdevinci.rebelalliancemissionplanner.repository;

import com.supdevinci.rebelalliancemissionplanner.exception.SwapiUnavailableException;
import com.supdevinci.rebelalliancemissionplanner.model.Vaisseau;
import com.supdevinci.rebelalliancemissionplanner.repository.swapi.SwapiResponse;
import com.supdevinci.rebelalliancemissionplanner.repository.swapi.SwapiStarship;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Repository;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

import java.util.List;
import java.util.Optional;

@Repository
@ConditionalOnProperty(name = "app.catalog.source", havingValue = "swapi")
public class SwapiShipRepository implements VaisseauRepository {

    private final RestClient client;

    public SwapiShipRepository(@Value("${app.swapi.url}") String url) {
        this.client = RestClient.builder().baseUrl(url).build();
    }

    @Override
    public List<Vaisseau> findAll() {
        try {
            SwapiResponse response = client.get()
                    .uri("/starships/")
                    .retrieve()
                    .body(SwapiResponse.class);
            return response.results().stream()
                    .flatMap(s -> toShip(s).stream())
                    .toList();
        } catch (RestClientException e) {
            throw new SwapiUnavailableException("SWAPI is unreachable", e);
        }
    }

    @Override
    public Optional<Vaisseau> findById(int id) {
        return findAll().stream().filter(v -> v.id() == id).findFirst();
    }

    private Optional<Vaisseau> toShip(SwapiStarship s) {
        try {
            int id = extractId(s.url());
            int passengers = Integer.parseInt(s.passengers().replace(",", ""));
            return Optional.of(new Vaisseau(id, s.name(), passengers));
        } catch (NumberFormatException e) {
            return Optional.empty();
        }
    }

    private int extractId(String url) {
        String trimmed = url.endsWith("/") ? url.substring(0, url.length() - 1) : url;
        return Integer.parseInt(trimmed.substring(trimmed.lastIndexOf("/") + 1));
    }
}
