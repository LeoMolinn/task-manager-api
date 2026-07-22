package com.leomolin.taskmanager.dto.task;

import com.leomolin.taskmanager.model.enums.TaskPriority;
import com.leomolin.taskmanager.model.enums.TaskStatus;

import java.time.Instant;
import java.time.LocalDate;

/**
 * Representation of a task returned by the API. Never exposes the owning entity.
 */
public record TaskResponse(
        Long id,
        String title,
        String description,
        TaskStatus status,
        TaskPriority priority,
        LocalDate dueDate,
        Instant createdAt,
        Instant updatedAt
) {
}
