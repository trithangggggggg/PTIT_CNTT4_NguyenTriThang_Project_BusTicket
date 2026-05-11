package org.example.busticketpro.dto;

import lombok.Getter;
import lombok.Setter;
import org.example.busticketpro.entity.enums.TicketStatus;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Getter
@Setter
public class TicketDetailDTO {

    private String ticketCode;

    private String passengerName;

    private String phone;

    private String email;

    private BigDecimal totalPrice;

    private TicketStatus ticketStatus;

    private LocalDateTime bookedAt;

    private LocalDateTime expiresAt;

    private String seatNumber;

    private Integer floor;

    private LocalDateTime departureTime;

    private String originName;

    private String destinationName;

    private String licensePlate;

    private String busType;

    private String company;

    private String driverName;
}