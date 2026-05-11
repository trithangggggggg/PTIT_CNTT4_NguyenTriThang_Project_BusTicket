package org.example.busticketpro.config;

import lombok.RequiredArgsConstructor;
import org.example.busticketpro.entity.Location;
import org.example.busticketpro.repository.LocationRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
@RequiredArgsConstructor
public class LocationSeeder implements CommandLineRunner {

    private final LocationRepository locationRepository;

    @Override
    public void run(String... args) {
        seedNorthernLocations();
    }

    private void seedNorthernLocations() {
        List<String> northernLocations = List.of(
                "Hà Nội",
                "Hải Phòng",
                "Quảng Ninh",
                "Bắc Ninh",
                "Hưng Yên",
                "Ninh Bình",
                "Phú Thọ",
                "Thái Nguyên",
                "Tuyên Quang",
                "Lào Cai",
                "Yên Bái",
                "Lạng Sơn",
                "Cao Bằng",
                "Sơn La",
                "Lai Châu",
                "Điện Biên",
                "Hà Giang",
                "Bắc Kạn",
                "Bắc Giang",
                "Hòa Bình",
                "Hà Nam",
                "Nam Định",
                "Thái Bình",
                "Vĩnh Phúc"
        );

        for (String locationName : northernLocations) {
            if (!locationRepository.existsByName(locationName)) {
                Location location = new Location();
                location.setName(locationName);
                location.setIsSystemGenerated(true);
                locationRepository.save(location);
            }
        }
    }
}