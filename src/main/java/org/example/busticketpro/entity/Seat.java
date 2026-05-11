package org.example.busticketpro.entity;

import jakarta.persistence.*;
import lombok.*;
import org.example.busticketpro.entity.enums.SeatStatus;

import java.time.LocalDateTime;

// Entity đại diện cho ghế trên xe thuộc một chuyến cụ thể
@Entity
@Table(
        name = "seats",
        uniqueConstraints = {
                @UniqueConstraint(columnNames = {"trip_id", "seat_number"})
        }
)
@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
@Builder
public class Seat {

    // Khóa chính
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // Ghế thuộc chuyến xe nào
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "trip_id", nullable = false)
    private Trip trip;

    // Số ghế
    @Column(name = "seat_number", nullable = false, length = 10)
    private String seatNumber;

    // Tầng (nếu xe nhiều tầng)
    @Column(name = "floor")
    private Integer floor;

    // Trạng thái ghế (AVAILABLE, PENDING, BOOKED)
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private SeatStatus status;

    // Thời gian giữ ghế tạm thời
    @Column(name = "hold_until")
    private LocalDateTime holdUntil;

    @PrePersist
    public void prePersist() {
        if (this.floor == null) {
            this.floor = 1;
        }

        if (this.status == null) {
            this.status = SeatStatus.AVAILABLE;
        }
    }
}