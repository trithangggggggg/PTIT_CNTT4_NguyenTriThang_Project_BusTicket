package org.example.busticketpro.service.impl;

import lombok.RequiredArgsConstructor;
import org.example.busticketpro.dto.TripDTO;
import org.example.busticketpro.entity.Bus;
import org.example.busticketpro.entity.Route;
import org.example.busticketpro.entity.Trip;
import org.example.busticketpro.entity.enums.TripStatus;
import org.example.busticketpro.repository.BusRepository;
import org.example.busticketpro.repository.RouteRepository;
import org.example.busticketpro.repository.TripRepository;
import org.example.busticketpro.service.SeatGenerationService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
// Service tạo chuyến xe (không có interface)
public class TripServiceImpl {

    private final TripRepository tripRepository;
    private final BusRepository busRepository;
    private final RouteRepository routeRepository;
    private final SeatGenerationService seatGenerationService;

    @Transactional
    // Tạo chuyến xe mới, gọi ở AdminRouteController hoặc tương tự
    public void createTrip(TripDTO tripDTO) {
        Route route = routeRepository.findById(tripDTO.getRouteId())
                .orElseThrow(() -> new RuntimeException("Không tìm thấy tuyến đường"));

        Bus bus = busRepository.findById(tripDTO.getBusId())
                .orElseThrow(() -> new RuntimeException("Không tìm thấy xe"));

        Trip trip = new Trip();
        trip.setRoute(route);
        trip.setBus(bus);
        trip.setDepartureTime(tripDTO.getDepartureTime());
        trip.setPrice(tripDTO.getPrice());

        if (tripDTO.getStatus() == null) {
            trip.setStatus(TripStatus.SCHEDULED);
        } else {
            trip.setStatus(tripDTO.getStatus());
        }

        Trip savedTrip = tripRepository.save(trip);

        seatGenerationService.generateSeatsForTrip(savedTrip);
    }
}