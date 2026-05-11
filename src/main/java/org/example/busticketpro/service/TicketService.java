package org.example.busticketpro.service;

import org.example.busticketpro.entity.Ticket;

import java.util.List;

// Service quản lý vé
public interface TicketService {
    // Lấy vé chờ xác nhận, gọi ở StaffTicketController
    List<Ticket> findPendingTickets();

    // Xác nhận thanh toán vé
    void confirmPayment(Long ticketId);

    // Hủy vé hết hạn
    void cancelExpiredTickets();

    // Hủy vé bởi hành khách
    void cancelTicketByPassenger(Long ticketId, Long userId);

    // Hủy vé bởi nhân viên
    void cancelTicketByStaff(Long ticketId);

}