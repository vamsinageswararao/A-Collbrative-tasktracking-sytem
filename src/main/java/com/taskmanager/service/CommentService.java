package com.taskmanager.service;

import com.taskmanager.dto.comment.*;
import com.taskmanager.entity.*;
import com.taskmanager.repository.CommentRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import java.util.List;

@Service
@RequiredArgsConstructor
public class CommentService {

    private final CommentRepository commentRepository;
    private final TaskService taskService;
    private final UserService userService;
    private final TeamService teamService;

    public CommentResponse addComment(String email, Long taskId, CommentRequest request) {
        Task task = taskService.getTaskOrThrow(taskId);
        teamService.requireMember(task.getTeam().getId(), email);
        User user = userService.getByEmail(email);

        Comment comment = Comment.builder().task(task).user(user).content(request.getContent()).build();
        commentRepository.save(comment);
        return toResponse(comment);
    }

    public List<CommentResponse> getComments(String email, Long taskId) {
        Task task = taskService.getTaskOrThrow(taskId);
        teamService.requireMember(task.getTeam().getId(), email);
        return commentRepository.findByTaskId(taskId).stream().map(this::toResponse).toList();
    }

    private CommentResponse toResponse(Comment c) {
        return CommentResponse.builder().id(c.getId()).content(c.getContent())
                .userName(c.getUser().getName()).createdAt(c.getCreatedAt()).build();
    }
}
