package org.can.projet_can.service;

import org.can.projet_can.model.entity.SpectatorStats;
import org.can.projet_can.repository.SpectatorStatsRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class StatisticsService {

    @Autowired
    private SpectatorStatsRepository statsRepository;

    // 1. Top 10 des spectateurs les plus actifs
    public List<SpectatorStats> getTop10MostActiveSpectators() {
        List<SpectatorStats> allStats = statsRepository.findAllOrderByTotalMatchesDesc();
        return allStats.stream()
                .limit(10)
                .peek(stats -> stats.setRankingPosition(allStats.indexOf(stats) + 1))
                .toList();
    }

    // 2. Répartition par nationalité
    public Map<String, Long> getNationalityDistribution() {
        Map<String, Long> distribution = new HashMap<>();
        List<Object[]> results = statsRepository.getNationalityDistribution();

        for (Object[] result : results) {
            distribution.put((String) result[0], (Long) result[1]);
        }

        return distribution;
    }

    // 3. Répartition par type de ticket
    public Map<String, Long> getTicketTypeDistribution() {
        Map<String, Long> distribution = new HashMap<>();
        List<Object[]> results = statsRepository.getTicketTypeDistribution();

        for (Object[] result : results) {
            distribution.put((String) result[0], (Long) result[1]);
        }

        return distribution;
    }

    // 4. Répartition par catégorie comportementale
    public Map<String, Long> getBehaviourCategoryDistribution() {
        Map<String, Long> distribution = new HashMap<>();
        List<Object[]> results = statsRepository.getBehaviourCategoryDistribution();

        for (Object[] result : results) {
            distribution.put((String) result[0], (Long) result[1]);
        }

        return distribution;
    }

    // 5. Taux d'occupation des portes
    public Map<String, Long> getGateOccupation() {
        // À implémenter avec une requête spécifique
        return new HashMap<>();
    }

    // 6. Affluence par tribune
    public Map<String, Long> getTribuneAttendance() {
        // À implémenter avec une requête spécifique
        return new HashMap<>();
    }

    // 7. Générer un rapport complet
    public Map<String, Object> generateCompleteReport() {
        Map<String, Object> report = new HashMap<>();

        report.put("top10Spectators", getTop10MostActiveSpectators());
        report.put("nationalityDistribution", getNationalityDistribution());
        report.put("ticketTypeDistribution", getTicketTypeDistribution());
        report.put("behaviourDistribution", getBehaviourCategoryDistribution());
        report.put("totalSpectators", statsRepository.count());

        return report;
    }
}