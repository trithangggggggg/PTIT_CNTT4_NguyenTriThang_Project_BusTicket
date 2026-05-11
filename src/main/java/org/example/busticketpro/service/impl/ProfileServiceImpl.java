package org.example.busticketpro.service.impl;

import lombok.RequiredArgsConstructor;
import org.example.busticketpro.dto.ProfileDTO;
import org.example.busticketpro.entity.UserProfile;
import org.example.busticketpro.repository.UserProfileRepository;
import org.example.busticketpro.service.ProfileService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
// Triển khai ProfileService, quản lý hồ sơ
public class ProfileServiceImpl implements ProfileService {

    private final UserProfileRepository userProfileRepository;

    @Override
    // Triển khai lấy hồ sơ
    public ProfileDTO getProfile(Long userId) {
        UserProfile profile = userProfileRepository.findByUserId(userId)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy hồ sơ"));

        ProfileDTO dto = new ProfileDTO();
        dto.setFullName(profile.getFullName());
        dto.setPhone(profile.getPhone());
        dto.setEmail(profile.getEmail());
        dto.setAddress(profile.getAddress());

        return dto;
    }

    @Override
    @Transactional
    // Triển khai cập nhật hồ sơ
    public void updateProfile(Long userId, ProfileDTO profileDTO) {
        UserProfile profile = userProfileRepository.findByUserId(userId)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy hồ sơ"));

        profile.setFullName(profileDTO.getFullName());
        profile.setPhone(profileDTO.getPhone());
        profile.setEmail(profileDTO.getEmail());
        profile.setAddress(profileDTO.getAddress());

        userProfileRepository.save(profile);
    }
}