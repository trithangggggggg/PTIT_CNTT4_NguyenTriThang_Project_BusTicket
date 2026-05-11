package org.example.busticketpro.entity;

import jakarta.persistence.*;
import lombok.*;

// Entity đại diện cho tuyến đường (kết nối điểm đi và điểm đến)
@Entity
@Table(name = "routes")
@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
@Builder
public class Route {

    // Khóa chính
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // Điểm đi (Location)
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "origin_id", nullable = false)
    private Location origin;

    // Điểm đến (Location)
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "destination_id", nullable = false)
    private Location destination;

    // Tuyến được sinh tự động hệ thống
    @Column(name = "is_system_generated", nullable = false)
    private Boolean isSystemGenerated = false;
}