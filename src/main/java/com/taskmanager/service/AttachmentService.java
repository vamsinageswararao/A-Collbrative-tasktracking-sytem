package com.taskmanager.service;

import com.taskmanager.dto.attachment.*;
import com.taskmanager.entity.*;
import com.taskmanager.repository.AttachmentRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import java.util.List;

@Service
@RequiredArgsConstructor
public class AttachmentService {

    private final AttachmentRepository attachmentRepository;
    private final TaskService taskService;
    private final UserService userService;
    private final TeamService teamService;

    public AttachmentResponse addAttachment(String email, Long taskId, AttachmentRequest request) {
        Task task = taskService.getTaskOrThrow(taskId);
        teamService.requireMember(task.getTeam().getId(), email);
        User user = userService.getByEmail(email);

        Attachment attachment = Attachment.builder()
                .task(task).fileUrl(request.getFileUrl()).fileName(request.getFileName()).uploadedBy(user).build();
        attachmentRepository.save(attachment);
        return toResponse(attachment);
    }

    public List<AttachmentResponse> getAttachments(String email, Long taskId) {
        Task task = taskService.getTaskOrThrow(taskId);
        teamService.requireMember(task.getTeam().getId(), email);
        return attachmentRepository.findByTaskId(taskId).stream().map(this::toResponse).toList();
    }

    private AttachmentResponse toResponse(Attachment a) {
        return AttachmentResponse.builder().id(a.getId()).fileUrl(a.getFileUrl())
                .fileName(a.getFileName()).uploadedBy(a.getUploadedBy().getName()).build();
    }
}
