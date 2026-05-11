package org.example.busticketpro.service;

import org.example.busticketpro.dto.ProfileDTO;

// Service quản lý hồ sơ người dùng
public interface ProfileService {

    // Lấy thông tin hồ sơ của user, gọi ở ProfileController
    ProfileDTO getProfile(Long userId);

    // Cập nhật hồ sơ, gọi ở ProfileController
    void updateProfile(Long userId, ProfileDTO profileDTO);
}