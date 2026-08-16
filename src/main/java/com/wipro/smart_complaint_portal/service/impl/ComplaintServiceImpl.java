package com.wipro.smart_complaint_portal.service.impl;

import com.wipro.smart_complaint_portal.dto.*;
import com.wipro.smart_complaint_portal.entity.Attachment;
import com.wipro.smart_complaint_portal.entity.Complaint;
import com.wipro.smart_complaint_portal.entity.User;
import com.wipro.smart_complaint_portal.entity.ComplaintStatusHistory;
import com.wipro.smart_complaint_portal.enums.ComplaintStatus;
import com.wipro.smart_complaint_portal.exception.ResourceNotFoundException;
import com.wipro.smart_complaint_portal.repository.AttachmentRepository;
import com.wipro.smart_complaint_portal.repository.ComplaintRepository;
import com.wipro.smart_complaint_portal.repository.ComplaintStatusHistoryRepository;
import com.wipro.smart_complaint_portal.repository.UserRepository;
import com.wipro.smart_complaint_portal.service.ComplaintService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ComplaintServiceImpl implements ComplaintService {

    private final ComplaintRepository complaintRepository;
    private final UserRepository userRepository;
    private final AttachmentRepository attachmentRepository;
    private final ComplaintStatusHistoryRepository historyRepository;

    @Override
    @Transactional
    public ComplaintResponseDto createComplaint(ComplaintRequestDto requestDto) {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String currentUserEmail = authentication.getName();

        User customer = userRepository.findByEmail(currentUserEmail)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        Complaint complaint = new Complaint();
        complaint.setTitle(requestDto.getTitle());
        complaint.setDescription(requestDto.getDescription());
        complaint.setPriority(requestDto.getPriority());
        complaint.setCustomer(customer);

        Complaint savedComplaint = complaintRepository.save(complaint);

        ComplaintResponseDto response = new ComplaintResponseDto();
        response.setId(savedComplaint.getId());
        response.setTitle(savedComplaint.getTitle());
        response.setDescription(savedComplaint.getDescription());
        response.setStatus(savedComplaint.getStatus().name());
        response.setPriority(savedComplaint.getPriority().name());
        response.setCustomerEmail(customer.getEmail());
        response.setCreatedAt(savedComplaint.getCreatedAt());

        return response;
    }

    @Override
    @Transactional(readOnly = true)
    public PagedResponseDto<ComplaintResponseDto> getComplaints(int pageNo, int pageSize, String sortBy, String sortDir) {
        Pageable pageable = createPageable(pageNo, pageSize, sortBy, sortDir);
        Page<Complaint> complaintPage = complaintRepository.findAll(pageable);
        return mapToPagedResponse(complaintPage);
    }

    @Override
    @Transactional(readOnly = true)
    public PagedResponseDto<ComplaintResponseDto> getMyComplaints(int pageNo, int pageSize, String sortBy, String sortDir) {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        User user = userRepository.findByEmail(authentication.getName())
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
        Pageable pageable = createPageable(pageNo, pageSize, sortBy, sortDir);
        Page<Complaint> complaintPage = complaintRepository.findByCustomerId(user.getId(), pageable);
        return mapToPagedResponse(complaintPage);
    }

    @Override
    @Transactional(readOnly = true)
    public PagedResponseDto<ComplaintResponseDto> getAssignedComplaints(int pageNo, int pageSize, String sortBy, String sortDir) {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        User user = userRepository.findByEmail(authentication.getName())
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
        Pageable pageable = createPageable(pageNo, pageSize, sortBy, sortDir);
        Page<Complaint> complaintPage = complaintRepository.findByAssigneeIdAndStatusNot(user.getId(), ComplaintStatus.CLOSED, pageable);
        return mapToPagedResponse(complaintPage);
    }

    private Pageable createPageable(int pageNo, int pageSize, String sortBy, String sortDir) {
        Sort sort = sortDir.equalsIgnoreCase(Sort.Direction.ASC.name()) ?
                Sort.by(sortBy).ascending() : Sort.by(sortBy).descending();
        return PageRequest.of(pageNo, pageSize, sort);
    }

    private PagedResponseDto<ComplaintResponseDto> mapToPagedResponse(Page<Complaint> complaintPage) {
        List<ComplaintResponseDto> content = complaintPage.getContent().stream()
                .map(this::mapToResponseDto)
                .toList();
        return new PagedResponseDto<>(
                content,
                complaintPage.getNumber(),
                complaintPage.getSize(),
                complaintPage.getTotalElements(),
                complaintPage.getTotalPages(),
                complaintPage.isLast()
        );
    }

    @Override
    @Transactional(readOnly = true)
    public ComplaintResponseDto getComplaintById(Long complaintId) {
        Complaint complaint = complaintRepository.findById(complaintId)
                .orElseThrow(() -> new ResourceNotFoundException("Complaint not found with id: " + complaintId));

        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String currentUserEmail = authentication.getName();
        String userRole = authentication.getAuthorities().stream().findFirst().get().getAuthority();

        if (userRole.equals("ROLE_CUSTOMER")) {
            if (!complaint.getCustomer().getEmail().equals(currentUserEmail)) {
                throw new AccessDeniedException("You are not authorized to view this complaint.");
            }
        } else if (userRole.equals("ROLE_ENGINEER")) {
            if (complaint.getAssignee() == null || !complaint.getAssignee().getEmail().equals(currentUserEmail)) {
                throw new AccessDeniedException("You are not authorized to view a complaint not assigned to you.");
            }
        }

        ComplaintResponseDto responseDto = mapToResponseDto(complaint);

        List<Attachment> attachments = attachmentRepository.findByComplaintId(complaintId);
        List<AttachmentDto> attachmentDtos = attachments.stream().map(att -> {
            AttachmentDto dto = new AttachmentDto();
            dto.setId(att.getId());
            dto.setFileName(att.getFileName());
            return dto;
        }).collect(Collectors.toList());

        responseDto.setAttachments(attachmentDtos);
        return responseDto;
    }

    @Override
    @Transactional
    public ComplaintResponseDto assignComplaint(Long complaintId, Long engineerId) {
        Complaint complaint = complaintRepository.findById(complaintId)
                .orElseThrow(() -> new ResourceNotFoundException("Complaint not found with id: " + complaintId));
        User engineer = userRepository.findById(engineerId)
                .orElseThrow(() -> new ResourceNotFoundException("Engineer not found with id: " + engineerId));

        if (!engineer.getRole().getName().equals("ENGINEER")) {
            throw new IllegalArgumentException("User is not an engineer");
        }

        complaint.setAssignee(engineer);
        Complaint updatedComplaint = complaintRepository.save(complaint);
        return mapToResponseDto(updatedComplaint);
    }

    @Override
    @Transactional
    public ComplaintResponseDto updateComplaintStatus(Long complaintId, ComplaintStatusUpdateDto statusDto) {
        Complaint complaint = complaintRepository.findById(complaintId)
                .orElseThrow(() -> new ResourceNotFoundException("Complaint not found with id: " + complaintId));

        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String currentUserEmail = authentication.getName();
        String userRole = authentication.getAuthorities().stream().findFirst().get().getAuthority();
        User currentUser = userRepository.findByEmail(currentUserEmail)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        ComplaintStatus currentStatus = complaint.getStatus();
        ComplaintStatus newStatus = statusDto.getStatus();

        if (currentStatus == newStatus) {
            return mapToResponseDto(complaint);
        }

        if (userRole.equals("ROLE_ENGINEER")) {
            if (complaint.getAssignee() == null || !complaint.getAssignee().getEmail().equals(currentUserEmail)) {
                throw new AccessDeniedException("You are not authorized to update a complaint not assigned to you.");
            }
            if (!((currentStatus == ComplaintStatus.OPEN && newStatus == ComplaintStatus.IN_PROGRESS) ||
                  (currentStatus == ComplaintStatus.IN_PROGRESS && newStatus == ComplaintStatus.RESOLVED))) {
                throw new IllegalArgumentException("Invalid state transition for Engineer. Allowed: OPEN -> IN_PROGRESS, IN_PROGRESS -> RESOLVED.");
            }
        } else if (userRole.equals("ROLE_CUSTOMER")) {
            if (!complaint.getCustomer().getEmail().equals(currentUserEmail)) {
                throw new AccessDeniedException("You are not authorized to update this complaint.");
            }
            if (!(currentStatus == ComplaintStatus.RESOLVED &&
                  (newStatus == ComplaintStatus.CLOSED || newStatus == ComplaintStatus.IN_PROGRESS))) {
                throw new IllegalArgumentException("Invalid state transition for Customer. Allowed: RESOLVED -> CLOSED, RESOLVED -> IN_PROGRESS.");
            }
        } else if (!userRole.equals("ROLE_ADMIN")) {
            throw new AccessDeniedException("Unauthorized to change complaint status.");
        }

        complaint.setStatus(newStatus);
        Complaint updatedComplaint = complaintRepository.save(complaint);

        ComplaintStatusHistory history = new ComplaintStatusHistory();
        history.setComplaint(updatedComplaint);
        history.setOldStatus(currentStatus);
        history.setNewStatus(newStatus);
        history.setChangedBy(currentUser);
        history.setNote("Status updated via API");
        historyRepository.save(history);

        return mapToResponseDto(updatedComplaint);
    }

    private ComplaintResponseDto mapToResponseDto(Complaint complaint) {
        ComplaintResponseDto response = new ComplaintResponseDto();
        response.setId(complaint.getId());
        response.setTitle(complaint.getTitle());
        response.setDescription(complaint.getDescription());
        response.setStatus(complaint.getStatus().name());
        response.setPriority(complaint.getPriority().name());
        response.setCustomerEmail(complaint.getCustomer().getEmail());
        if (complaint.getAssignee() != null) {
            response.setAssigneeName(complaint.getAssignee().getFirstName() + " " + complaint.getAssignee().getLastName());
        }
        response.setCreatedAt(complaint.getCreatedAt());
        return response;
    }

    @Override
    @Transactional(readOnly = true)
    public AnalyticsResponseDto getComplaintAnalytics() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String currentUserEmail = authentication.getName();
        String userRole = authentication.getAuthorities().stream().findFirst().get().getAuthority();

        if (userRole.equals("ROLE_ENGINEER")) {
            User engineer = userRepository.findByEmail(currentUserEmail)
                    .orElseThrow(() -> new ResourceNotFoundException("User not found"));
            long open = complaintRepository.countByAssigneeIdAndStatus(engineer.getId(), ComplaintStatus.OPEN);
            long inProgress = complaintRepository.countByAssigneeIdAndStatus(engineer.getId(), ComplaintStatus.IN_PROGRESS);
            long resolved = complaintRepository.countByAssigneeIdAndStatus(engineer.getId(), ComplaintStatus.RESOLVED);
            long total = open + inProgress + resolved;
            long closed = complaintRepository.countByAssigneeIdAndStatus(engineer.getId(), ComplaintStatus.CLOSED);
            return new AnalyticsResponseDto(total, open, inProgress, resolved, closed);
        } else {
            long total = complaintRepository.count();
            long open = complaintRepository.countByStatus(ComplaintStatus.OPEN);
            long inProgress = complaintRepository.countByStatus(ComplaintStatus.IN_PROGRESS);
            long resolved = complaintRepository.countByStatus(ComplaintStatus.RESOLVED);
            long closed = complaintRepository.countByStatus(ComplaintStatus.CLOSED);
            return new AnalyticsResponseDto(total, open, inProgress, resolved, closed);
        }
    }
}
