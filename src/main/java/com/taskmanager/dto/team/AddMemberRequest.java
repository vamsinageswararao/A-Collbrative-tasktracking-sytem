package com.taskmanager.dto.team;

import jakarta.validation.constraints.*;
import lombok.Data;

@Data
public class AddMemberRequest {
    @NotBlank @Email
    private String email;
    @NotBlank
    private String role; // ADMIN or MEMBER
}
