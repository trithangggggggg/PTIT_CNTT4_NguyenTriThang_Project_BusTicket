package org.example.busticketpro.controller;

import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.example.busticketpro.dto.*;
import org.example.busticketpro.repository.LocationRepository;
import org.example.busticketpro.service.BookingService;
import org.example.busticketpro.service.TicketService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;

@Controller
@RequiredArgsConstructor
@RequestMapping("/booking")
public class BookingController {

    private final BookingService bookingService;
    private final TicketService ticketService;
    private final LocationRepository locationRepository;

    @GetMapping({"", "/", "/home"})
    public String home() {
        return "booking/home";
    }

    @GetMapping("/search")
    public String showSearchForm(Model model) {
        model.addAttribute("searchDTO", new TripSearchRequestDTO());
        model.addAttribute("locations", locationRepository.findAll());
        return "booking/search";
    }

    @GetMapping("/trips")
    public String searchTrips(
            @ModelAttribute("searchDTO") TripSearchRequestDTO searchDTO,
            Model model
    ) {
        model.addAttribute("locations", locationRepository.findAll());
        model.addAttribute("trips", bookingService.searchTrips(searchDTO));
        return "booking/search";
    }

    @GetMapping("/trips/{tripId}/seats")
    public String showSeats(@PathVariable Long tripId, Model model) {
        BookingRequestDTO bookingRequestDTO = new BookingRequestDTO();
        bookingRequestDTO.setTripId(tripId);

        model.addAttribute("trip", bookingService.findTripDetail(tripId));
        model.addAttribute("seats", bookingService.findSeatsByTripId(tripId));
        model.addAttribute("bookingDTO", bookingRequestDTO);

        return "booking/seats";
    }

    @PostMapping("/tickets")
    public String bookTicket(
            @Valid @ModelAttribute("bookingDTO") BookingRequestDTO bookingDTO,
            BindingResult bindingResult,
            HttpSession session,
            Model model,
            RedirectAttributes redirectAttributes
    ) {
        Long userId = (Long) session.getAttribute("currentUserId");

        if (bindingResult.hasErrors()) {
            model.addAttribute("trip", bookingService.findTripDetail(bookingDTO.getTripId()));
            model.addAttribute("seats", bookingService.findSeatsByTripId(bookingDTO.getTripId()));
            return "booking/seats";
        }

        try {
            List<String> ticketCodes = bookingService.bookTicket(userId, bookingDTO);
            String message = "Đặt vé thành công! " + ticketCodes.size() + " vé. " +
                    "Mã vé: " + String.join(", ", ticketCodes);
            redirectAttributes.addFlashAttribute("success", message);
            redirectAttributes.addFlashAttribute("ticketCodes", ticketCodes);
            return "redirect:/booking/my-tickets";
        } catch (RuntimeException e) {
            model.addAttribute("error", e.getMessage());
            model.addAttribute("trip", bookingService.findTripDetail(bookingDTO.getTripId()));
            model.addAttribute("seats", bookingService.findSeatsByTripId(bookingDTO.getTripId()));
            return "booking/seats";
        }
    }

    @GetMapping("/my-tickets")
    public String showMyTickets(HttpSession session, Model model) {
        Long userId = (Long) session.getAttribute("currentUserId");

        if (userId == null) {
            return "redirect:/auth/login";
        }

        List<TicketDetailDTO> tickets = bookingService.findUserTickets(userId);
        model.addAttribute("tickets", tickets);

        return "booking/my-tickets";
    }

    @GetMapping("/tickets")
    public String showTicketLookup(Model model) {
        model.addAttribute("lookupDTO", new TicketLookupDTO());
        return "booking/tickets";
    }

    @PostMapping("/tickets/lookup")
    public String lookupTicket(
            @Valid @ModelAttribute("lookupDTO") TicketLookupDTO lookupDTO,
            BindingResult bindingResult,
            Model model
    ) {
        if (bindingResult.hasErrors()) {
            return "booking/tickets";
        }

        try {
            TicketDetailDTO ticketDetail = bookingService.lookupTicket(lookupDTO);
            model.addAttribute("ticketDetail", ticketDetail);
        } catch (RuntimeException e) {
            model.addAttribute("error", e.getMessage());
        }

        return "booking/tickets";
    }

    @PostMapping("/passenger/tickets/cancel/{id}")
    public String cancelTicket(
            @PathVariable Long id,
            HttpSession session,
            RedirectAttributes redirectAttributes
    ) {
        Long currentUserId = (Long) session.getAttribute("currentUserId");
        if (currentUserId == null) {
            redirectAttributes.addFlashAttribute(
                    "error",
                    "Bạn cần đăng nhập"
            );
            return "redirect:/auth/login";
        }
        try {
            ticketService.cancelTicketByPassenger(
                    id,
                    currentUserId
            );
            redirectAttributes.addFlashAttribute(
                    "success",
                    "Hủy vé thành công!"
            );
        } catch (RuntimeException e) {
            redirectAttributes.addFlashAttribute(
                    "error",
                    e.getMessage()
            );
        }
        return "redirect:/booking/my-tickets";
    }

}