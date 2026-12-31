package com.moroccohospitality.workforce.presentation.dto;

import com.moroccohospitality.workforce.domain.TaskPriority;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.time.OffsetDateTime;
import java.util.UUID;

public record CreateTaskRequest(
        @NotNull(message = "L'établissement est requis")
        UUID propertyId,

        @NotBlank(message = "Le titre de la tâche est requis")
        String title,

        String description,
        TaskPriority priority,
        UUID assignedTo,
        UUID roomId,
        OffsetDateTime dueDate
) {}
