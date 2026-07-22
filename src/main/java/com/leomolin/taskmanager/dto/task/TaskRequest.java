package com.leomolin.taskmanager.dto.task;

import com.leomolin.taskmanager.model.enums.TaskPriority;
import com.leomolin.taskmanager.model.enums.TaskStatus;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;

/**
 * Payload for creating or updating a task.
 * Status and priority are optional on creation (defaulting to PENDING / MEDIUM).
 */
public record TaskRequest(

        @Schema(example = "Write project documentation")
        @NotBlank(message = "Title is required")
        @Size(max = 150, message = "Title must not exceed 150 characters")
        String title,

        @Schema(example = "Draft the README and API reference for the task manager")
        @Size(max = 1000, message = "Description must not exceed 1000 characters")
        String description,

        @Schema(example = "IN_PROGRESS")
        TaskStatus status,

        @Schema(example = "HIGH")
        TaskPriority priority,

        @Schema(example = "2026-12-31")
        LocalDate dueDate
) {
}
