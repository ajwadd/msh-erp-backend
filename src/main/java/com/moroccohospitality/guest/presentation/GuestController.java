package com.moroccohospitality.guest.presentation;

import com.moroccohospitality.guest.application.GuestService;
import com.moroccohospitality.guest.infrastructure.persistence.GuestEntity;
import com.moroccohospitality.guest.presentation.dto.CreateGuestRequest;
import com.moroccohospitality.guest.presentation.dto.DuplicateCheckResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/guests")
@Tag(name = "Guests (CRM)", description = "Gestion des profils clients, coordonnées, préférences et détection de doublons")
public class GuestController {

    private final GuestService guestService;

    public GuestController(GuestService guestService) {
        this.guestService = guestService;
    }

    @PostMapping
    @Operation(summary = "Enregistrer un nouveau client avec vérification de doublons")
    public ResponseEntity<GuestEntity> createGuest(@Valid @RequestBody CreateGuestRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(guestService.createGuest(request));
    }

    @GetMapping
    @Operation(summary = "Lister les clients ou rechercher par nom, email, téléphone ou CIN")
    public ResponseEntity<List<GuestEntity>> getGuests(@RequestParam(required = false) String search) {
        if (search != null && !search.isBlank()) {
            return ResponseEntity.ok(guestService.searchGuests(search));
        }
        return ResponseEntity.ok(guestService.getGuests());
    }

    @GetMapping("/check-duplicate")
    @Operation(summary = "Vérifier préventivement si un client existe déjà (Email, Téléphone, CIN)")
    public ResponseEntity<DuplicateCheckResponse> checkDuplicate(
            @RequestParam(required = false) String email,
            @RequestParam(required = false) String phone,
            @RequestParam(required = false) String passportOrCin
    ) {
        return ResponseEntity.ok(guestService.checkDuplicate(email, phone, passportOrCin));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Consulter la fiche détaillée d'un client")
    public ResponseEntity<GuestEntity> getGuest(@PathVariable UUID id) {
        return ResponseEntity.ok(guestService.getGuest(id));
    }
}
