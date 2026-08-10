package com.taskmanager.controller;

import com.taskmanager.dto.attachment.*;
import com.taskmanager.service.AttachmentService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/tasks/{taskId}/attachments")
@RequiredArgsConstructor
public class AttachmentController {

    private final AttachmentService attachmentService;

    @PostMapping
    public AttachmentResponse addAttachment(Authentication auth, @PathVariable Long taskId, @Valid @RequestBody AttachmentRequest request) {
        return attachmentService.addAttachment(auth.getName(), taskId, request);
    }

    @GetMapping
    public List<AttachmentResponse> getAttachments(Authentication auth, @PathVariable Long taskId) {
        return attachmentService.getAttachments(auth.getName(), taskId);
    }
}
