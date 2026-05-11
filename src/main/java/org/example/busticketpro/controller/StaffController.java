package org.example.busticketpro.controller;

import lombok.RequiredArgsConstructor;
import org.example.busticketpro.dto.TicketDetailDTO;
import org.example.busticketpro.dto.TicketLookupDTO;
import org.example.busticketpro.service.BookingService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

@Controller
@RequiredArgsConstructor
@RequestMapping("/staff")
public class StaffController {

    private final BookingService bookingService;

    @GetMapping({"", "/", "/home"})
    public String home(Model model) {

        model.addAttribute(
                "pendingCount",
                bookingService.countPendingTickets()
        );

        return "staff/home";
    }

    @GetMapping("/tickets")
    public String tickets() {
        return "staff/tickets";
    }

    @GetMapping("/tickets/pending")
    public String pendingTickets() {
        return "staff/pending-tickets";
    }

    @GetMapping("/tickets/search")
    public String searchTickets(Model model) {
        // Khởi tạo DTO để binding form
        model.addAttribute("ticketLookupDTO", new org.example.busticketpro.dto.TicketLookupDTO());
        return "staff/search-tickets";
    }

    @PostMapping("/tickets/search")
    public String searchTicketsPost(@ModelAttribute org.example.busticketpro.dto.TicketLookupDTO ticketLookupDTO, Model model) {
        try {
            org.example.busticketpro.dto.TicketDetailDTO ticket = bookingService.lookupTicket(ticketLookupDTO);
            model.addAttribute("ticket", ticket);
            model.addAttribute("success", true);
        } catch (RuntimeException e) {
            model.addAttribute("error", e.getMessage());
            model.addAttribute("success", false);
        }
        // Đảm bảo form vẫn có DTO để hiển thị giá trị nhập
        model.addAttribute("ticketLookupDTO", ticketLookupDTO);
        return "staff/search-tickets";
    }
}