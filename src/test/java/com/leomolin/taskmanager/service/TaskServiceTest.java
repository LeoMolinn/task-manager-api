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
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class TaskServiceTest {

    private static final String OWNER_EMAIL = "leo@example.com";

    @Mock
    private TaskRepository taskRepository;
    @Mock
    private UserRepository userRepository;

    private TaskService taskService;
    private User owner;

    @BeforeEach
    void setUp() {
        // Use the real mapper so we also validate entity -> DTO conversion.
        taskService = new TaskService(taskRepository, userRepository, new TaskMapper());
        owner = new User("Leonardo", OWNER_EMAIL, "hashed");
        owner.setId(1L);
    }

    @Test
    void create_appliesDefaults_andReturnsResponse() {
        TaskRequest request = new TaskRequest("Study", "Study Spring", null, null,
                LocalDate.of(2026, 12, 31));
        when(userRepository.findByEmail(OWNER_EMAIL)).thenReturn(Optional.of(owner));
        when(taskRepository.save(any(Task.class))).thenAnswer(invocation -> {
            Task t = invocation.getArgument(0);
            t.setId(10L);
            return t;
        });

        TaskResponse response = taskService.create(OWNER_EMAIL, request);

        assertThat(response.id()).isEqualTo(10L);
        assertThat(response.title()).isEqualTo("Study");
        assertThat(response.status()).isEqualTo(TaskStatus.PENDING);
        assertThat(response.priority()).isEqualTo(TaskPriority.MEDIUM);

        ArgumentCaptor<Task> captor = ArgumentCaptor.forClass(Task.class);
        verify(taskRepository).save(captor.capture());
        assertThat(captor.getValue().getOwner()).isEqualTo(owner);
    }

    @Test
    void create_respectsProvidedStatusAndPriority() {
        TaskRequest request = new TaskRequest("Deploy", "Ship it", TaskStatus.IN_PROGRESS,
                TaskPriority.URGENT, null);
        when(userRepository.findByEmail(OWNER_EMAIL)).thenReturn(Optional.of(owner));
        when(taskRepository.save(any(Task.class))).thenAnswer(invocation -> invocation.getArgument(0));

        TaskResponse response = taskService.create(OWNER_EMAIL, request);

        assertThat(response.status()).isEqualTo(TaskStatus.IN_PROGRESS);
        assertThat(response.priority()).isEqualTo(TaskPriority.URGENT);
    }

    @Test
    void findAll_returnsOnlyOwnerTasks() {
        Task task = buildTask(5L, "Task A");
        when(userRepository.findByEmail(OWNER_EMAIL)).thenReturn(Optional.of(owner));
        when(taskRepository.findByOwnerIdOrderByCreatedAtDesc(1L)).thenReturn(List.of(task));

        List<TaskResponse> result = taskService.findAll(OWNER_EMAIL);

        assertThat(result).hasSize(1);
        assertThat(result.get(0).title()).isEqualTo("Task A");
    }

    @Test
    void findById_whenMissing_throwsNotFound() {
        when(userRepository.findByEmail(OWNER_EMAIL)).thenReturn(Optional.of(owner));
        when(taskRepository.findByIdAndOwnerId(99L, 1L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> taskService.findById(OWNER_EMAIL, 99L))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining("99");
    }

    @Test
    void update_modifiesExistingTask() {
        Task existing = buildTask(7L, "Old title");
        when(userRepository.findByEmail(OWNER_EMAIL)).thenReturn(Optional.of(owner));
        when(taskRepository.findByIdAndOwnerId(7L, 1L)).thenReturn(Optional.of(existing));
        when(taskRepository.save(any(Task.class))).thenAnswer(invocation -> invocation.getArgument(0));

        TaskRequest request = new TaskRequest("New title", "Updated", TaskStatus.DONE,
                TaskPriority.LOW, null);
        TaskResponse response = taskService.update(OWNER_EMAIL, 7L, request);

        assertThat(response.title()).isEqualTo("New title");
        assertThat(response.status()).isEqualTo(TaskStatus.DONE);
    }

    @Test
    void delete_whenMissing_throwsNotFound() {
        when(userRepository.findByEmail(OWNER_EMAIL)).thenReturn(Optional.of(owner));
        when(taskRepository.findByIdAndOwnerId(42L, 1L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> taskService.delete(OWNER_EMAIL, 42L))
                .isInstanceOf(ResourceNotFoundException.class);

        verify(taskRepository, never()).delete(any());
    }

    private Task buildTask(Long id, String title) {
        Task task = new Task();
        task.setId(id);
        task.setTitle(title);
        task.setDescription("desc");
        task.setStatus(TaskStatus.PENDING);
        task.setPriority(TaskPriority.MEDIUM);
        task.setOwner(owner);
        return task;
    }
}
