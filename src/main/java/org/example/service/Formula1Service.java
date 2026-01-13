package org.example.service;

import org.example.model.*;
import org.example.repository.Formula1Repository;

import java.io.BufferedWriter;
import java.io.FileWriter;
import java.io.IOException;
import java.util.*;
import java.util.stream.Collectors;

public class Formula1Service {
    private List<Fahrer> fahrern;
    private List<RennenEreignis> ereignissen;
    private List<Strafe> strafen;
    private final Formula1Repository repository;

    public Formula1Service() {
        this.repository = new Formula1Repository();
    }

    public void loadData() {
        this.fahrern = repository.loadFahrer("drivers.json");
        this.ereignissen = repository.loadEreignis("events.json");
        this.strafen = repository.loadStrafe("penalties.json");

        System.out.println("Fahrer loaded: " + fahrern.size());
        System.out.println("Events loaded: " + ereignissen.size());
        System.out.println("Penalties loaded: " + strafen.size());
    }

    public void printAllFahrer() {
        for (Fahrer f : fahrern) {
            System.out.println(f);
        }
    }

    // 2. Filtrare
    public void filterByTeam(String team) {
        System.out.println("Filter results (Team " + team + ", ACTIVE):");
        fahrern.stream()
                .filter(f -> f.getTeam().equals(team) && f.getStatus() == FahrerStatus.ACTIVE)
                .forEach(System.out::println);
    }

    // 3. Sortare
    public List<Fahrer> getSortedFahrer() {
        return fahrern.stream()
                .sorted(Comparator.comparingInt(Fahrer::getSkillLevel).reversed()
                        .thenComparing(Fahrer::getName))
                .collect(Collectors.toList());
    }

    // 4. Scriere in fisier
    public void writeSortedFahrerToFile() {
        List<Fahrer> sorted = getSortedFahrer();
        try (BufferedWriter writer = new BufferedWriter(new FileWriter("drivers_sorted.txt"))) {
            for (Fahrer f : sorted) {
                writer.write(f.toString());
                writer.newLine();
            }
            System.out.println("Fisierul drivers_sorted.txt a fost creat.");
        } catch (IOException e) {
            e.printStackTrace();
        }
    }


    // 5 si 6
    // Metoda ajutatoare pentru a calcula punctele (folosita si la Task 5 si la Task 6)
    private int getComputedPoints(RennenEreignis e) {
        switch (e.getTyp()) {
            case OVERTAKE:
                return e.getBasePoints() + 1;
            case FASTEST_LAP:
                return e.getBasePoints() + 2 * (e.getLap() % 3);
            case TRACK_LIMITS:
                return e.getBasePoints() - 5;
            case COLLISION:
                return e.getBasePoints() - 10 - e.getLap();
            case PIT_STOP:
                if (e.getLap() <= 10) {
                    return e.getBasePoints() + 2;
                } else {
                    return e.getBasePoints();
                }
            default:
                return e.getBasePoints();
        }
    }

    // 5. Calcul puncte evenimente
    public void calculateEventPoints() {
        int limit = Math.min(5, ereignissen.size());
        for (int i = 0; i < limit; i++) {
            RennenEreignis e = ereignissen.get(i);
            int computed = getComputedPoints(e);
            System.out.println("Event " + e.getId() + " -> raw=" + e.getBasePoints() + " -> computed=" + computed);
        }
    }

    // 6. Ranking
    public void printTop5Ranking() {
        Map<Integer, Integer> scores = new HashMap<>();

        // 1. Initializam scorurile cu 0
        for (Fahrer f : fahrern) scores.put(f.getId(), 0);

        // 2. Adaugam puncte din evenimente
        for (RennenEreignis e : ereignissen) {
            scores.put(e.getFahrerId(), scores.getOrDefault(e.getFahrerId(), 0) + getComputedPoints(e));
        }

        // 3. Scadem secundele de penalizare
        for (Strafe s : strafen) {
            scores.put(s.getFahrerId(), scores.getOrDefault(s.getFahrerId(), 0) - s.getSeconds());
        }

        // 4. Sortam lista soferilor
        List<Fahrer> sortedDrivers = fahrern.stream()
                .sorted((f1, f2) -> {
                    int score1 = scores.get(f1.getId());
                    int score2 = scores.get(f2.getId());
                    // totalScore absteigend
                    if (score1 != score2) return Integer.compare(score2, score1);
                    // bei Gleichstand name aufsteigend
                    return f1.getName().compareTo(f2.getName());
                })
                .collect(Collectors.toList());

        // 5. Afisam Top 5
        System.out.println("Top 5 Drivers:");

        int topLimit = Math.min(5, sortedDrivers.size());
        for (int i = 0; i < topLimit; i++) {
            Fahrer f = sortedDrivers.get(i);
            System.out.println((i + 1) + ". " + f.getName() + " (" + f.getTeam() + ") -> " + scores.get(f.getId()));
        }

        // 6. Afisam Winning Team
        if (!sortedDrivers.isEmpty()) {
            System.out.println("Winning team: " + sortedDrivers.get(0).getTeam());
        }
    }

    public void generateReport() {

        Map<EreignisTyp, Integer> counts = new HashMap<>();
        for (RennenEreignis e : ereignissen) {
            counts.put(e.getTyp(), counts.getOrDefault(e.getTyp(), 0) + 1);
        }

        List<Map.Entry<EreignisTyp, Integer>> sortedEntries = new ArrayList<>(counts.entrySet());
        sortedEntries.sort((e1, e2) -> e2.getValue().compareTo(e1.getValue()));

        try (BufferedWriter writer = new BufferedWriter(new FileWriter("race_report.txt"))) {
            for (Map.Entry<EreignisTyp, Integer> entry : sortedEntries) {
                writer.write(entry.getKey() + " -> " + entry.getValue());
                writer.newLine();
            }
            System.out.println("Fisierul race_report.txt a fost creat.");
        } catch (IOException e) {
            e.printStackTrace();
        }
    }


}
