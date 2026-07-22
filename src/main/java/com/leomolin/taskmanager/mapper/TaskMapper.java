package com.leomolin.taskmanager.mapper;

import com.leomolin.taskmanager.dto.task.TaskResponse;
import com.leomolin.taskmanager.model.Task;
import org.springframework.stereotype.Component;

/**
 * Maps between {@link Task} entities and their DTO representations,
 * ensuring entities are never exposed directly through the API.
 */
@Component
public class TaskMapper {

    public TaskResponse toResponse(Task task) {
        return new TaskResponse(
                task.getId(),
                task.getTitle(),
                task.getDescription(),
                task.getStatus(),
                task.getPriority(),
                task.getDueDate(),
                task.getCreatedAt(),
                task.getUpdatedAt()
        );
    }
}
