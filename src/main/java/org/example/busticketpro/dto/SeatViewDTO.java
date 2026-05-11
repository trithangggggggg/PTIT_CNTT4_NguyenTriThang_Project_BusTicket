package org.example.busticketpro.dto;

import lombok.Getter;
import lombok.Setter;
import org.example.busticketpro.entity.enums.SeatStatus;

import java.util.List;

@Getter
@Setter
public class SeatViewDTO {

    private Long id;

    private String seatNumber;

    private Integer floor;

    private SeatStatus status;

    private boolean disabled;
}