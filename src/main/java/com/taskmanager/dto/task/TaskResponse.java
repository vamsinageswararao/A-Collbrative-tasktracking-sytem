package com.taskmanager.dto.task;

import com.taskmanager.entity.TaskStatus;
import lombok.*;
import java.time.LocalDate;

@Data @Builder
public class TaskResponse {
    private Long id;
    private String title;
    private String description;
    private LocalDate dueDate;
    private TaskStatus status;
    private Long teamId;
    private String assigneeName;
}
