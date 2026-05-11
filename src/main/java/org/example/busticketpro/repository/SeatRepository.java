package org.example.busticketpro.repository;

import jakarta.persistence.LockModeType;
import org.example.busticketpro.entity.Seat;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface SeatRepository extends JpaRepository<Seat, Long> {

    boolean existsByTripId(Long tripId);

    long countByTripId(Long tripId);

    @Query("""
            SELECT s FROM Seat s
            JOIN FETCH s.trip t
            WHERE t.id = :tripId
            ORDER BY s.floor ASC, s.seatNumber ASC
            """)
    List<Seat> findByTripIdWithTrip(@Param("tripId") Long tripId);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("""
            SELECT s FROM Seat s
            JOIN FETCH s.trip t
            JOIN FETCH t.route r
            JOIN FETCH r.origin
            JOIN FETCH r.destination
            JOIN FETCH t.bus
            WHERE s.id = :seatId
            """)
    Optional<Seat> findByIdForUpdate(@Param("seatId") Long seatId);
}