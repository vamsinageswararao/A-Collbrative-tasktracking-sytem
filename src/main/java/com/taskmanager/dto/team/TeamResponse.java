package com.taskmanager.dto.team;

import lombok.*;

@Data @Builder
public class TeamResponse {
    private Long id;
    private String name;
    private String description;
    private String createdBy;
}
