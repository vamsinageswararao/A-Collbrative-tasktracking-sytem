package com.taskmanager.repository;

import com.taskmanager.entity.Task;
import com.taskmanager.entity.TaskStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface TaskRepository extends JpaRepository<Task, Long> {
    List<Task> findByTeamId(Long teamId);
    List<Task> findByTeamIdAndStatus(Long teamId, TaskStatus status);
    List<Task> findByAssigneeId(Long userId);
    List<Task> findByTeamIdAndTitleContainingIgnoreCase(Long teamId, String title);
}
