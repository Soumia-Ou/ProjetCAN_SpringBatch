package org.can.projet_can.batch.processor;


import org.can.projet_can.model.entity.SpectatorEntry;
import org.can.projet_can.model.entity.SpectatorStats;
import org.can.projet_can.repository.SpectatorEntryRepository;
import org.springframework.batch.item.ItemProcessor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import java.time.Duration;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.*;
import java.util.stream.Collectors;

@Component
public class StatisticsProcessor implements ItemProcessor<String, SpectatorStats> {

    @Autowired
    private SpectatorEntryRepository spectatorEntryRepository;

    @Override
    public SpectatorStats process(String spectatorId) throws Exception {
        // Récupérer toutes les entrées du spectateur
        List<SpectatorEntry> entries = spectatorEntryRepository.findBySpectatorId(spectatorId);

        if (entries.isEmpty()) {
            return null;
        }

        SpectatorStats stats = new SpectatorStats(spectatorId);

        // 1. Calculer le nombre total de matchs
        stats.setTotalMatches(entries.size());

        // 2. Déterminer la nationalité (la plus fréquente)
        String mostFrequentNationality = entries.stream()
                .collect(Collectors.groupingBy(SpectatorEntry::getNationality, Collectors.counting()))
                .entrySet().stream()
                .max(Map.Entry.comparingByValue())
                .map(Map.Entry::getKey)
                .orElse("Inconnue");
        stats.setNationality(mostFrequentNationality);

        // 3. Déterminer le type de ticket (le plus fréquent)
        String mostFrequentTicketType = entries.stream()
                .collect(Collectors.groupingBy(SpectatorEntry::getTicketType, Collectors.counting()))
                .entrySet().stream()
                .max(Map.Entry.comparingByValue())
                .map(Map.Entry::getKey)
                .orElse("Standard");
        stats.setTicketType(mostFrequentTicketType);

        // 4. Calculer les statistiques d'arrivée
        calculateArrivalStatistics(stats, entries);

        // 5. Déterminer la catégorie comportementale
        stats.updateBehaviourCategory();

        // 6. Déterminer la porte la plus utilisée
        String mostUsedGate = entries.stream()
                .collect(Collectors.groupingBy(SpectatorEntry::getGate, Collectors.counting()))
                .entrySet().stream()
                .max(Map.Entry.comparingByValue())
                .map(Map.Entry::getKey)
                .orElse("Inconnue");
        stats.setGateMostUsed(mostUsedGate);

        // 7. Déterminer la tribune la plus utilisée
        String mostUsedTribune = entries.stream()
                .filter(e -> e.getSeatLocation() != null)
                .collect(Collectors.groupingBy(e -> e.getSeatLocation().getTribune(), Collectors.counting()))
                .entrySet().stream()
                .max(Map.Entry.comparingByValue())
                .map(Map.Entry::getKey)
                .orElse("Inconnue");
        stats.setTribuneMostUsed(mostUsedTribune);

        // 8. Dates du premier et dernier match
        entries.stream()
                .map(SpectatorEntry::getEntryTime)
                .min(LocalDateTime::compareTo)
                .ifPresent(stats::setFirstMatchDate);

        entries.stream()
                .map(SpectatorEntry::getEntryTime)
                .max(LocalDateTime::compareTo)
                .ifPresent(stats::setLastMatchDate);

        return stats;
    }

    private void calculateArrivalStatistics(SpectatorStats stats, List<SpectatorEntry> entries) {
        List<Integer> arrivalMinutesList = new ArrayList<>();

        for (SpectatorEntry entry : entries) {
            // Hypothèse : les matchs commencent à 20h00
            LocalDateTime matchStartTime = entry.getEntryTime().toLocalDate().atTime(20, 0);
            Duration duration = Duration.between(entry.getEntryTime(), matchStartTime);
            long minutes = duration.toMinutes();

            if (minutes > 0) {
                arrivalMinutesList.add((int) minutes);
            }
        }

        if (!arrivalMinutesList.isEmpty()) {
            stats.setMinArrivalMinutes(arrivalMinutesList.stream().min(Integer::compare).orElse(0));
            stats.setMaxArrivalMinutes(arrivalMinutesList.stream().max(Integer::compare).orElse(0));
            stats.setAverageArrivalMinutes((int) arrivalMinutesList.stream()
                    .mapToInt(Integer::intValue)
                    .average()
                    .orElse(0));
        }
    }
}