package org.example.busticketpro.service.impl;

import lombok.RequiredArgsConstructor;
import org.example.busticketpro.dto.RouteDTO;
import org.example.busticketpro.entity.Location;
import org.example.busticketpro.entity.Route;
import org.example.busticketpro.repository.LocationRepository;
import org.example.busticketpro.repository.RouteRepository;
import org.example.busticketpro.repository.TripRepository;
import org.example.busticketpro.service.RouteService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
// Triển khai RouteService, quản lý tuyến đường
public class RouteServiceImpl implements RouteService {

    private final RouteRepository routeRepository;
    private final LocationRepository locationRepository;
    private final TripRepository tripRepository;

    @Override
    // Triển khai lấy tất cả tuyến
    public List<Route> findAll() {
        return routeRepository.findAll();
    }

    @Override
    // Triển khai lấy tuyến theo id
    public RouteDTO findById(Long id) {
        Route route = routeRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy tuyến đường"));

        return RouteDTO.builder()
                .id(route.getId())
                .originId(route.getOrigin().getId())
                .destinationId(route.getDestination().getId())
                .build();
    }

    @Override
    @Transactional
    // Triển khai lưu tuyến
    public void save(RouteDTO routeDTO) {
        if (routeDTO.getOriginId().equals(routeDTO.getDestinationId())) {
            throw new RuntimeException("Điểm đi và điểm đến không được trùng nhau");
        }

        Location origin = locationRepository.findById(routeDTO.getOriginId())
                .orElseThrow(() -> new RuntimeException("Không tìm thấy điểm đi"));

        Location destination = locationRepository.findById(routeDTO.getDestinationId())
                .orElseThrow(() -> new RuntimeException("Không tìm thấy điểm đến"));

        Route route;

        if (routeDTO.getId() == null) {
            boolean exists = routeRepository.existsByOriginIdAndDestinationId(
                    routeDTO.getOriginId(),
                    routeDTO.getDestinationId()
            );

            if (exists) {
                throw new RuntimeException("Tuyến đường này đã tồn tại");
            }

            route = new Route();
        } else {
            route = routeRepository.findById(routeDTO.getId())
                    .orElseThrow(() -> new RuntimeException("Không tìm thấy tuyến đường"));
        }

        route.setOrigin(origin);
        route.setDestination(destination);

        routeRepository.save(route);
    }

    @Override
    @Transactional
    // Triển khai xóa tuyến
    public void deleteById(Long id) {
        Route route = routeRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy tuyến đường"));

        if (tripRepository.existsByRouteId(id)) {
            throw new RuntimeException("Không thể xóa tuyến đường vì đã có chuyến xe sử dụng tuyến này");
        }

        routeRepository.delete(route);
    }

    @Override
    // Triển khai kiểm tra hệ thống tạo
    public boolean isSystemGenerated(Long id) {
        Route route = routeRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy tuyến đường"));
        return route.getIsSystemGenerated() != null && route.getIsSystemGenerated();
    }
}