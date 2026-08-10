package com.taskmanager.controller;

import com.taskmanager.dto.comment.*;
import com.taskmanager.service.CommentService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/tasks/{taskId}/comments")
@RequiredArgsConstructor
public class CommentController {

    private final CommentService commentService;

    @PostMapping
    public CommentResponse addComment(Authentication auth, @PathVariable Long taskId, @Valid @RequestBody CommentRequest request) {
        return commentService.addComment(auth.getName(), taskId, request);
    }

    @GetMapping
    public List<CommentResponse> getComments(Authentication auth, @PathVariable Long taskId) {
        return commentService.getComments(auth.getName(), taskId);
    }
}
