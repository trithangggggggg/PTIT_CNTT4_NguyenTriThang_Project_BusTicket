package org.example.busticketpro.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import lombok.Getter;
import lombok.Setter;

import java.util.List;

@Getter
@Setter
public class BookingRequestDTO {

    private Long tripId;

    @NotNull(message = "Vui lòng chọn ghế")
    private List<Long> seatIds;

    @NotBlank(message = "Tên hành khách không được để trống")
    private String passengerName;

    @NotBlank(message = "Số điện thoại không được để trống")
    @Pattern(
            regexp = "^(0[0-9]{9})$",
            message = "Số điện thoại phải gồm 10 chữ số và bắt đầu bằng 0"
    )
    private String phone;

    @Email(message = "Email không đúng định dạng")
    private String email;
}