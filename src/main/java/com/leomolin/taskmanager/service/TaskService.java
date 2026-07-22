package com.leomolin.taskmanager.service;

import com.leomolin.taskmanager.dto.task.TaskRequest;
import com.leomolin.taskmanager.dto.task.TaskResponse;
import com.leomolin.taskmanager.exception.ResourceNotFoundException;
import com.leomolin.taskmanager.mapper.TaskMapper;
import com.leomolin.taskmanager.model.Task;
import com.leomolin.taskmanager.model.User;
import com.leomolin.taskmanager.model.enums.TaskPriority;
import com.leomolin.taskmanager.model.enums.TaskStatus;
import com.leomolin.taskmanager.repository.TaskRepository;
import com.leomolin.taskmanager.repository.UserRepository;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * Business logic for the task CRUD, always scoped to the authenticated owner
 * so a user can only ever see and modify their own tasks.
 */
@Service
public class TaskService {

    private final TaskRepository taskRepository;
    private final UserRepository userRepository;
    private final TaskMapper taskMapper;

    public TaskService(TaskRepository taskRepository,
                       UserRepository userRepository,
                       TaskMapper taskMapper) {
        this.taskRepository = taskRepository;
        this.userRepository = userRepository;
        this.taskMapper = taskMapper;
    }

    @Transactional
    public TaskResponse create(String ownerEmail, TaskRequest request) {
        User owner = requireUser(ownerEmail);

        Task task = new Task();
        task.setOwner(owner);
        applyRequest(task, request);
        // Sensible defaults when the client omits status/priority on creation.
        if (task.getStatus() == null) {
            task.setStatus(TaskStatus.PENDING);
        }
        if (task.getPriority() == null) {
            task.setPriority(TaskPriority.MEDIUM);
        }

        return taskMapper.toResponse(taskRepository.save(task));
    }

    @Transactional(readOnly = true)
    public List<TaskResponse> findAll(String ownerEmail) {
        User owner = requireUser(ownerEmail);
        return taskRepository.findByOwnerIdOrderByCreatedAtDesc(owner.getId())
                .stream()
                .map(taskMapper::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public TaskResponse findById(String ownerEmail, Long id) {
        return taskMapper.toResponse(requireOwnedTask(ownerEmail, id));
    }

    @Transactional
    public TaskResponse update(String ownerEmail, Long id, TaskRequest request) {
        Task task = requireOwnedTask(ownerEmail, id);
        applyRequest(task, request);
        return taskMapper.toResponse(taskRepository.save(task));
    }

    @Transactional
    public void delete(String ownerEmail, Long id) {
        Task task = requireOwnedTask(ownerEmail, id);
        taskRepository.delete(task);
    }

    private void applyRequest(Task task, TaskRequest request) {
        task.setTitle(request.title());
        task.setDescription(request.description());
        task.setDueDate(request.dueDate());
        if (request.status() != null) {
            task.setStatus(request.status());
        }
        if (request.priority() != null) {
            task.setPriority(request.priority());
        }
    }

    private Task requireOwnedTask(String ownerEmail, Long id) {
        User owner = requireUser(ownerEmail);
        return taskRepository.findByIdAndOwnerId(id, owner.getId())
                .orElseThrow(() -> ResourceNotFoundException.task(id));
    }

    private User requireUser(String email) {
        return userRepository.findByEmail(email)
                .orElseThrow(() -> new UsernameNotFoundException("User not found: " + email));
    }
}
