package org.example.busticketpro.service.impl;

import lombok.RequiredArgsConstructor;
import org.example.busticketpro.dto.*;
import org.example.busticketpro.entity.*;
import org.example.busticketpro.entity.enums.SeatStatus;
import org.example.busticketpro.entity.enums.TicketStatus;
import org.example.busticketpro.entity.enums.TripStatus;
import org.example.busticketpro.repository.SeatRepository;
import org.example.busticketpro.repository.TicketRepository;
import org.example.busticketpro.repository.TripRepository;
import org.example.busticketpro.repository.UserRepository;
import org.example.busticketpro.service.BookingService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
// Triển khai BookingService, xử lý tìm kiếm, đặt vé, tra cứu
public class BookingServiceImpl implements BookingService {

    private final TripRepository tripRepository;
    private final SeatRepository seatRepository;
    private final TicketRepository ticketRepository;
    private final UserRepository userRepository;

    @Override
    @Transactional(readOnly = true)
    // Triển khai tìm kiếm chuyến
    public List<TripResultDTO> searchTrips(TripSearchRequestDTO requestDTO) {
        if (requestDTO.getOriginId() == null
                || requestDTO.getDestinationId() == null
                || requestDTO.getDepartureDate() == null) {
            return List.of();
        }

        LocalDateTime startTime = requestDTO.getDepartureDate().atStartOfDay();
        LocalDateTime endTime = startTime.plusDays(1);

        return tripRepository.searchTrips(
                        requestDTO.getOriginId(),
                        requestDTO.getDestinationId(),
                        startTime,
                        endTime,
                        TripStatus.SCHEDULED
                )
                .stream()
                .map(this::toTripResultDTO)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    // Triển khai lấy chi tiết chuyến
    public TripResultDTO findTripDetail(Long tripId) {
        Trip trip = tripRepository.findDetailById(tripId)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy chuyến xe"));

        return toTripResultDTO(trip);
    }

    @Override
    @Transactional
    // Triển khai lấy ghế, cập nhật trạng thái ghế
    public List<SeatViewDTO> findSeatsByTripId(Long tripId) {
        List<Seat> seats = seatRepository.findByTripIdWithTrip(tripId);

        LocalDateTime now = LocalDateTime.now();
        boolean hasChanges = false;

        for (Seat seat : seats) {
            // Nếu ghế là BOOKED, kiểm tra xem có ticket PAID hay không
            if (seat.getStatus() == SeatStatus.BOOKED) {
                boolean hasPaidTicket = ticketRepository.existsByStatusAndSeatId(
                        TicketStatus.PAID,
                        seat.getId()
                );
                if (!hasPaidTicket) {
                    // Nếu không có ticket PAID, set lại về AVAILABLE
                    seat.setStatus(SeatStatus.AVAILABLE);
                    seat.setHoldUntil(null);
                    hasChanges = true;
                }
            }
            // Nếu ghế là PENDING, kiểm tra xem hết hạn hay có ticket PAID
            else if (seat.getStatus() == SeatStatus.PENDING) {
                // Check xem có ticket PAID cho ghế này không (trường hợp xác nhận sau khi lấy seats)
                boolean hasPaidTicket = ticketRepository.existsByStatusAndSeatId(
                        TicketStatus.PAID,
                        seat.getId()
                );
                if (hasPaidTicket) {
                    seat.setStatus(SeatStatus.BOOKED);
                    seat.setHoldUntil(null);
                    hasChanges = true;
                } else if (seat.getHoldUntil() != null && seat.getHoldUntil().isBefore(now)) {
                    // Ticket PENDING hết hạn → trả lại ghế
                    seat.setStatus(SeatStatus.AVAILABLE);
                    seat.setHoldUntil(null);
                    hasChanges = true;
                }
            }
        }

        // Explicitly save changes if any
        if (hasChanges) {
            seatRepository.saveAll(seats);
        }

        return seats.stream()
                .map(this::toSeatViewDTO)
                .toList();
    }

    @Override
    @Transactional
    // Triển khai đặt vé
    public List<String> bookTicket(Long userId, BookingRequestDTO bookingRequestDTO) {

        List<String> ticketCodes = new java.util.ArrayList<>();

        for (Long seatId : bookingRequestDTO.getSeatIds()) {

            Seat seat = seatRepository.findByIdForUpdate(seatId)
                    .orElseThrow(() -> new RuntimeException("Ghế không tồn tại"));

            LocalDateTime now = LocalDateTime.now();

            if (seat.getStatus() == SeatStatus.PENDING
                    && seat.getHoldUntil() != null
                    && seat.getHoldUntil().isBefore(now)) {

                seat.setStatus(SeatStatus.AVAILABLE);
                seat.setHoldUntil(null);
            }

            if (seat.getStatus() != SeatStatus.AVAILABLE) {
                throw new RuntimeException("Ghế này đã được người khác chọn hoặc đặt");
            }

            User user = null;

            if (userId != null) {
                user = userRepository.findById(userId)
                        .orElseThrow(() -> new RuntimeException("Không tìm thấy người dùng"));
            }

            Trip trip = seat.getTrip();

            LocalDateTime expiresAt = now.plusMinutes(30);

            seat.setStatus(SeatStatus.PENDING);
            seat.setHoldUntil(expiresAt);

            Ticket ticket = Ticket.builder()
                    .ticketCode(generateTicketCode())
                    .user(user)
                    .seat(seat)
                    .passengerName(bookingRequestDTO.getPassengerName())
                    .phone(bookingRequestDTO.getPhone())
                    .email(bookingRequestDTO.getEmail())
                    .totalPrice(trip.getPrice())
                    .status(TicketStatus.PENDING)
                    .bookedAt(now)
                    .expiresAt(expiresAt)
                    .build();

            seatRepository.save(seat);
            ticketRepository.save(ticket);


            ticketCodes.add(ticket.getTicketCode());
        }
        return ticketCodes;
    }

    @Override
    @Transactional(readOnly = true)
    // Triển khai lấy vé của user
    public List<TicketDetailDTO> findUserTickets(Long userId) {
        List<Ticket> tickets = ticketRepository.findByUserIdWithDetails(userId);
        return tickets.stream()
                .map(this::toTicketDetailDTO)
                .toList();
    }


    @Override
    @Transactional(readOnly = true)
    // Triển khai tra cứu vé
    public TicketDetailDTO lookupTicket(TicketLookupDTO ticketLookupDTO) {
        Ticket ticket = ticketRepository.findDetailByTicketCodeAndPhone(
                        ticketLookupDTO.getTicketCode(),
                        ticketLookupDTO.getPhone()
                )
                .orElseThrow(() -> new RuntimeException("Không tìm thấy vé"));

        return toTicketDetailDTO(ticket);
    }

    private String generateTicketCode() {
        return "BT" + System.currentTimeMillis();
    }

    private TripResultDTO toTripResultDTO(Trip trip) {
        TripResultDTO dto = new TripResultDTO();

        dto.setId(trip.getId());
        dto.setOriginName(trip.getRoute().getOrigin().getName());
        dto.setDestinationName(trip.getRoute().getDestination().getName());
        dto.setDepartureTime(trip.getDepartureTime());
        dto.setPrice(trip.getPrice());
        dto.setLicensePlate(trip.getBus().getLicensePlate());
        dto.setBusType(trip.getBus().getBusType());
        dto.setCompany(trip.getBus().getCompany());
        dto.setDriverName(trip.getBus().getDriverName());
        dto.setTotalSeats(trip.getBus().getTotalSeats());

        return dto;
    }

    private SeatViewDTO toSeatViewDTO(Seat seat) {
        SeatViewDTO dto = new SeatViewDTO();

        dto.setId(seat.getId());
        dto.setSeatNumber(seat.getSeatNumber());
        dto.setFloor(seat.getFloor());
        dto.setStatus(seat.getStatus());
        dto.setDisabled(seat.getStatus() == SeatStatus.PENDING
                || seat.getStatus() == SeatStatus.BOOKED);

        return dto;
    }

    private TicketDetailDTO toTicketDetailDTO(Ticket ticket) {
        Seat seat = ticket.getSeat();
        Trip trip = seat.getTrip();

        TicketDetailDTO dto = new TicketDetailDTO();

        dto.setTicketCode(ticket.getTicketCode());
        dto.setPassengerName(ticket.getPassengerName());
        dto.setPhone(ticket.getPhone());
        dto.setEmail(ticket.getEmail());
        dto.setTotalPrice(ticket.getTotalPrice());
        dto.setTicketStatus(ticket.getStatus());
        dto.setBookedAt(ticket.getBookedAt());
        dto.setExpiresAt(ticket.getExpiresAt());

        dto.setSeatNumber(seat.getSeatNumber());
        dto.setFloor(seat.getFloor());

        dto.setDepartureTime(trip.getDepartureTime());
        dto.setOriginName(trip.getRoute().getOrigin().getName());
        dto.setDestinationName(trip.getRoute().getDestination().getName());
        dto.setLicensePlate(trip.getBus().getLicensePlate());
        dto.setBusType(trip.getBus().getBusType());
        dto.setCompany(trip.getBus().getCompany());
        dto.setDriverName(trip.getBus().getDriverName());

        return dto;
    }

    @Override
    public long countPendingTickets() {
        return ticketRepository.countByStatus(TicketStatus.PENDING);
    }
}