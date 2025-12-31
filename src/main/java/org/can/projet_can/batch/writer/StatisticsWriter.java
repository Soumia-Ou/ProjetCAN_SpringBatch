package org.can.projet_can.batch.writer;

import org.can.projet_can.model.entity.SpectatorStats;
import org.can.projet_can.repository.SpectatorStatsRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.batch.item.Chunk;
import org.springframework.batch.item.ItemWriter;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Component
public class StatisticsWriter implements ItemWriter<SpectatorStats> {

    private static final Logger logger = LoggerFactory.getLogger(StatisticsWriter.class);

    @Autowired
    private SpectatorStatsRepository statsRepository;

    @Override
    @Transactional
    public void write(Chunk<? extends SpectatorStats> chunk) throws Exception {
        List<? extends SpectatorStats> statsList = chunk.getItems();
        logger.info("=== ÉCRITURE DES STATISTIQUES ===");
        logger.info("Nombre de statistiques à enregistrer: {}", statsList.size());

        for (SpectatorStats stats : statsList) {
            if (stats != null) {
                try {
                    // Calculer le taux de fidélité (nombre de matchs / 10 matches au total)
                    double totalMatchesInTournament = 10.0; // À adapter selon la réalité
                    double fidelityRate = (stats.getTotalMatches() / totalMatchesInTournament) * 100;
                    stats.setFidelityRate(fidelityRate);

                    statsRepository.save(stats);
                    logger.info("Statistiques enregistrées pour: {} ({} matchs)",
                            stats.getSpectatorId(), stats.getTotalMatches());
                } catch (Exception e) {
                    logger.error("Erreur lors de l'enregistrement des stats pour {}: {}",
                            stats.getSpectatorId(), e.getMessage());
                }
            }
        }
        logger.info("=== FIN ÉCRITURE STATISTIQUES ===");
    }
}