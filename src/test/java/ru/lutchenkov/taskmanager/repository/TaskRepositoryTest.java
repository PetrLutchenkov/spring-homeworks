package ru.lutchenkov.taskmanager.repository;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.jdbc.test.autoconfigure.AutoConfigureTestDatabase;
import org.springframework.boot.jpa.test.autoconfigure.TestEntityManager;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.postgresql.PostgreSQLContainer;
import ru.lutchenkov.taskmanager.model.Task;
import ru.lutchenkov.taskmanager.model.TaskStatus;

import java.time.LocalDateTime;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;

@DataJpaTest
@Testcontainers
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
class TaskRepositoryTest {

    @Container
    @ServiceConnection
    static PostgreSQLContainer postgres = new PostgreSQLContainer("postgres:15-alpine");

    @Autowired
    private TaskRepository taskRepository;

    @Autowired
    private TestEntityManager entityManager;

    @Test
    void shouldSaveAndFindTaskById() {
        LocalDateTime createdAt = LocalDateTime.of(2026, 11, 20, 15, 30, 45);
        Task task = new Task();
        task.setTitle("Проверить Testcontainers");
        task.setDescription("Убедиться, что Hibernate мапит сущность в реальный PostgreSQL");
        task.setStatus(TaskStatus.TODO);
        task.setCreatedAt(createdAt);

        Task saved = taskRepository.save(task);
        entityManager.flush();
        entityManager.clear();

        Optional<Task> found = taskRepository.findById(saved.getId());

        assertThat(found).isPresent();
        assertThat(found.get().getId()).isEqualTo(saved.getId());
        assertThat(found.get().getTitle()).isEqualTo("Проверить Testcontainers");
        assertThat(found.get().getDescription()).isEqualTo("Убедиться, что Hibernate мапит сущность в реальный PostgreSQL");
        assertThat(found.get().getStatus()).isEqualTo(TaskStatus.TODO);
        assertThat(found.get().getCreatedAt()).isEqualTo(createdAt);
    }

    @Test
    void shouldDeleteOnlyOldDoneTasks() {
        LocalDateTime threshold = LocalDateTime.of(2026, 10, 20, 0, 0, 0);

        Task oldDoneTask = new Task();
        oldDoneTask.setTitle("Старая DONE");
        oldDoneTask.setStatus(TaskStatus.DONE);
        oldDoneTask.setCreatedAt(threshold.minusDays(5));

        Task recentDoneTask = new Task();
        recentDoneTask.setTitle("Свежая DONE");
        recentDoneTask.setStatus(TaskStatus.DONE);
        recentDoneTask.setCreatedAt(threshold.plusDays(1));

        Task oldTodoTask = new Task();
        oldTodoTask.setTitle("Старая TODO");
        oldTodoTask.setStatus(TaskStatus.TODO);
        oldTodoTask.setCreatedAt(threshold.minusDays(10));

        entityManager.persist(oldDoneTask);
        entityManager.persist(recentDoneTask);
        entityManager.persist(oldTodoTask);
        entityManager.flush();
        entityManager.clear();

        long deletedCount = taskRepository.deleteByStatusAndCreatedAtBefore(TaskStatus.DONE, threshold);
        entityManager.flush();
        entityManager.clear();

        assertThat(deletedCount).isEqualTo(1L);
        assertThat(taskRepository.findAll())
                .extracting(Task::getTitle)
                .containsExactlyInAnyOrder("Свежая DONE", "Старая TODO");
    }
}