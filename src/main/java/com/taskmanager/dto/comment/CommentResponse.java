package com.taskmanager.dto.comment;

import lombok.*;
import java.time.LocalDateTime;

@Data @Builder
public class CommentResponse {
    private Long id;
    private String content;
    private String userName;
    private LocalDateTime createdAt;
}
