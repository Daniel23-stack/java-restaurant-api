package com.restaurant.reservation.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Schema(description = "Reservation response")
public class ReservationResponse {
    @Schema(description = "Reservation identifier", example = "RES001")
    private String reservationId;

    @Schema(description = "Reservation status", example = "CONFIRMED")
    private String status;

    @Schema(description = "Table identifier", example = "T001")
    private String tableId;

    @Schema(description = "Waitlist message if applicable", example = "You are #3 on the waitlist")
    private String waitlistMessage;
}


