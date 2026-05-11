package org.example.busticketpro.config;

import lombok.RequiredArgsConstructor;
import org.example.busticketpro.entity.Bus;
import org.example.busticketpro.entity.Route;
import org.example.busticketpro.entity.Trip;
import org.example.busticketpro.entity.enums.TripStatus;
import org.example.busticketpro.repository.BusRepository;
import org.example.busticketpro.repository.RouteRepository;
import org.example.busticketpro.repository.TripRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Component
@RequiredArgsConstructor
public class TripSeeder implements CommandLineRunner {

    private final TripRepository tripRepository;
    private final RouteRepository routeRepository;
    private final BusRepository busRepository;

    @Override
    public void run(String... args) {
        seedTripsForMayTen();
    }

    private void seedTripsForMayTen() {
        List<Route> routes = routeRepository.findAll();
        List<Bus> buses = busRepository.findAll();

        if (routes.isEmpty() || buses.isEmpty()) {
            System.out.println("Chưa có Route hoặc Bus nên không thể seed Trip.");
            return;
        }

        // Mark all routes as system generated on first run
        for (Route route : routes) {
            if (route.getIsSystemGenerated() == null || !route.getIsSystemGenerated()) {
                route.setIsSystemGenerated(true);
                routeRepository.save(route);
            }
        }

        List<LocalDateTime> departureTimes = List.of(
                LocalDateTime.of(2026, 5, 10, 6, 0),
                LocalDateTime.of(2026, 5, 10, 7, 30),
                LocalDateTime.of(2026, 5, 10, 8, 0),
                LocalDateTime.of(2026, 5, 10, 9, 30),
                LocalDateTime.of(2026, 5, 10, 10, 0),
                LocalDateTime.of(2026, 5, 10, 11, 30),
                LocalDateTime.of(2026, 5, 10, 13, 0),
                LocalDateTime.of(2026, 5, 10, 14, 30),
                LocalDateTime.of(2026, 5, 10, 16, 0),
                LocalDateTime.of(2026, 5, 10, 17, 30),
                LocalDateTime.of(2026, 5, 10, 19, 0),
                LocalDateTime.of(2026, 5, 10, 20, 30),
                LocalDateTime.of(2026, 5, 10, 21, 0),
                LocalDateTime.of(2026, 5, 10, 22, 0),
                LocalDateTime.of(2026, 5, 10, 23, 0)
        );

        List<BigDecimal> prices = List.of(
                new BigDecimal("120000"),
                new BigDecimal("150000"),
                new BigDecimal("180000"),
                new BigDecimal("200000"),
                new BigDecimal("220000"),
                new BigDecimal("250000"),
                new BigDecimal("280000"),
                new BigDecimal("300000"),
                new BigDecimal("320000"),
                new BigDecimal("350000"),
                new BigDecimal("380000"),
                new BigDecimal("400000"),
                new BigDecimal("450000"),
                new BigDecimal("500000"),
                new BigDecimal("550000")
        );

        for (int i = 0; i < departureTimes.size(); i++) {
            Route route = routes.get(i % routes.size());
            Bus bus = buses.get(i % buses.size());
            LocalDateTime departureTime = departureTimes.get(i);
            BigDecimal price = prices.get(i % prices.size());

            boolean exists = tripRepository.existsByRouteIdAndBusIdAndDepartureTime(
                    route.getId(),
                    bus.getId(),
                    departureTime
            );

            if (!exists) {
                Trip trip = Trip.builder()
                        .route(route)
                        .bus(bus)
                        .departureTime(departureTime)
                        .price(price)
                        .status(TripStatus.SCHEDULED)
                        .build();

                tripRepository.save(trip);
            }
        }

        System.out.println("Đã seed các chuyến xe ngày 10/05/2026.");
    }
}