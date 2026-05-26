package com.taskapi.dto;

import com.taskapi.model.Task.TaskPriority;
import com.taskapi.model.Task.TaskStatus;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.time.LocalDateTime;

public class TaskDto {

    @Data @Builder @NoArgsConstructor @AllArgsConstructor
    public static class CreateRequest {
        @NotBlank(message = "Title is required")
        @Size(min = 1, max = 100, message = "Title must be between 1 and 100 characters")
        private String title;
        @Size(max = 500)
        private String description;
        private TaskPriority priority = TaskPriority.MEDIUM;
    }

    @Data @Builder @NoArgsConstructor @AllArgsConstructor
    public static class UpdateRequest {
        @Size(min = 1, max = 100) private String title;
        @Size(max = 500) private String description;
        private TaskStatus status;
        private TaskPriority priority;
    }

    @Data @Builder @NoArgsConstructor @AllArgsConstructor
    public static class Response {
        private Long id;
        private String title;
        private String description;
        private TaskStatus status;
        private TaskPriority priority;
        private String ownerUsername;
        private LocalDateTime createdAt;
        private LocalDateTime updatedAt;
    }
}
