package com.wipro.smart_complaint_portal.repository;

import com.wipro.smart_complaint_portal.entity.Comment;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface CommentRepository extends JpaRepository<Comment, Long> {

    List<Comment> findByComplaintIdOrderByCreatedAtAsc(Long complaintId);
}