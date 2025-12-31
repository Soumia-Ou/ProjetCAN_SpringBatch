package org.can.projet_can.batch.writer;

import jakarta.persistence.EntityManager;
import org.can.projet_can.model.entity.SeatLocation;
import org.can.projet_can.model.entity.SpectatorEntry;
import org.can.projet_can.repository.SeatLocationRepository;
import org.can.projet_can.repository.SpectatorEntryRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.batch.item.Chunk;
import org.springframework.batch.item.ItemWriter;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
public class SpectatorEntryWriter implements ItemWriter<SpectatorEntry> {

    private static final Logger logger = LoggerFactory.getLogger(SpectatorEntryWriter.class);

    @Autowired
    private SpectatorEntryRepository spectatorEntryRepository;

    @Autowired
    private SeatLocationRepository seatLocationRepository;

    @Autowired
    private EntityManager entityManager; // Ajouté pour gérer le merge

    @Override
    @Transactional
    public void write(Chunk<? extends SpectatorEntry> chunk) throws Exception {
        logger.info("=== DEBUT ECRITURE BATCH ===");
        logger.info("Nombre d'entrées à traiter: {}", chunk.size());

        int savedCount = 0;
        int skippedCount = 0;

        for (SpectatorEntry entry : chunk) {
            try {
                // Afficher plus d'informations pour le debug
                logger.debug("Traitement: {} - Match: {} - Ticket: {}",
                        entry.getSpectatorId(), entry.getMatchId(), entry.getTicketNumber());

                // Vérifier si l'entrée existe déjà
                boolean exists = spectatorEntryRepository
                        .findBySpectatorIdAndMatchId(entry.getSpectatorId(), entry.getMatchId())
                        .isPresent();

                if (!exists) {
                    // Gérer correctement les entités détachées
                    if (entry.getSeatLocation() != null) {
                        logger.debug("Sauvegarde du siège: {} - Bloc: {}",
                                entry.getSeatLocation().getTribune(),
                                entry.getSeatLocation().getBloc());

                        // Option 1: Utiliser merge pour les entités détachées
                        SeatLocation mergedSeat = entityManager.merge(entry.getSeatLocation());
                        entry.setSeatLocation(mergedSeat);

                        // Option 2: Sauvegarder d'abord (alternative)
                        // SeatLocation savedSeat = seatLocationRepository.save(entry.getSeatLocation());
                        // entry.setSeatLocation(savedSeat);
                    } else {
                        logger.warn("Pas de location pour: {}", entry.getSpectatorId());
                    }

                    // Sauvegarder l'entrée (avec cascade si configurée)
                    SpectatorEntry savedEntry = spectatorEntryRepository.save(entry);

                    // Vérifier que l'ID a été généré
                    if (savedEntry.getSpectatorId() != null) {
                        logger.debug("Sauvegardé avec succès: {}", savedEntry.getSpectatorId());
                    }

                    savedCount++;
                } else {
                    logger.debug("Entrée déjà existante - Skipping: {} - {}",
                            entry.getSpectatorId(), entry.getMatchId());
                    skippedCount++;
                }
            } catch (Exception e) {
                logger.error("ERREUR lors de la sauvegarde de: {}", entry.getSpectatorId(), e);
                // Optionnel: relancer l'exception pour faire échouer le job
                throw new RuntimeException("Erreur sauvegarde entrée: " + entry.getSpectatorId(), e);
            }
        }

        logger.info("=== FIN ECRITURE BATCH ===");
        logger.info("Sauvegardés: {}, Sautés: {}", savedCount, skippedCount);

        // Flush pour s'assurer que tout est écrit
        entityManager.flush();
    }
}