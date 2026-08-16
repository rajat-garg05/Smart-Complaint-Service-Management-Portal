package com.wipro.smart_complaint_portal.repository;

import com.wipro.smart_complaint_portal.entity.Complaint;
import com.wipro.smart_complaint_portal.enums.ComplaintStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ComplaintRepository extends JpaRepository<Complaint, Long> {

    Page<Complaint> findByCustomerId(Long customerId, Pageable pageable);
    Page<Complaint> findByAssigneeId(Long assigneeId, Pageable pageable);
    Page<Complaint> findByAssigneeIdAndStatusNot(Long assigneeId, ComplaintStatus status, Pageable pageable);
    
    long countByStatus(ComplaintStatus status);
    long countByAssigneeId(Long assigneeId);
    long countByAssigneeIdAndStatus(Long assigneeId, ComplaintStatus status);

}