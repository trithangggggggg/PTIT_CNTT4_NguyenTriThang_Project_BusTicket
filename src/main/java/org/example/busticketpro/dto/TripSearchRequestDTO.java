package org.example.busticketpro.dto;

import lombok.Getter;
import lombok.Setter;
import org.springframework.format.annotation.DateTimeFormat;

import java.time.LocalDate;

@Getter
@Setter
public class TripSearchRequestDTO {

    private Long originId;

    private Long destinationId;

    @DateTimeFormat(pattern = "yyyy-MM-dd")
    private LocalDate departureDate;
}