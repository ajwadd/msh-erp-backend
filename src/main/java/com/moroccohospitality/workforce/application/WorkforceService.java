package com.moroccohospitality.workforce.application;

import com.moroccohospitality.shared.error.ResourceNotFoundException;
import com.moroccohospitality.shared.tenant.TenantContext;
import com.moroccohospitality.workforce.domain.TaskStatus;
import com.moroccohospitality.workforce.infrastructure.persistence.TaskEntity;
import com.moroccohospitality.workforce.infrastructure.persistence.TaskRepository;
import com.moroccohospitality.workforce.presentation.dto.CreateTaskRequest;
import com.moroccohospitality.workforce.presentation.dto.UpdateTaskStatusRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.UUID;

@Service
public class WorkforceService {

    private final TaskRepository taskRepository;

    public WorkforceService(TaskRepository taskRepository) {
        this.taskRepository = taskRepository;
    }

    @Transactional
    public TaskEntity createTask(CreateTaskRequest request) {
        UUID tenantId = TenantContext.getRequiredTenantId();
        TaskEntity task = new TaskEntity(
                tenantId,
                request.propertyId(),
                request.assignedTo(),
                request.title(),
                request.description(),
                request.priority(),
                request.roomId(),
                request.dueDate()
        );
        return taskRepository.save(task);
    }

    @Transactional(readOnly = true)
    public List<TaskEntity> getTasks(UUID propertyId, TaskStatus status) {
        UUID tenantId = TenantContext.getRequiredTenantId();
        if (status != null) {
            return taskRepository.findByTenantIdAndPropertyIdAndStatus(tenantId, propertyId, status);
        }
        return taskRepository.findByTenantIdAndPropertyId(tenantId, propertyId);
    }

    @Transactional
    public TaskEntity updateTaskStatus(UUID taskId, UpdateTaskStatusRequest request) {
        UUID tenantId = TenantContext.getRequiredTenantId();
        TaskEntity task = taskRepository.findByIdAndTenantId(taskId, tenantId)
                .orElseThrow(() -> new ResourceNotFoundException("Tâche introuvable: " + taskId));

        task.setStatus(request.status());
        task.setUpdatedAt(OffsetDateTime.now());
        return taskRepository.save(task);
    }
}
