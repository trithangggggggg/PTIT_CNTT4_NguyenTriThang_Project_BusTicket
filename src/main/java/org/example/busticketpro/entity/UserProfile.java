package org.example.busticketpro.entity;

import jakarta.persistence.*;
import lombok.*;

// Entity lưu thông tin cá nhân người dùng
@Entity
@Table(name = "user_profiles")
@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
@Builder
public class UserProfile {

    // Khóa chính
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // Liên kết với User
    @OneToOne
    @JoinColumn(name = "user_id", nullable = false, unique = true)
    private User user;

    // Họ tên
    @Column(name = "full_name")
    private String fullName;

    // Số điện thoại
    private String phone;

    // Email
    private String email;

    // Địa chỉ
    private String address;
}