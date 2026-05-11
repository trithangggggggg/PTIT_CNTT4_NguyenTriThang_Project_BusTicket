package org.example.busticketpro.service;

import org.example.busticketpro.dto.RouteDTO;
import org.example.busticketpro.entity.Route;

import java.util.List;

// Service quản lý tuyến đường
public interface RouteService {

    // Lấy tất cả tuyến, gọi ở AdminRouteController
    List<Route> findAll();

    // Lấy tuyến theo id
    RouteDTO findById(Long id);

    // Lưu tuyến
    void save(RouteDTO routeDTO);

    // Xóa tuyến
    void deleteById(Long id);

    // Kiểm tra tuyến có phải hệ thống tạo không
    boolean isSystemGenerated(Long id);
}