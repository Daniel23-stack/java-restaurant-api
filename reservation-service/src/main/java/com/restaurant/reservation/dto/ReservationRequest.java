package com.restaurant.reservation.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Reservation request")
public class ReservationRequest {
    @NotBlank(message = "Table ID is required")
    @Schema(description = "Table identifier", example = "T001", required = true)
    private String tableId;

    @NotBlank(message = "Customer ID is required")
    @Schema(description = "Customer identifier", example = "C001", required = true)
    private String customerId;

    @NotBlank(message = "Reservation type is required")
    @Schema(description = "Type of reservation action", example = "reserve or cancel", required = true)
    private String reservationType; // reserve or cancel

    @Schema(description = "Customer preferences", example = "[\"window\", \"quiet\"]")
    private List<String> preferences;
}

