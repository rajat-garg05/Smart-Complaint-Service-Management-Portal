package com.wipro.smart_complaint_portal.service.impl;

import com.wipro.smart_complaint_portal.dto.CommentRequestDto;
import com.wipro.smart_complaint_portal.dto.CommentResponseDto;
import com.wipro.smart_complaint_portal.entity.Comment;
import com.wipro.smart_complaint_portal.entity.Complaint;
import com.wipro.smart_complaint_portal.entity.User;
import com.wipro.smart_complaint_portal.exception.ResourceNotFoundException;
import com.wipro.smart_complaint_portal.repository.CommentRepository;
import com.wipro.smart_complaint_portal.repository.ComplaintRepository;
import com.wipro.smart_complaint_portal.repository.UserRepository;
import com.wipro.smart_complaint_portal.service.CommentService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import org.springframework.security.access.AccessDeniedException;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class CommentServiceImpl implements CommentService {

    private final CommentRepository commentRepository;
    private final ComplaintRepository complaintRepository;
    private final UserRepository userRepository;

    @Override
    @Transactional
    public CommentResponseDto addComment(Long complaintId, CommentRequestDto requestDto) {

        Complaint complaint = complaintRepository.findById(complaintId)
                .orElseThrow(() -> new ResourceNotFoundException("Complaint not found"));

        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        User currentUser = userRepository.findByEmail(authentication.getName())
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        validateAccess(complaint, currentUser);

        Comment comment = new Comment();
        comment.setMessage(requestDto.getMessage());
        comment.setComplaint(complaint);
        comment.setAuthor(currentUser);

        Comment savedComment = commentRepository.save(comment);

        return mapToDto(savedComment);
    }

    @Override
    @Transactional(readOnly = true)
    public List<CommentResponseDto> getCommentsByComplaintId(Long complaintId) {

        Complaint complaint = complaintRepository.findById(complaintId)
                .orElseThrow(() -> new ResourceNotFoundException("Complaint not found"));

        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        User currentUser = userRepository.findByEmail(authentication.getName())
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        validateAccess(complaint, currentUser);

        List<Comment> comments = commentRepository.findByComplaintIdOrderByCreatedAtAsc(complaintId);

        return comments.stream().map(this::mapToDto).collect(Collectors.toList());
    }

    private void validateAccess(Complaint complaint, User user) {
        String role = user.getRole().getName();

        if (role.equals("ADMIN")) {
            return;
        }
        if (role.equals("CUSTOMER") && !complaint.getCustomer().getId().equals(user.getId())) {
            throw new AccessDeniedException("You do not have access to this complaint.");
        }
        if (role.equals("ENGINEER")) {
            if (complaint.getAssignee() == null || !complaint.getAssignee().getId().equals(user.getId())) {
                throw new AccessDeniedException("You can only access complaints assigned to you.");
            }
        }
    }

    private CommentResponseDto mapToDto(Comment comment) {
        CommentResponseDto dto = new CommentResponseDto();
        dto.setId(comment.getId());
        dto.setMessage(comment.getMessage());
        dto.setAuthorName(comment.getAuthor().getFirstName() + " " + comment.getAuthor().getLastName());
        dto.setAuthorRole(comment.getAuthor().getRole().getName());
        dto.setAuthorEmail(comment.getAuthor().getEmail());
        dto.setCreatedAt(comment.getCreatedAt());
        return dto;
    }
}
