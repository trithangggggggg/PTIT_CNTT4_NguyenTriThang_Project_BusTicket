package org.example.busticketpro.entity;

import jakarta.persistence.*;
import lombok.*;
import org.example.busticketpro.entity.enums.TripStatus;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

// Entity đại diện cho chuyến xe cụ thể (gắn với tuyến, xe, thời gian)
@Entity
@Table(name = "trips")
@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
@Builder
public class Trip {

    // Khóa chính
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // Tuyến đường của chuyến
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "route_id", nullable = false)
    private Route route;

    // Xe chạy chuyến này
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "bus_id", nullable = false)
    private Bus bus;

    // Thời gian xuất phát
    @Column(name = "departure_time", nullable = false)
    private LocalDateTime departureTime;

    // Giá vé
    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal price;

    // Trạng thái chuyến (SCHEDULED, DEPARTED, ...)
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private TripStatus status;

    // Danh sách ghế của chuyến
    @OneToMany(mappedBy = "trip")
    private List<Seat> seats;

    @PrePersist
    public void prePersist() {
        if (this.status == null) {
            this.status = TripStatus.SCHEDULED;
        }
    }
}