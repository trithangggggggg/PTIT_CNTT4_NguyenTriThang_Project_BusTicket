package org.example.busticketpro.entity;

import jakarta.persistence.*;
import lombok.*;
import org.example.busticketpro.entity.enums.TicketStatus;

import java.math.BigDecimal;
import java.time.LocalDateTime;

// Entity đại diện cho vé xe
@Entity
@Table(name = "tickets")
@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
@Builder
public class Ticket {

    // Khóa chính
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // Mã vé
    @Column(name = "ticket_code", nullable = false, unique = true, length = 20)
    private String ticketCode;

    // Người đặt vé
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id")
    private User user;

    // Ghế đã đặt (lấy trip qua seat)
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "seat_id", nullable = false)
    private Seat seat;

    // Tên hành khách
    @Column(name = "passenger_name", nullable = false, length = 100)
    private String passengerName;

    // Số điện thoại
    @Column(nullable = false, length = 15)
    private String phone;

    // Email
    @Column(length = 100)
    private String email;

    // Tổng tiền
    @Column(name = "total_price", nullable = false, precision = 10, scale = 2)
    private BigDecimal totalPrice;

    // Trạng thái vé (PENDING, PAID, ...)
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private TicketStatus status;

    // Thời gian đặt vé
    @Column(name = "booked_at")
    private LocalDateTime bookedAt;

    // Hạn thanh toán (30 phút sau khi đặt)
    @Column(name = "expires_at")
    private LocalDateTime expiresAt;

    // Thời gian tạo vé (alias bookedAt)
    @Transient
    public LocalDateTime getCreatedAt() {
        return this.bookedAt;
    }

    // Hạn thanh toán (alias expiresAt)
    @Transient
    public LocalDateTime getPaymentDeadline() {
        return this.expiresAt;
    }

    @PrePersist
    public void prePersist() {
        if (this.status == null) {
            this.status = TicketStatus.PENDING;
        }

        if (this.bookedAt == null) {
            this.bookedAt = LocalDateTime.now();
        }

        if (this.expiresAt == null) {
            this.expiresAt = this.bookedAt.plusMinutes(30);
        }
    }
}