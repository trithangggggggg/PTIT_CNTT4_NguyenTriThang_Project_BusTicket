package org.example.busticketpro.repository;

import org.example.busticketpro.entity.Ticket;
import org.example.busticketpro.entity.enums.TicketStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

public interface TicketRepository extends JpaRepository<Ticket, Long> {

    List<Ticket> findByStatus(TicketStatus status);

    List<Ticket> findByStatusAndExpiresAtBefore(
            TicketStatus status,
            LocalDateTime time
    );

    @Query("""
            SELECT t FROM Ticket t
            JOIN FETCH t.seat s
            JOIN FETCH s.trip tr
            JOIN FETCH tr.route r
            JOIN FETCH r.origin
            JOIN FETCH r.destination
            JOIN FETCH tr.bus
            WHERE t.ticketCode = :ticketCode
            AND t.phone = :phone
            """)
    Optional<Ticket> findDetailByTicketCodeAndPhone(
            @Param("ticketCode") String ticketCode,
            @Param("phone") String phone
    );

    // Check xem ghế có ticket với status nhất định hay không
    @Query("SELECT CASE WHEN COUNT(t) > 0 THEN true ELSE false END " +
            "FROM Ticket t WHERE t.status = :status AND t.seat.id = :seatId")
    boolean existsByStatusAndSeatId(
            @Param("status") TicketStatus status,
            @Param("seatId") Long seatId
    );

    // Tìm ticket theo userId (kèm chi tiết chuyến xe)
    @Query("""
            SELECT t FROM Ticket t
            JOIN FETCH t.seat s
            JOIN FETCH s.trip tr
            JOIN FETCH tr.route r
            JOIN FETCH r.origin
            JOIN FETCH r.destination
            JOIN FETCH tr.bus
            WHERE t.user.id = :userId
            ORDER BY t.bookedAt DESC
            """)
    List<Ticket> findByUserIdWithDetails(@Param("userId") Long userId);
    long countByStatus(TicketStatus status);
}