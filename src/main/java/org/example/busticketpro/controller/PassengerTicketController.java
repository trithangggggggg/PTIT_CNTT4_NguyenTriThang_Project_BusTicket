package org.example.busticketpro.controller;

import jakarta.servlet.http.HttpSession;
import lombok.RequiredArgsConstructor;
import org.example.busticketpro.service.TicketService;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequiredArgsConstructor
@RequestMapping("/passenger/tickets")
public class PassengerTicketController {

    private final TicketService ticketService;

    @GetMapping("/cancel/{id}")
    public String cancelTicket(
            @PathVariable Long id,
            HttpSession session,
            RedirectAttributes redirectAttributes
    ) {

        try {
            Long currentUserId = (Long) session.getAttribute("currentUserId");
            if (currentUserId == null) {
                redirectAttributes.addFlashAttribute("error", "Bạn cần đăng nhập");
                return "redirect:/auth/login";
            }

            ticketService.cancelTicketByPassenger(id, currentUserId);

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

        return "redirect:/passenger/tickets";
    }
}