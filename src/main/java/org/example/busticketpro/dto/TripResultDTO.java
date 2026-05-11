package org.example.busticketpro.dto;

import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Getter
@Setter
public class TripResultDTO {

    private Long id;

    private String originName;

    private String destinationName;

    private LocalDateTime departureTime;

    private BigDecimal price;

    private String licensePlate;

    private String busType;

    private String company;

    private String driverName;

    private Integer totalSeats;
}