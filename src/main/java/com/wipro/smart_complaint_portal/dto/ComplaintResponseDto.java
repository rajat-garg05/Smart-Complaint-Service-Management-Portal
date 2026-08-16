package com.wipro.smart_complaint_portal.dto;

import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;
import java.util.List;

@Getter
@Setter
public class ComplaintResponseDto {
    private Long id;
    private String title;
    private String description;
    private String status;
    private String priority;
    private String customerEmail;
    private String assigneeName;
    private LocalDateTime createdAt;
    private List<AttachmentDto> attachments;
}