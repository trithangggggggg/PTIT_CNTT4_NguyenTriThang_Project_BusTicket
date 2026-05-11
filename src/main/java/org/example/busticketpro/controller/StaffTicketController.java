package org.example.busticketpro.controller;

import lombok.RequiredArgsConstructor;
import org.example.busticketpro.service.TicketService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequiredArgsConstructor
@RequestMapping("/staff/tickets")
public class StaffTicketController {

    private final TicketService ticketService;

    @GetMapping("/pending-list")
    public String pendingTickets(Model model) {
        model.addAttribute(
                "tickets",
                ticketService.findPendingTickets()
        );
        return "staff/pending-tickets";
    }

    @GetMapping("/confirm-payment/{id}")
    public String confirmPayment(
            @PathVariable Long id,
            RedirectAttributes redirectAttributes
    ) {
        try {
            ticketService.confirmPayment(id);
            redirectAttributes.addFlashAttribute(
                    "success",
                    "Xác nhận thanh toán thành công"
            );

        } catch (RuntimeException e) {
            redirectAttributes.addFlashAttribute(
                    "error",
                    e.getMessage()
            );
        }
        return "redirect:/staff/tickets/pending-list";
    }

    @GetMapping("/cancel-expired")
    public String cancelExpiredTickets(
            RedirectAttributes redirectAttributes
    ) {
        ticketService.cancelExpiredTickets();
        redirectAttributes.addFlashAttribute(
                "success",
                "Đã xử lý vé quá hạn"
        );
        return "redirect:/staff/tickets/pending-list";
    }


    @PostMapping("/cancel/{id}")
    public String cancelTicket(
            @PathVariable Long id,
            RedirectAttributes redirectAttributes
    ) {
        try {
            ticketService.cancelTicketByStaff(id);

            redirectAttributes.addFlashAttribute(
                    "success",
                    "Hủy vé thành công"
            );

        } catch (RuntimeException e) {

            redirectAttributes.addFlashAttribute(
                    "error",
                    e.getMessage()
            );
        }

        return "redirect:/staff/tickets/pending-list";
    }

}