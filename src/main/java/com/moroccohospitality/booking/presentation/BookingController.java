package com.moroccohospitality.booking.presentation;

import com.moroccohospitality.booking.application.BookingService;
import com.moroccohospitality.booking.infrastructure.persistence.ReservationEntity;
import com.moroccohospitality.booking.presentation.dto.CreateReservationRequest;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/reservations")
@Tag(name = "Reservations & Booking", description = "Gestion des réservations, détection de disponibilité et anti-double réservation")
public class BookingController {

    private final BookingService bookingService;

    public BookingController(BookingService bookingService) {
        this.bookingService = bookingService;
    }

    @PostMapping
    @Operation(summary = "Créer une nouvelle réservation avec vérification de disponibilité")
    public ResponseEntity<ReservationEntity> createReservation(@Valid @RequestBody CreateReservationRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(bookingService.createReservation(request));
    }

    @GetMapping
    @Operation(summary = "Lister les réservations d'un établissement")
    public ResponseEntity<List<ReservationEntity>> getReservations(@RequestParam UUID propertyId) {
        return ResponseEntity.ok(bookingService.getReservations(propertyId));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Consulter le détail d'une réservation")
    public ResponseEntity<ReservationEntity> getReservation(@PathVariable UUID id) {
        return ResponseEntity.ok(bookingService.getReservation(id));
    }

    @PostMapping("/{id}/cancel")
    @Operation(summary = "Annuler une réservation")
    public ResponseEntity<ReservationEntity> cancelReservation(@PathVariable UUID id) {
        return ResponseEntity.ok(bookingService.cancelReservation(id));
    }
}
