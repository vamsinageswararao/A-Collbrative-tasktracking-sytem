package com.taskmanager.dto.attachment;

import lombok.*;

@Data @Builder
public class AttachmentResponse {
    private Long id;
    private String fileUrl;
    private String fileName;
    private String uploadedBy;
}
