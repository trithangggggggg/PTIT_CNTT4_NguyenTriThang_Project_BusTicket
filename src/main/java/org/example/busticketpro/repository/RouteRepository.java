package org.example.busticketpro.repository;

import org.example.busticketpro.entity.Route;
import org.springframework.data.jpa.repository.JpaRepository;

public interface RouteRepository extends JpaRepository<Route, Long> {

    boolean existsByOriginIdAndDestinationId(Long originId, Long destinationId);
}