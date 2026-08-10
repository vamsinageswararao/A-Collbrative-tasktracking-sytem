package com.taskmanager.service;

import com.taskmanager.dto.task.*;
import com.taskmanager.entity.*;
import com.taskmanager.exception.*;
import com.taskmanager.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class TaskService {

    private final TaskRepository taskRepository;
    private final TeamRepository teamRepository;
    private final UserRepository userRepository;
    private final TeamService teamService;

    public TaskResponse createTask(String email, TaskRequest request) {
        teamService.requireMember(request.getTeamId(), email);
        Team team = teamRepository.findById(request.getTeamId())
                .orElseThrow(() -> new ResourceNotFoundException("Team not found"));
        User creator = userRepository.findByEmail(email).orElseThrow();

        User assignee = null;
        if (request.getAssigneeId() != null) {
            assignee = userRepository.findById(request.getAssigneeId())
                    .orElseThrow(() -> new ResourceNotFoundException("Assignee not found"));
        }

        Task task = Task.builder()
                .title(request.getTitle())
                .description(request.getDescription())
                .dueDate(request.getDueDate())
                .team(team)
                .assignee(assignee)
                .createdBy(creator)
                .build();
        taskRepository.save(task);
        return toResponse(task);
    }

    public List<TaskResponse> getTasksByTeam(String email, Long teamId, TaskStatus status, String search) {
        teamService.requireMember(teamId, email);
        List<Task> tasks;
        if (search != null && !search.isBlank()) {
            tasks = taskRepository.findByTeamIdAndTitleContainingIgnoreCase(teamId, search);
        } else if (status != null) {
            tasks = taskRepository.findByTeamIdAndStatus(teamId, status);
        } else {
            tasks = taskRepository.findByTeamId(teamId);
        }
        return tasks.stream().map(this::toResponse).toList();
    }

    public List<TaskResponse> getMyTasks(String email) {
        User user = userRepository.findByEmail(email).orElseThrow(() -> new ResourceNotFoundException("User not found"));
        return taskRepository.findByAssigneeId(user.getId()).stream().map(this::toResponse).toList();
    }

    public TaskResponse getTask(String email, Long taskId) {
        Task task = getTaskOrThrow(taskId);
        teamService.requireMember(task.getTeam().getId(), email);
        return toResponse(task);
    }

    public TaskResponse updateTask(String email, Long taskId, TaskRequest request) {
        Task task = getTaskOrThrow(taskId);
        teamService.requireMember(task.getTeam().getId(), email);

        task.setTitle(request.getTitle());
        task.setDescription(request.getDescription());
        task.setDueDate(request.getDueDate());
        if (request.getAssigneeId() != null) {
            User assignee = userRepository.findById(request.getAssigneeId())
                    .orElseThrow(() -> new ResourceNotFoundException("Assignee not found"));
            task.setAssignee(assignee);
        }
        task.setUpdatedAt(LocalDateTime.now());
        taskRepository.save(task);
        return toResponse(task);
    }

    public TaskResponse updateStatus(String email, Long taskId, TaskStatus status) {
        Task task = getTaskOrThrow(taskId);
        teamService.requireMember(task.getTeam().getId(), email);
        task.setStatus(status);
        task.setUpdatedAt(LocalDateTime.now());
        taskRepository.save(task);
        return toResponse(task);
    }

    public void deleteTask(String email, Long taskId) {
        Task task = getTaskOrThrow(taskId);
        teamService.requireAdmin(task.getTeam().getId(), email);
        taskRepository.delete(task);
    }

    public Task getTaskOrThrow(Long taskId) {
        return taskRepository.findById(taskId).orElseThrow(() -> new ResourceNotFoundException("Task not found"));
    }

    private TaskResponse toResponse(Task task) {
        return TaskResponse.builder()
                .id(task.getId()).title(task.getTitle()).description(task.getDescription())
                .dueDate(task.getDueDate()).status(task.getStatus()).teamId(task.getTeam().getId())
                .assigneeName(task.getAssignee() != null ? task.getAssignee().getName() : null)
                .build();
    }
}
