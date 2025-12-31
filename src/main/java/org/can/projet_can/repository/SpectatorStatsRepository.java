package org.can.projet_can.repository;

import org.can.projet_can.model.entity.SpectatorStats;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface SpectatorStatsRepository extends JpaRepository<SpectatorStats, String> {

    @Query("SELECT s FROM SpectatorStats s ORDER BY s.totalMatches DESC")
    List<SpectatorStats> findAllOrderByTotalMatchesDesc();

    @Query("SELECT s.nationality, COUNT(s) FROM SpectatorStats s GROUP BY s.nationality")
    List<Object[]> getNationalityDistribution();

    @Query("SELECT s.ticketType, COUNT(s) FROM SpectatorStats s GROUP BY s.ticketType")
    List<Object[]> getTicketTypeDistribution();

    @Query("SELECT s.behaviourCategory, COUNT(s) FROM SpectatorStats s GROUP BY s.behaviourCategory")
    List<Object[]> getBehaviourCategoryDistribution();
}
