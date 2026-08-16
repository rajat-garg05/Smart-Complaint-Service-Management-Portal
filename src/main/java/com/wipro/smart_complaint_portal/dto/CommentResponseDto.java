package com.wipro.smart_complaint_portal.dto;

import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

@Getter
@Setter
public class CommentResponseDto {
    private Long id;
    private String message;
    private String authorName;
    private String authorRole;
    private String authorEmail;
    private LocalDateTime createdAt;
}
