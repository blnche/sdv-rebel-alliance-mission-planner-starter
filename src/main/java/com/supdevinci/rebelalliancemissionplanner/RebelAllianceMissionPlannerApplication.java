package com.supdevinci.rebelalliancemissionplanner;

import com.supdevinci.rebelalliancemissionplanner.model.Mission;
import com.supdevinci.rebelalliancemissionplanner.repository.MissionRepository;
import com.supdevinci.rebelalliancemissionplanner.repository.PersonnageRepository;
import com.supdevinci.rebelalliancemissionplanner.repository.PlaneteRepository;
import com.supdevinci.rebelalliancemissionplanner.repository.VaisseauRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Profile;

import java.util.Arrays;
import java.util.List;
import java.util.Scanner;

@SpringBootApplication
public class RebelAllianceMissionPlannerApplication {

    public static void main(String[] args) {
        SpringApplication.run(RebelAllianceMissionPlannerApplication.class, args);

        // user pick ship
        // user pick crew
        // user pick planet
        // create mission from previous user choices
        // create mission
    }

    @Bean
    @Profile("!test") // the console menu waits for keyboard input: never run it in tests
    CommandLineRunner ihm(VaisseauRepository ships,
                          PersonnageRepository passengers,
                          PlaneteRepository planets) {
        return args -> {
            Scanner scanner = new Scanner(System.in);

            System.out.println("Please enter the mission name: ");
            String missionName = scanner.nextLine();

            // ONE option: the ship
            ships.findAll().forEach(s ->
                    System.out.println("  " + s.id() + " - " + s.nom() + " (" + s.capacitePassagers() + " passengers)"));
            int shipId = readOne(scanner, "Please select a ship (id): ");

            // SEVERAL options: the crew
            passengers.findAll().forEach(p ->
                    System.out.println("  " + p.id() + " - " + p.nom()));
            List<Integer> crewIds = readMany(scanner, "Select the crew (ids separated by commas, e.g. 13,14,25): ");

            // ONE option: the planet (same pattern as the ship)
            planets.findAll().forEach(p -> System.out.println("  " + p.id() + " - " + p.nom()));
            int planetId = readOne(scanner, "Please select a planet (id): ");

        };

    }

    private static int readOne(Scanner scanner, String prompt) {
        while (true) {
            System.out.print(prompt);
            String line = scanner.nextLine().trim();
            try {
                return Integer.parseInt(line);
            } catch (NumberFormatException e) {
                System.out.println("'" + line + "' is not a number, try again.");
            }
        }
    }

    private static List<Integer> readMany(Scanner scanner, String prompt) {
        while (true) {
            System.out.print(prompt);
            String line = scanner.nextLine();
            try {
                List<Integer> ids = Arrays.stream(line.split(","))
                        .map(String::trim)
                        .filter(s -> !s.isEmpty())
                        .map(Integer::parseInt)
                        .toList();
                if (!ids.isEmpty()) return ids;
                System.out.println("Select at least one.");
            } catch (NumberFormatException e) {
                System.out.println("Use numbers separated by commas, try again.");
            }
        }
    }
};
