package org.example.busticketpro.dto;

import jakarta.validation.constraints.Future;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;
import lombok.Getter;
import lombok.Setter;
import org.example.busticketpro.entity.enums.TripStatus;
import org.springframework.format.annotation.DateTimeFormat;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Getter
@Setter
public class TripDTO {

    private Long id;

    @NotNull(message = "Tuyến đường không được để trống")
    private Long routeId;

    @NotNull(message = "Xe không được để trống")
    private Long busId;

    @NotNull(message = "Thời gian khởi hành không được để trống")
    @Future(message = "Thời gian khởi hành phải ở tương lai")
    @DateTimeFormat(pattern = "yyyy-MM-dd'T'HH:mm")
    private LocalDateTime departureTime;

    @NotNull(message = "Giá vé không được để trống")
    @PositiveOrZero(message = "Giá vé không được âm")
    private BigDecimal price;

    private TripStatus status;

    // Các field hiển thị, không dùng để lưu trực tiếp
    private String originName;

    private String destinationName;

    private String licensePlate;

    private String busType;

    private String driverName;
}