package com.taskmanager.dto.attachment;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class AttachmentRequest {
    @NotBlank
    private String fileUrl;
    private String fileName;
}
