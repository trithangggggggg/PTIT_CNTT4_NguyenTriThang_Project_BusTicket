package org.example.busticketpro.service;

import org.example.busticketpro.dto.LoginDTO;
import org.example.busticketpro.dto.RegisterDTO;
import org.example.busticketpro.entity.User;

// Service xử lý đăng ký, đăng nhập
public interface AuthService {

    // Đăng ký tài khoản mới
    void register(RegisterDTO registerDTO);

    // Đăng nhập, trả về User nếu thành công
    User login(LoginDTO loginDTO);
}