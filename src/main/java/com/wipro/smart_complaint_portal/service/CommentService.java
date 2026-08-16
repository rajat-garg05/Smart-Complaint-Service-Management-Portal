package com.wipro.smart_complaint_portal.service;

import com.wipro.smart_complaint_portal.dto.CommentRequestDto;
import com.wipro.smart_complaint_portal.dto.CommentResponseDto;

import java.util.List;

public interface CommentService {
    CommentResponseDto addComment(Long complaintId, CommentRequestDto requestDto);
    List<CommentResponseDto> getCommentsByComplaintId(Long complaintId);
}