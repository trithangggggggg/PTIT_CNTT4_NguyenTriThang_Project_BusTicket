package org.example.busticketpro.service;

import org.example.busticketpro.entity.Trip;

// Service tạo ghế cho chuyến xe
public interface SeatGenerationService {

    // Tạo ghế cho chuyến, gọi khi tạo trip
    void generateSeatsForTrip(Trip trip);
}