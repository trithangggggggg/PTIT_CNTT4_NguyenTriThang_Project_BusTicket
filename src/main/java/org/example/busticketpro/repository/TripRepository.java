package org.example.busticketpro.repository;

import org.example.busticketpro.entity.Trip;
import org.example.busticketpro.entity.enums.TripStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

public interface TripRepository extends JpaRepository<Trip, Long> {

    boolean existsByBusId(Long busId);

    boolean existsByRouteId(Long routeId);

    boolean existsByRouteIdAndBusIdAndDepartureTime(Long routeId, Long busId, LocalDateTime departureTime);


    @Query("""
            SELECT t FROM Trip t
            JOIN FETCH t.route r
            JOIN FETCH r.origin
            JOIN FETCH r.destination
            JOIN FETCH t.bus
            WHERE r.origin.id = :originId
            AND r.destination.id = :destinationId
            AND t.departureTime >= :startTime
            AND t.departureTime < :endTime
            AND t.status = :status
            ORDER BY t.departureTime ASC
            """)
    List<Trip> searchTrips(
            @Param("originId") Long originId,
            @Param("destinationId") Long destinationId,
            @Param("startTime") LocalDateTime startTime,
            @Param("endTime") LocalDateTime endTime,
            @Param("status") TripStatus status
    );

    @Query("""
            SELECT t FROM Trip t
            JOIN FETCH t.route r
            JOIN FETCH r.origin
            JOIN FETCH r.destination
            JOIN FETCH t.bus
            WHERE t.id = :id
            """)
    Optional<Trip> findDetailById(@Param("id") Long id);
}