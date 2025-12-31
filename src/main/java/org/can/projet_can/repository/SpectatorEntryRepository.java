package org.can.projet_can.repository;

import org.can.projet_can.model.entity.SpectatorEntry;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface SpectatorEntryRepository extends JpaRepository<SpectatorEntry, String> {
    // Pour récupérer toutes les participations d'un spectateur
    List<SpectatorEntry> findBySpectatorId(String spectatorId);

    // Pour récupérer toutes les participations d'un match
    List<SpectatorEntry> findByMatchId(String matchId);


    @Query("SELECT s FROM SpectatorEntry s WHERE s.spectatorId = :spectatorId AND s.matchId = :matchId")
    Optional<SpectatorEntry> findBySpectatorIdAndMatchId(
            @Param("spectatorId") String spectatorId,
            @Param("matchId") String matchId
    );

    @Query("SELECT DISTINCT s.spectatorId FROM SpectatorEntry s ORDER BY s.spectatorId")
    List<String> findAllDistinctSpectatorIds();
}
