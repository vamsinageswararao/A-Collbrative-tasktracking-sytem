package com.taskmanager.controller;

import com.taskmanager.dto.task.*;
import com.taskmanager.entity.TaskStatus;
import com.taskmanager.service.TaskService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/tasks")
@RequiredArgsConstructor
public class TaskController {

    private final TaskService taskService;

    @PostMapping
    public TaskResponse createTask(Authentication auth, @Valid @RequestBody TaskRequest request) {
        return taskService.createTask(auth.getName(), request);
    }

    // filter by team, optional status/search
    @GetMapping
    public List<TaskResponse> getTasks(Authentication auth, @RequestParam Long teamId,
                                        @RequestParam(required = false) TaskStatus status,
                                        @RequestParam(required = false) String search) {
        return taskService.getTasksByTeam(auth.getName(), teamId, status, search);
    }

    @GetMapping("/my-tasks")
    public List<TaskResponse> getMyTasks(Authentication auth) {
        return taskService.getMyTasks(auth.getName());
    }

    @GetMapping("/{id}")
    public TaskResponse getTask(Authentication auth, @PathVariable Long id) {
        return taskService.getTask(auth.getName(), id);
    }

    @PutMapping("/{id}")
    public TaskResponse updateTask(Authentication auth, @PathVariable Long id, @Valid @RequestBody TaskRequest request) {
        return taskService.updateTask(auth.getName(), id, request);
    }

    @PatchMapping("/{id}/status")
    public TaskResponse updateStatus(Authentication auth, @PathVariable Long id, @RequestParam TaskStatus status) {
        return taskService.updateStatus(auth.getName(), id, status);
    }

    @DeleteMapping("/{id}")
    public void deleteTask(Authentication auth, @PathVariable Long id) {
        taskService.deleteTask(auth.getName(), id);
    }
}
