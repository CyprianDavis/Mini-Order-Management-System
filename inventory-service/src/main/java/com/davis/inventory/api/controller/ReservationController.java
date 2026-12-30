package com.davis.inventory.api.controller;

import com.davis.inventory.api.dto.request.CreateReservationRequest;
import com.davis.inventory.api.dto.response.ReservationResponse;
import com.davis.inventory.application.ReservationService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/api/v1/reservations")
@RequiredArgsConstructor
@Tag(name = "Reservations", description = "Inventory reservation management APIs")
public class ReservationController {

    private final ReservationService reservationService;

    @PostMapping
    @Operation(
            summary = "Create a reservation",
            description = "Reserves available stock for an order."
    )
    public ResponseEntity<ReservationResponse> createReservation(
            @Valid @RequestBody CreateReservationRequest request
    ) {
        ReservationResponse response =
                reservationService.createReservation(request);

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(response);
    }

    @PostMapping("/{reservationId}/release")
    @Operation(
            summary = "Release a reservation",
            description = "Releases reserved stock and makes it available again."
    )
    public ResponseEntity<ReservationResponse> releaseReservation(
            @PathVariable UUID reservationId
    ) {
        ReservationResponse response =
                reservationService.releaseReservation(reservationId);

        return ResponseEntity.ok(response);
    }

    @PostMapping("/{reservationId}/commit")
    @Operation(
            summary = "Commit a reservation",
            description = "Confirms the reservation and deducts the reserved stock from on-hand inventory."
    )
    public ResponseEntity<ReservationResponse> commitReservation(
            @PathVariable UUID reservationId
    ) {
        ReservationResponse response =
                reservationService.commitReservation(reservationId);

        return ResponseEntity.ok(response);
    }
}

