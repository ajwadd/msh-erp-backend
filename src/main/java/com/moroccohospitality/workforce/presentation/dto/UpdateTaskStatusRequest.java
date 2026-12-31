package com.moroccohospitality.workforce.presentation.dto;

import com.moroccohospitality.workforce.domain.TaskStatus;
import jakarta.validation.constraints.NotNull;

public record UpdateTaskStatusRequest(
        @NotNull(message = "Le statut est requis")
        TaskStatus status
) {}
