package com.taskmanager.dto.user;

import lombok.*;

@Data @Builder
public class UserResponse {
    private Long id;
    private String name;
    private String email;
}
