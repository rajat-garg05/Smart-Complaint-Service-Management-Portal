package com.wipro.smart_complaint_portal.controller;

import com.wipro.smart_complaint_portal.dto.CommentRequestDto;
import com.wipro.smart_complaint_portal.dto.CommentResponseDto;
import com.wipro.smart_complaint_portal.service.CommentService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/complaints/{complaintId}/comments")
@RequiredArgsConstructor
public class CommentController {

    private final CommentService commentService;

    @PostMapping
    public ResponseEntity<CommentResponseDto> addComment(
            @PathVariable Long complaintId,
            @Valid @RequestBody CommentRequestDto requestDto) {

        CommentResponseDto savedComment = commentService.addComment(complaintId, requestDto);
        return new ResponseEntity<>(savedComment, HttpStatus.CREATED);
    }

    @GetMapping
    public ResponseEntity<List<CommentResponseDto>> getComments(@PathVariable Long complaintId) {

        List<CommentResponseDto> comments = commentService.getCommentsByComplaintId(complaintId);
        return ResponseEntity.ok(comments);
    }
}