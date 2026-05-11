package org.example.busticketpro.service;

import org.example.busticketpro.dto.*;

import java.util.List;

// Service xử lý đặt vé, tìm chuyến, tra cứu vé
public interface BookingService {

    // Tìm kiếm chuyến xe theo yêu cầu
    List<TripResultDTO> searchTrips(TripSearchRequestDTO requestDTO);

    // Lấy chi tiết chuyến xe
    TripResultDTO findTripDetail(Long tripId);

    // Lấy danh sách ghế của chuyến
    List<SeatViewDTO> findSeatsByTripId(Long tripId);

    // Đặt vé, trả về danh sách mã vé đã đặt
    List<String> bookTicket(Long userId, BookingRequestDTO bookingRequestDTO);

    // Tra cứu thông tin vé theo mã
    TicketDetailDTO lookupTicket(TicketLookupDTO ticketLookupDTO);

    // Lấy danh sách vé đã đặt của user
    List<TicketDetailDTO> findUserTickets(Long userId);

    long countPendingTickets();
}