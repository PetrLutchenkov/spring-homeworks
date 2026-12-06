package ru.lutchenkov.taskmanager.service;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import ru.lutchenkov.taskmanager.exception.TaskNotFoundException;
import ru.lutchenkov.taskmanager.model.Task;
import ru.lutchenkov.taskmanager.model.TaskStatus;
import ru.lutchenkov.taskmanager.repository.TaskRepository;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class TaskServiceTest {

    @Mock
    private TaskRepository taskRepository;

    @InjectMocks
    private TaskService taskService;

    @Test
    void shouldCreateTaskSuccessfully() {
        Task inputTask = new Task();
        inputTask.setTitle("Новая задача");
        inputTask.setDescription("Описание задачи");

        Task savedTask = new Task();
        savedTask.setId(1L);
        savedTask.setTitle("Новая задача");
        savedTask.setDescription("Описание задачи");
        savedTask.setStatus(TaskStatus.TODO);

        when(taskRepository.save(any(Task.class))).thenReturn(savedTask);

        Task result = taskService.createTask(inputTask);

        assertNotNull(result);
        assertEquals(1L, result.getId());

        ArgumentCaptor<Task> captor = ArgumentCaptor.forClass(Task.class);
        verify(taskRepository).save(captor.capture());

        Task capturedTask = captor.getValue();
        assertEquals(TaskStatus.TODO, capturedTask.getStatus());
        assertNotNull(capturedTask.getCreatedAt());
    }

    @Test
    void shouldReturnTaskWhenIdExists() {
        Task existingTask = new Task();
        existingTask.setId(1L);
        existingTask.setTitle("Уже существующая задача");

        when(taskRepository.findById(1L)).thenReturn(Optional.of(existingTask));

        Task result = taskService.getTaskById(1L);

        assertNotNull(result);
        assertEquals(1L, result.getId());
        assertEquals("Уже существующая задача", result.getTitle());
    }

    @Test
    void shouldThrowExceptionWhenTaskNotFound() {
        when(taskRepository.findById(999L)).thenReturn(Optional.empty());

        assertThrows(TaskNotFoundException.class, () -> taskService.getTaskById(999L));
    }
}