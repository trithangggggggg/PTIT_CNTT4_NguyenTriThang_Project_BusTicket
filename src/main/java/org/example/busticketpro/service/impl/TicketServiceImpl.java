package org.example.busticketpro.service.impl;

import lombok.RequiredArgsConstructor;
import org.example.busticketpro.entity.Seat;
import org.example.busticketpro.entity.Ticket;
import org.example.busticketpro.entity.Trip;
import org.example.busticketpro.entity.enums.SeatStatus;
import org.example.busticketpro.entity.enums.TicketStatus;
import org.example.busticketpro.repository.SeatRepository;
import org.example.busticketpro.repository.TicketRepository;
import org.example.busticketpro.service.TicketService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
// Triển khai TicketService, quản lý vé
public class TicketServiceImpl implements TicketService {

    private final TicketRepository ticketRepository;
    private final SeatRepository seatRepository;

    @Override
    // Triển khai lấy vé chờ
    public List<Ticket> findPendingTickets() {
        return ticketRepository.findByStatus(TicketStatus.PENDING);
    }

    @Override
    @Transactional
    // Triển khai xác nhận thanh toán
    public void confirmPayment(Long ticketId) {

        Ticket ticket = ticketRepository.findById(ticketId)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy vé"));

        if (ticket.getStatus() != TicketStatus.PENDING) {
            throw new RuntimeException("Chỉ có thể xác nhận vé đang chờ thanh toán");
        }

        if (ticket.getExpiresAt() != null && ticket.getExpiresAt().isBefore(LocalDateTime.now())) {

            Seat seat = ticket.getSeat();

            ticket.setStatus(TicketStatus.EXPIRED);

            seat.setStatus(SeatStatus.AVAILABLE);
            seat.setHoldUntil(null);

            seatRepository.save(seat);
            ticketRepository.save(ticket);

            throw new RuntimeException("Vé đã quá hạn thanh toán");
        }

        Seat seat = ticket.getSeat();

        if (seat == null) {
            throw new RuntimeException("Dữ liệu ghế không hợp lệ");
        }

        if (seat.getStatus() != SeatStatus.PENDING) {
            throw new RuntimeException("Ghế không ở trạng thái chờ");
        }

        ticket.setStatus(TicketStatus.PAID);

        seat.setStatus(SeatStatus.BOOKED);
        seat.setHoldUntil(null);

        seatRepository.save(seat);
        ticketRepository.save(ticket);
    }

    @Override
    @Transactional
    public void cancelExpiredTickets() {

        List<Ticket> expiredTickets =
                ticketRepository.findByStatusAndExpiresAtBefore(
                        TicketStatus.PENDING,
                        LocalDateTime.now()
                );

        for (Ticket ticket : expiredTickets) {

            ticket.setStatus(TicketStatus.EXPIRED);

            Seat seat = ticket.getSeat();

            if (seat != null) {

                seat.setStatus(SeatStatus.AVAILABLE);
                seat.setHoldUntil(null);

                seatRepository.save(seat);
            }

            ticketRepository.save(ticket);
        }
    }

    @Override
    @Transactional
    // Triển khai hủy vé bởi hành khách
    public void cancelTicketByPassenger(Long ticketId, Long userId) {

        Ticket ticket = ticketRepository.findById(ticketId)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy vé"));

        if (ticket.getUser() == null
                || !ticket.getUser().getId().equals(userId)) {

            throw new RuntimeException("Bạn không có quyền hủy vé này");
        }

        if (ticket.getStatus() == TicketStatus.CANCELLED
                || ticket.getStatus() == TicketStatus.EXPIRED) {

            throw new RuntimeException("Vé đã bị hủy hoặc hết hạn");
        }

        Seat seat = ticket.getSeat();
        if (seat == null || seat.getTrip() == null) {
            throw new RuntimeException(
                    "Dữ liệu ghế hoặc chuyến xe không hợp lệ"
            );
        }

        Trip trip = seat.getTrip();

        LocalDateTime cancelDeadline =
                trip.getDepartureTime().minusHours(12);

        if (LocalDateTime.now().isAfter(cancelDeadline)) {
            throw new RuntimeException(
                    "Chỉ được hủy vé trước giờ khởi hành ít nhất 12 tiếng"
            );
        }

        ticket.setStatus(TicketStatus.CANCELLED);

        if (seat.getStatus() == SeatStatus.BOOKED
                || seat.getStatus() == SeatStatus.PENDING) {

            seat.setStatus(SeatStatus.AVAILABLE);
            seat.setHoldUntil(null);
        }

        seatRepository.save(seat);
        ticketRepository.save(ticket);
    }

    @Override
    @Transactional
    // Triển khai hủy vé bởi nhân viên
    public void cancelTicketByStaff(Long ticketId) {

        Ticket ticket = ticketRepository.findById(ticketId)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy vé"));

        // Staff chỉ có thể hủy vé PENDING (chưa thanh toán)
        if (ticket.getStatus() != TicketStatus.PENDING) {
            throw new RuntimeException("Chỉ có thể hủy vé đang chờ thanh toán (status = PENDING)");
        }

        // Check xem vé còn trong thời hạn 30 phút không
        LocalDateTime now = LocalDateTime.now();
        if (ticket.getExpiresAt() != null && ticket.getExpiresAt().isBefore(now)) {
            throw new RuntimeException("Vé này đã hết hạn");
        }

        Seat seat = ticket.getSeat();

        if (seat == null) {
            throw new RuntimeException("Dữ liệu ghế không hợp lệ");
        }

        ticket.setStatus(TicketStatus.CANCELLED);

        if (seat.getStatus() == SeatStatus.PENDING) {
            seat.setStatus(SeatStatus.AVAILABLE);
            seat.setHoldUntil(null);
        }

        seatRepository.save(seat);
        ticketRepository.save(ticket);
    }


}