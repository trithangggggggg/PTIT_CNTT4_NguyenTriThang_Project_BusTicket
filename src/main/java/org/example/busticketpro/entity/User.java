package org.example.busticketpro.entity;

import jakarta.persistence.*;
import lombok.*;
import org.example.busticketpro.entity.enums.Role;

import java.time.LocalDateTime;

// Entity đại diện cho tài khoản người dùng
@Entity
@Table(name = "users")
@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
@Builder
public class User {

    // Khóa chính
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // Tên đăng nhập
    @Column(nullable = false, unique = true, length = 50)
    private String username;

    // Mật khẩu (hash)
    @Column(name = "password_hash", nullable = false)
    private String passwordHash;

    // Vai trò (PASSENGER, STAFF, ADMIN)
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private Role role;

    // Thời gian tạo tài khoản
    @Column(name = "created_at")
    private LocalDateTime createdAt;

    @PrePersist
    public void prePersist() {
        this.createdAt = LocalDateTime.now();
    }
}