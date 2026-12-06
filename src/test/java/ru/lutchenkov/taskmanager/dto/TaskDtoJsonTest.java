package ru.lutchenkov.taskmanager.dto;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.json.JsonTest;
import org.springframework.boot.test.json.JacksonTester;
import org.springframework.boot.test.json.JsonContent;
import ru.lutchenkov.taskmanager.model.TaskStatus;

import java.time.LocalDateTime;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

@JsonTest
class TaskDtoJsonTest {

    private static final LocalDateTime FIXED_DATE = LocalDateTime.of(2026, 11, 20, 15, 30, 45);
    private static final String ISO_DATE = "2026-11-20T15:30:45";

    @Autowired
    private JacksonTester<TaskDto> json;

    @Test
    void shouldSerializeTaskDtoWithIsoDate() throws Exception {
        TaskDto dto = new TaskDto();
        dto.setId(1L);
        dto.setTitle("Изучить @JsonTest");
        dto.setDescription("Проверить сериализацию даты и списков");
        dto.setStatus(TaskStatus.TODO);
        dto.setCreatedAt(FIXED_DATE);
        dto.setAssigneeId(10L);
        dto.setAssigneeName("petr@mail.ru");
        dto.setTags(List.of("backend", "testing"));

        JsonContent<TaskDto> result = json.write(dto);

        assertThat(result).extractingJsonPathNumberValue("$.id").isEqualTo(1);
        assertThat(result).extractingJsonPathStringValue("$.title").isEqualTo("Изучить @JsonTest");
        assertThat(result).extractingJsonPathStringValue("$.description").isEqualTo("Проверить сериализацию даты и списков");
        assertThat(result).extractingJsonPathStringValue("$.status").isEqualTo("TODO");
        assertThat(result).extractingJsonPathStringValue("$.createdAt").isEqualTo(ISO_DATE);
        assertThat(result).extractingJsonPathNumberValue("$.assigneeId").isEqualTo(10);
        assertThat(result).extractingJsonPathStringValue("$.assigneeName").isEqualTo("petr@mail.ru");
        assertThat(result).extractingJsonPathArrayValue("$.tags").containsExactly("backend", "testing");
    }

    @Test
    void shouldSerializeTaskDtoWhenOptionalFieldsAreNull() throws Exception {
        TaskDto dto = new TaskDto();
        dto.setId(2L);
        dto.setTitle("Новая задача без исполнителя");
        dto.setStatus(TaskStatus.TODO);
        dto.setCreatedAt(FIXED_DATE);

        JsonContent<TaskDto> result = json.write(dto);

        assertThat(result).extractingJsonPathNumberValue("$.id").isEqualTo(2);
        assertThat(result).extractingJsonPathStringValue("$.title").isEqualTo("Новая задача без исполнителя");
        assertThat(result).extractingJsonPathStringValue("$.status").isEqualTo("TODO");
        assertThat(result).extractingJsonPathStringValue("$.createdAt").isEqualTo(ISO_DATE);
        assertThat(result).hasEmptyJsonPathValue("$.assigneeId");
        assertThat(result).hasEmptyJsonPathValue("$.assigneeName");
        assertThat(result).hasEmptyJsonPathValue("$.tags");
    }

    @Test
    void shouldDeserializeTaskDtoWithIsoDate() throws Exception {
        String content = """
                {
                  "id": 1,
                  "title": "Изучить @JsonTest",
                  "description": "Проверить сериализацию даты и списков",
                  "status": "TODO",
                  "createdAt": "2026-11-20T15:30:45",
                  "assigneeId": 10,
                  "assigneeName": "petr@mail.ru",
                  "tags": ["backend", "testing"]
                }
                """;

        TaskDto parsed = json.parseObject(content);

        assertThat(parsed.getId()).isEqualTo(1L);
        assertThat(parsed.getTitle()).isEqualTo("Изучить @JsonTest");
        assertThat(parsed.getDescription()).isEqualTo("Проверить сериализацию даты и списков");
        assertThat(parsed.getStatus()).isEqualTo(TaskStatus.TODO);
        assertThat(parsed.getCreatedAt()).isEqualTo(FIXED_DATE);
        assertThat(parsed.getAssigneeId()).isEqualTo(10L);
        assertThat(parsed.getAssigneeName()).isEqualTo("petr@mail.ru");
        assertThat(parsed.getTags()).containsExactly("backend", "testing");
    }
}