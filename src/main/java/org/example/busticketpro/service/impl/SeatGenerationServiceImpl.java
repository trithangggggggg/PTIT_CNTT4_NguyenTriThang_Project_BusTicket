package org.example.busticketpro.service.impl;

import lombok.RequiredArgsConstructor;
import org.example.busticketpro.entity.Seat;
import org.example.busticketpro.entity.Trip;
import org.example.busticketpro.entity.enums.SeatStatus;
import org.example.busticketpro.repository.SeatRepository;
import org.example.busticketpro.service.SeatGenerationService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
// Triển khai SeatGenerationService, tạo ghế cho chuyến
public class SeatGenerationServiceImpl implements SeatGenerationService {

    private final SeatRepository seatRepository;

    @Override
    @Transactional
    // Triển khai tạo ghế cho chuyến
    public void generateSeatsForTrip(Trip trip) {
        if (trip == null || trip.getId() == null || trip.getBus() == null) {
            throw new RuntimeException("Không đủ dữ liệu để sinh ghế cho chuyến xe");
        }

        if (seatRepository.existsByTripId(trip.getId())) {
            return;
        }

        int totalSeats = trip.getBus().getTotalSeats();

        if (totalSeats <= 0) {
            throw new RuntimeException("Tổng số ghế của xe không hợp lệ");
        }

        if (totalSeats == 40) {
            generateSleeperBusSeats(trip);
            return;
        }

        generateNormalSeats(trip, totalSeats);
    }

    private void generateSleeperBusSeats(Trip trip) {
        for (int i = 1; i <= 20; i++) {
            createSeat(trip, "A" + i, 1);
        }

        for (int i = 1; i <= 20; i++) {
            createSeat(trip, "B" + i, 2);
        }
    }

    private void generateNormalSeats(Trip trip, int totalSeats) {
        for (int i = 1; i <= totalSeats; i++) {
            createSeat(trip, "A" + i, 1);
        }
    }

    private void createSeat(Trip trip, String seatNumber, int floor) {
        Seat seat = new Seat();
        seat.setTrip(trip);
        seat.setSeatNumber(seatNumber);
        seat.setFloor(floor);
        seat.setStatus(SeatStatus.AVAILABLE);
        seat.setHoldUntil(null);

        seatRepository.save(seat);
    }
}