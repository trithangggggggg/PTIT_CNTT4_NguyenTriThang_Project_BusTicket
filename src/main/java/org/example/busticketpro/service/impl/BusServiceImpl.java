package org.example.busticketpro.service.impl;

import lombok.RequiredArgsConstructor;
import org.example.busticketpro.dto.BusDTO;
import org.example.busticketpro.entity.Bus;
import org.example.busticketpro.repository.BusRepository;
import org.example.busticketpro.repository.TripRepository;
import org.example.busticketpro.service.BusService;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
// Triển khai BusService, quản lý xe
public class BusServiceImpl implements BusService {

    private final BusRepository busRepository;
    private final TripRepository tripRepository;

    @Override
    // Triển khai lấy tất cả xe
    public List<BusDTO> findAll() {
        return busRepository.findAll()
                .stream()
                .map(this::toDTO)
                .toList();
    }

    @Override
    // Triển khai lấy xe theo id
    public BusDTO findById(Long id) {
        Bus bus = busRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy xe"));

        return toDTO(bus);
    }

    @Override
    // Triển khai lưu xe
    public void save(BusDTO busDTO) {
        Bus bus;

        if (busDTO.getId() == null) {
            if (busRepository.existsByLicensePlate(busDTO.getLicensePlate())) {
                throw new RuntimeException("Biển số xe đã tồn tại");
            }

            bus = new Bus();
        } else {
            bus = busRepository.findById(busDTO.getId())
                    .orElseThrow(() -> new RuntimeException("Không tìm thấy xe"));
        }

        bus.setLicensePlate(busDTO.getLicensePlate());
        bus.setBusType(busDTO.getBusType());
        bus.setTotalSeats(busDTO.getTotalSeats());
        bus.setCompany(busDTO.getCompany());
        bus.setDriverName(busDTO.getDriverName());

        busRepository.save(bus);
    }

    @Override
    // Triển khai xóa xe
    public void deleteById(Long id) {
        Bus bus = busRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy xe"));

        if (tripRepository.existsByBusId(id)) {
            throw new RuntimeException("Không thể xóa xe này vì đã được gán cho chuyến xe");
        }

        busRepository.delete(bus);
    }

    private BusDTO toDTO(Bus bus) {
        BusDTO dto = new BusDTO();
        dto.setId(bus.getId());
        dto.setLicensePlate(bus.getLicensePlate());
        dto.setBusType(bus.getBusType());
        dto.setTotalSeats(bus.getTotalSeats());
        dto.setCompany(bus.getCompany());
        dto.setDriverName(bus.getDriverName());
        return dto;
    }
}