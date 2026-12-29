package com.moroccohospitality.property.presentation;

import com.moroccohospitality.property.application.PropertyService;
import com.moroccohospitality.property.infrastructure.persistence.PropertyEntity;
import com.moroccohospitality.property.infrastructure.persistence.RoomEntity;
import com.moroccohospitality.property.infrastructure.persistence.RoomTypeEntity;
import com.moroccohospitality.property.presentation.dto.CreatePropertyRequest;
import com.moroccohospitality.property.presentation.dto.CreateRoomRequest;
import com.moroccohospitality.property.presentation.dto.CreateRoomTypeRequest;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/properties")
@Tag(name = "Properties & PMS", description = "Gestion des établissements (Hôtels, Riads), types de chambres et chambres")
public class PropertyController {

    private final PropertyService propertyService;

    public PropertyController(PropertyService propertyService) {
        this.propertyService = propertyService;
    }

    @PostMapping
    @Operation(summary = "Créer un nouvel établissement (Hôtel / Riad)")
    public ResponseEntity<PropertyEntity> createProperty(@Valid @RequestBody CreatePropertyRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(propertyService.createProperty(request));
    }

    @GetMapping
    @Operation(summary = "Lister les établissements du tenant actif")
    public ResponseEntity<List<PropertyEntity>> getProperties() {
        return ResponseEntity.ok(propertyService.getProperties());
    }

    @GetMapping("/{id}")
    @Operation(summary = "Obtenir les détails d'un établissement")
    public ResponseEntity<PropertyEntity> getProperty(@PathVariable UUID id) {
        return ResponseEntity.ok(propertyService.getProperty(id));
    }

    @PostMapping("/{propertyId}/room-types")
    @Operation(summary = "Créer un type de chambre pour un établissement")
    public ResponseEntity<RoomTypeEntity> createRoomType(
            @PathVariable UUID propertyId,
            @Valid @RequestBody CreateRoomTypeRequest request
    ) {
        return ResponseEntity.status(HttpStatus.CREATED).body(propertyService.createRoomType(propertyId, request));
    }

    @GetMapping("/{propertyId}/room-types")
    @Operation(summary = "Lister les types de chambres d'un établissement")
    public ResponseEntity<List<RoomTypeEntity>> getRoomTypes(@PathVariable UUID propertyId) {
        return ResponseEntity.ok(propertyService.getRoomTypes(propertyId));
    }

    @PostMapping("/{propertyId}/rooms")
    @Operation(summary = "Créer une chambre physique pour un établissement")
    public ResponseEntity<RoomEntity> createRoom(
            @PathVariable UUID propertyId,
            @Valid @RequestBody CreateRoomRequest request
    ) {
        return ResponseEntity.status(HttpStatus.CREATED).body(propertyService.createRoom(propertyId, request));
    }

    @GetMapping("/{propertyId}/rooms")
    @Operation(summary = "Lister les chambres d'un établissement")
    public ResponseEntity<List<RoomEntity>> getRooms(@PathVariable UUID propertyId) {
        return ResponseEntity.ok(propertyService.getRooms(propertyId));
    }

    @GetMapping("/{propertyId}/available-rooms")
    @Operation(summary = "Rechercher les chambres disponibles pour une période [checkIn, checkOut)")
    public ResponseEntity<List<RoomEntity>> getAvailableRooms(
            @PathVariable UUID propertyId,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate checkIn,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate checkOut
    ) {
        return ResponseEntity.ok(propertyService.getAvailableRooms(propertyId, checkIn, checkOut));
    }
}
