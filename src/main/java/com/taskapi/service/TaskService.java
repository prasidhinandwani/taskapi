package com.taskapi.service;

import com.taskapi.dto.TaskDto;
import com.taskapi.exception.TaskNotFoundException;
import com.taskapi.exception.UnauthorizedAccessException;
import com.taskapi.model.Task;
import com.taskapi.model.Task.TaskStatus;
import com.taskapi.repository.TaskRepository;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class TaskService {

    private final TaskRepository taskRepository;

    public TaskService(TaskRepository taskRepository) {
        this.taskRepository = taskRepository;
    }

    public TaskDto.Response createTask(TaskDto.CreateRequest request, String username) {
        Task task = Task.builder()
                .title(request.getTitle())
                .description(request.getDescription())
                .status(TaskStatus.TODO)
                .priority(request.getPriority())
                .ownerUsername(username)
                .createdAt(LocalDateTime.now())
                .updatedAt(LocalDateTime.now())
                .build();
        return toResponse(taskRepository.save(task));
    }

    public List<TaskDto.Response> getAllTasksForUser(String username) {
        return taskRepository.findByOwnerUsername(username)
                .stream()
                .map(this::toResponse)
                .collect(Collectors.toList());
    }

    public TaskDto.Response getTaskById(Long id, String username) {
        return toResponse(findAndAuthorize(id, username));
    }

    public TaskDto.Response updateTask(Long id, TaskDto.UpdateRequest request, String username) {
        Task task = findAndAuthorize(id, username);
        if (request.getTitle() != null)       task.setTitle(request.getTitle());
        if (request.getDescription() != null) task.setDescription(request.getDescription());
        if (request.getStatus() != null)      task.setStatus(request.getStatus());
        if (request.getPriority() != null)    task.setPriority(request.getPriority());
        task.setUpdatedAt(LocalDateTime.now());
        return toResponse(taskRepository.save(task));
    }

    public void deleteTask(Long id, String username) {
        findAndAuthorize(id, username);
        taskRepository.deleteById(id);
    }

    private Task findAndAuthorize(Long id, String username) {
        Task task = taskRepository.findById(id)
                .orElseThrow(() -> new TaskNotFoundException(id));
        if (!task.getOwnerUsername().equals(username)) {
            throw new UnauthorizedAccessException("You do not have access to task: " + id);
        }
        return task;
    }

    public TaskDto.Response toResponse(Task task) {
        return TaskDto.Response.builder()
                .id(task.getId())
                .title(task.getTitle())
                .description(task.getDescription())
                .status(task.getStatus())
                .priority(task.getPriority())
                .ownerUsername(task.getOwnerUsername())
                .createdAt(task.getCreatedAt())
                .updatedAt(task.getUpdatedAt())
                .build();
    }
}
