package com.restaurant.reservation.controller;

import com.restaurant.reservation.dto.ReservationRequest;
import com.restaurant.reservation.dto.ReservationResponse;
import com.restaurant.reservation.service.ReservationService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/reservations")
@RequiredArgsConstructor
@Tag(name = "Reservation Management", description = "API for managing customer reservations and waitlist")
public class ReservationController {
    private final ReservationService reservationService;

    @PostMapping
    @Operation(summary = "Process reservation request", 
               description = "Processes a reservation request or cancellation. Updates table availability and manages waitlist.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Reservation processed successfully"),
            @ApiResponse(responseCode = "400", description = "Invalid request"),
            @ApiResponse(responseCode = "503", description = "Table service unavailable")
    })
    public ResponseEntity<ReservationResponse> processReservation(
            @Valid @RequestBody ReservationRequest request) {
        ReservationResponse response = reservationService.processReservation(request);
        return ResponseEntity.status(HttpStatus.OK).body(response);
    }
}


