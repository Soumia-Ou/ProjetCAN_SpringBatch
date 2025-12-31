package org.can.projet_can.repository;

import org.can.projet_can.model.entity.SeatLocation;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface SeatLocationRepository extends JpaRepository<SeatLocation, Long> {

}
