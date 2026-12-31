package com.moroccohospitality.workforce.presentation;

import com.moroccohospitality.workforce.application.WorkforceService;
import com.moroccohospitality.workforce.domain.TaskStatus;
import com.moroccohospitality.workforce.infrastructure.persistence.TaskEntity;
import com.moroccohospitality.workforce.presentation.dto.CreateTaskRequest;
import com.moroccohospitality.workforce.presentation.dto.UpdateTaskStatusRequest;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/tasks")
@Tag(name = "Workforce & Operations", description = "Gestion des tâches, suivi du nettoyage des chambres et incidents")
public class WorkforceController {

    private final WorkforceService workforceService;

    public WorkforceController(WorkforceService workforceService) {
        this.workforceService = workforceService;
    }

    @PostMapping
    @Operation(summary = "Créer et assigner une tâche opérationnelle")
    public ResponseEntity<TaskEntity> createTask(@Valid @RequestBody CreateTaskRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(workforceService.createTask(request));
    }

    @GetMapping
    @Operation(summary = "Lister les tâches d'un établissement avec filtre de statut optionnel")
    public ResponseEntity<List<TaskEntity>> getTasks(
            @RequestParam UUID propertyId,
            @RequestParam(required = false) TaskStatus status
    ) {
        return ResponseEntity.ok(workforceService.getTasks(propertyId, status));
    }

    @PatchMapping("/{id}/status")
    @Operation(summary = "Mettre à jour l'état d'avancement d'une tâche (PENDING, IN_PROGRESS, COMPLETED)")
    public ResponseEntity<TaskEntity> updateTaskStatus(
            @PathVariable UUID id,
            @Valid @RequestBody UpdateTaskStatusRequest request
    ) {
        return ResponseEntity.ok(workforceService.updateTaskStatus(id, request));
    }
}
