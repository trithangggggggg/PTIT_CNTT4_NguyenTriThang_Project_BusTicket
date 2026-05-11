package org.example.busticketpro.service;


import org.example.busticketpro.dto.BusDTO;

import java.util.List;

// Service quản lý xe khách
public interface BusService {

    // Lấy tất cả xe
    List<BusDTO> findAll();

    // Lấy thông tin xe theo id
    BusDTO findById(Long id);

    // Thêm hoặc cập nhật xe
    void save(BusDTO busDTO);

    // Xóa xe theo id
    void deleteById(Long id);
}