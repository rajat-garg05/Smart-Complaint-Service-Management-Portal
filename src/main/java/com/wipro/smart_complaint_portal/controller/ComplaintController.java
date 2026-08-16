package com.wipro.smart_complaint_portal.controller;

import com.wipro.smart_complaint_portal.dto.*;
import com.wipro.smart_complaint_portal.service.ComplaintService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import com.wipro.smart_complaint_portal.service.FileStorageService;

@RestController
@RequestMapping("/api/complaints")
@RequiredArgsConstructor
public class ComplaintController {

    private final ComplaintService complaintService;
    private final FileStorageService fileStorageService;

    @PostMapping
    @PreAuthorize("hasRole('CUSTOMER')")
    public ResponseEntity<ComplaintResponseDto> createComplaint(@Valid @RequestBody ComplaintRequestDto requestDto) {
        ComplaintResponseDto createdComplaint = complaintService.createComplaint(requestDto);
        return new ResponseEntity<>(createdComplaint, HttpStatus.CREATED);
    }

    @GetMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<PagedResponseDto<ComplaintResponseDto>> getAllComplaints(
            @RequestParam(value = "pageNo", defaultValue = "0", required = false) int pageNo,
            @RequestParam(value = "PageSize", defaultValue = "10", required = false) int pageSize,
            @RequestParam(value = "sortBy", defaultValue = "createdAt", required = false) String sortBy,
            @RequestParam(value = "sortDir", defaultValue = "desc", required = false) String sortDir
        ){
        PagedResponseDto<ComplaintResponseDto> responseDto = complaintService.getComplaints(pageNo, pageSize, sortBy, sortDir);
        return ResponseEntity.ok(responseDto);
    }

    @GetMapping("/my")
    @PreAuthorize("hasRole('CUSTOMER')")
    public ResponseEntity<PagedResponseDto<ComplaintResponseDto>> getMyComplaints(
            @RequestParam(value = "pageNo", defaultValue = "0", required = false) int pageNo,
            @RequestParam(value = "PageSize", defaultValue = "10", required = false) int pageSize,
            @RequestParam(value = "sortBy", defaultValue = "createdAt", required = false) String sortBy,
            @RequestParam(value = "sortDir", defaultValue = "desc", required = false) String sortDir
        ){
        PagedResponseDto<ComplaintResponseDto> responseDto = complaintService.getMyComplaints(pageNo, pageSize, sortBy, sortDir);
        return ResponseEntity.ok(responseDto);
    }

    @GetMapping("/assigned")
    @PreAuthorize("hasRole('ENGINEER')")
    public ResponseEntity<PagedResponseDto<ComplaintResponseDto>> getAssignedComplaints(
            @RequestParam(value = "pageNo", defaultValue = "0", required = false) int pageNo,
            @RequestParam(value = "PageSize", defaultValue = "10", required = false) int pageSize,
            @RequestParam(value = "sortBy", defaultValue = "createdAt", required = false) String sortBy,
            @RequestParam(value = "sortDir", defaultValue = "desc", required = false) String sortDir
        ){
        PagedResponseDto<ComplaintResponseDto> responseDto = complaintService.getAssignedComplaints(pageNo, pageSize, sortBy, sortDir);
        return ResponseEntity.ok(responseDto);
    }

    @GetMapping("/{id}")
    public ResponseEntity<ComplaintResponseDto> getComplaintById(@PathVariable Long id) {
        ComplaintResponseDto complaint = complaintService.getComplaintById(id);
        return ResponseEntity.ok(complaint);
    }

    @PatchMapping("/{id}/assign/{engineerId}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ComplaintResponseDto> assignComplaint(
            @PathVariable Long id,
            @PathVariable Long engineerId) {
        ComplaintResponseDto updatedComplaint = complaintService.assignComplaint(id, engineerId);
        return ResponseEntity.ok(updatedComplaint);
    }

    @PatchMapping("/{id}/status")
    @PreAuthorize("hasAnyRole('ADMIN', 'ENGINEER', 'CUSTOMER')")
    public ResponseEntity<ComplaintResponseDto> updateStatus(
            @PathVariable Long id,
            @Valid @RequestBody ComplaintStatusUpdateDto statusDto) {
        ComplaintResponseDto updatedComplaint = complaintService.updateComplaintStatus(id, statusDto);
        return ResponseEntity.ok(updatedComplaint);
    }

    @PostMapping(value = "/{id}/attachments", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<?> uploadAttachment(
            @PathVariable Long id,
            @RequestParam("file") MultipartFile file) {
        if (file.isEmpty()) {
            return ResponseEntity.badRequest().body("Please select a file to upload.");
        }
        fileStorageService.uploadAttachment(id, file);
        return ResponseEntity.ok("File uploaded successfully.");
    }

    @GetMapping("/analytics")
    @PreAuthorize("hasAnyRole('ADMIN', 'ENGINEER')")
    public ResponseEntity<AnalyticsResponseDto> getAnalytics() {
        AnalyticsResponseDto analytics = complaintService.getComplaintAnalytics();
        return ResponseEntity.ok(analytics);
    }
}