package com.wipro.smart_complaint_portal.service;

import com.wipro.smart_complaint_portal.dto.*;

public interface ComplaintService {
    ComplaintResponseDto createComplaint(ComplaintRequestDto requestDto);
    PagedResponseDto<ComplaintResponseDto> getComplaints(int pageNo, int pageSize, String sortBy, String sortDir);
    PagedResponseDto<ComplaintResponseDto> getMyComplaints(int pageNo, int pageSize, String sortBy, String sortDir);
    PagedResponseDto<ComplaintResponseDto> getAssignedComplaints(int pageNo, int pageSize, String sortBy, String sortDir);
    ComplaintResponseDto getComplaintById(Long complaintId);
    ComplaintResponseDto assignComplaint(Long complaintId, Long engineerId);
    ComplaintResponseDto updateComplaintStatus(Long complaintId, ComplaintStatusUpdateDto statusDto);
    AnalyticsResponseDto getComplaintAnalytics();
}