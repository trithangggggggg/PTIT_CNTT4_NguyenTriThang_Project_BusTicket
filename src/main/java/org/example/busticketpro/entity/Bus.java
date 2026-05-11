package org.example.busticketpro.entity;

import jakarta.persistence.*;
import lombok.*;

// Entity đại diện cho xe khách
@Entity
@Table(name = "buses")
@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
@Builder
public class Bus {

    // Khóa chính
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // Biển số xe
    @Column(name = "license_plate", nullable = false, unique = true)
    private String licensePlate;

    // Loại xe (ghế/ngủ...)
    @Column(name = "bus_type")
    private String busType;

    // Tổng số ghế
    @Column(name = "total_seats", nullable = false)
    private Integer totalSeats;

    // Tên nhà xe
    private String company;

    // Tên tài xế
    @Column(name = "driver_name")
    private String driverName;
}