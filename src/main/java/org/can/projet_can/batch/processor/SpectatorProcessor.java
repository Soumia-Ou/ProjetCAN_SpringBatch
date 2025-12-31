package org.can.projet_can.batch.processor;

import org.can.projet_can.model.entity.SpectatorEntry;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.batch.item.ItemProcessor;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;

@Component
public class SpectatorProcessor implements ItemProcessor<SpectatorEntry, SpectatorEntry> {

    private static final Logger logger = LoggerFactory.getLogger(SpectatorProcessor.class);

    @Override
    public SpectatorEntry process(SpectatorEntry spectatorEntry) throws Exception {
        logger.debug("=== PROCESSING START ===");
        logger.debug("Original: {} - {} - {}",
                spectatorEntry.getSpectatorId(),
                spectatorEntry.getMatchId(),
                spectatorEntry.getEntryTime());

        try {
            // 1. Validation
            validateSpectatorEntry(spectatorEntry);

            // 2. Normalisation
            normalizeData(spectatorEntry);

            // 3. Log détaillé pour debug
            if (logger.isDebugEnabled()) {
                logger.debug("Processed: {}", spectatorEntry.getSpectatorId());
                if (spectatorEntry.getSeatLocation() != null) {
                    logger.debug("Location: {} {} Rang:{} Siège:{}",
                            spectatorEntry.getSeatLocation().getTribune(),
                            spectatorEntry.getSeatLocation().getBloc(),
                            spectatorEntry.getSeatLocation().getRang(),
                            spectatorEntry.getSeatLocation().getSiege());
                }
            }

            return spectatorEntry;

        } catch (Exception e) {
            logger.error("ERREUR processing: {}", spectatorEntry.getSpectatorId(), e);
            // Pour Spring Batch, il vaut mieux relancer l'exception
            throw e;
        }
    }

    private void validateSpectatorEntry(SpectatorEntry entry) {
        if (entry.getSpectatorId() == null || entry.getSpectatorId().trim().isEmpty()) {
            throw new IllegalArgumentException("Spectator ID is required");
        }
        if (entry.getMatchId() == null || entry.getMatchId().trim().isEmpty()) {
            throw new IllegalArgumentException("Match ID is required");
        }
        if (entry.getEntryTime() == null) {
            throw new IllegalArgumentException("Entry time is required");
        }
        if (entry.getEntryTime().isAfter(LocalDateTime.now().plusDays(1))) {
            throw new IllegalArgumentException("Entry time cannot be in the future");
        }
        if (entry.getAge() != null && (entry.getAge() < 0 || entry.getAge() > 120)) {
            throw new IllegalArgumentException("Age must be between 0 and 120");
        }
        if (entry.getSeatLocation() != null) {
            validateSeatLocation(entry.getSeatLocation());
        }

        logger.trace("Validation OK pour: {}", entry.getSpectatorId());
    }

    private void validateSeatLocation(org.can.projet_can.model.entity.SeatLocation seatLocation) {
        if (seatLocation.getTribune() == null || seatLocation.getTribune().trim().isEmpty()) {
            throw new IllegalArgumentException("Tribune is required in seat location");
        }
        if (seatLocation.getSiege() == null || seatLocation.getSiege() <= 0) {
            throw new IllegalArgumentException("Valid seat number is required");
        }
        if (seatLocation.getRang() != null && seatLocation.getRang() <= 0) {
            throw new IllegalArgumentException("Row must be positive");
        }
    }

    private void normalizeData(SpectatorEntry entry) {
        // Normaliser les IDs
        entry.setSpectatorId(entry.getSpectatorId().toUpperCase().trim());
        entry.setMatchId(entry.getMatchId().toUpperCase().trim());

        // Normaliser les textes
        if (entry.getNationality() != null) {
            entry.setNationality(entry.getNationality().trim());
        }
        if (entry.getTicketType() != null) {
            entry.setTicketType(entry.getTicketType().toUpperCase().trim());
        }
        if (entry.getGate() != null) {
            entry.setGate(entry.getGate().trim());
        }
        if (entry.getTicketNumber() != null) {
            entry.setTicketNumber(entry.getTicketNumber().trim());
        }

        // Normaliser la location si présente
        if (entry.getSeatLocation() != null) {
            entry.getSeatLocation().setTribune(
                    entry.getSeatLocation().getTribune().trim());
            if (entry.getSeatLocation().getBloc() != null) {
                entry.getSeatLocation().setBloc(
                        entry.getSeatLocation().getBloc().trim());
            }
        }

        logger.trace("Normalisation OK pour: {}", entry.getSpectatorId());
    }
}