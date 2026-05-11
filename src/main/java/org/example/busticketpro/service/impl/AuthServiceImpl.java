package org.example.busticketpro.service.impl;

import lombok.RequiredArgsConstructor;
import org.example.busticketpro.dto.LoginDTO;
import org.example.busticketpro.dto.RegisterDTO;
import org.example.busticketpro.entity.User;
import org.example.busticketpro.entity.UserProfile;
import org.example.busticketpro.entity.enums.Role;
import org.example.busticketpro.repository.UserProfileRepository;
import org.example.busticketpro.repository.UserRepository;
import org.example.busticketpro.service.AuthService;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
// Triển khai AuthService, xử lý đăng ký và đăng nhập
public class AuthServiceImpl implements AuthService {

    private final UserRepository userRepository;
    private final UserProfileRepository userProfileRepository;

    private final BCryptPasswordEncoder passwordEncoder = new BCryptPasswordEncoder();

    @Override
    @Transactional
    // Triển khai đăng ký
    public void register(RegisterDTO registerDTO) {
        if (userRepository.existsByUsername(registerDTO.getUsername())) {
            throw new RuntimeException("Tên đăng nhập đã tồn tại");
        }

        User user = User.builder()
                .username(registerDTO.getUsername())
                .passwordHash(passwordEncoder.encode(registerDTO.getPassword()))
                .role(Role.PASSENGER)
                .build();

        User savedUser = userRepository.save(user);

        UserProfile profile = UserProfile.builder()
                .user(savedUser)
                .fullName(registerDTO.getFullName())
                .phone(registerDTO.getPhone())
                .email(registerDTO.getEmail())
                .address(registerDTO.getAddress())
                .build();

        userProfileRepository.save(profile);
    }

    @Override
    // Triển khai đăng nhập
    public User login(LoginDTO loginDTO) {
        User user = userRepository.findByUsername(loginDTO.getUsername())
                .orElseThrow(() -> new RuntimeException("Sai tài khoản hoặc mật khẩu"));

        boolean matched = passwordEncoder.matches(
                loginDTO.getPassword(),
                user.getPasswordHash()
        );

        if (!matched) {
            throw new RuntimeException("Sai tài khoản hoặc mật khẩu");
        }

        return user;
    }
}