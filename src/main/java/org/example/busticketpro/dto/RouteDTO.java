package org.example.busticketpro.dto;

import jakarta.validation.constraints.NotNull;
import lombok.*;

@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
@Builder
public class RouteDTO {

    private Long id;

    @NotNull(message = "Vui lòng chọn điểm đi")
    private Long originId;

    @NotNull(message = "Vui lòng chọn điểm đến")
    private Long destinationId;
}