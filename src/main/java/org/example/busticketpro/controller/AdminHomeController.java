package org.example.busticketpro.controller;

import lombok.RequiredArgsConstructor;
import org.example.busticketpro.repository.BusRepository;
import org.example.busticketpro.repository.LocationRepository;
import org.example.busticketpro.repository.RouteRepository;
import org.example.busticketpro.repository.TicketRepository;
import org.example.busticketpro.repository.TripRepository;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

@Controller
@RequiredArgsConstructor
@RequestMapping("/admin")
public class AdminHomeController {

    private final BusRepository busRepository;
    private final RouteRepository routeRepository;
    private final TripRepository tripRepository;
    private final TicketRepository ticketRepository;
    private final LocationRepository locationRepository;

    @GetMapping({"", "/", "/home"})
    public String home(Model model) {
        // Dashboard statistics
        long totalBuses = busRepository.count();
        long totalRoutes = routeRepository.count();
        long totalTrips = tripRepository.count();
        long totalTickets = ticketRepository.count();
        long totalLocations = locationRepository.count();

        model.addAttribute("totalBuses", totalBuses);
        model.addAttribute("totalRoutes", totalRoutes);
        model.addAttribute("totalTrips", totalTrips);
        model.addAttribute("totalTickets", totalTickets);
        model.addAttribute("totalLocations", totalLocations);

        return "admin/home";
    }
}