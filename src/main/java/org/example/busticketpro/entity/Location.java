package org.example.busticketpro.entity;

import jakarta.persistence.*;
import lombok.*;

// Entity đại diện cho địa điểm (bến xe, điểm đi/đến)
@Entity
@Table(name = "locations")
@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
@Builder
public class Location {

    // Khóa chính
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // Tên địa điểm
    @Column(nullable = false, unique = true, length = 100)
    private String name;

    // Địa điểm được sinh tự động hệ thống
    @Column(name = "is_system_generated", nullable = false)
    private Boolean isSystemGenerated = false;
}