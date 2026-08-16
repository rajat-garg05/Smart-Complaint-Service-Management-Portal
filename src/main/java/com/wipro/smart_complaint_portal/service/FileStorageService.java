package com.wipro.smart_complaint_portal.service;

import com.wipro.smart_complaint_portal.entity.Attachment;
import org.springframework.web.multipart.MultipartFile;

public interface FileStorageService {
    Attachment uploadAttachment(Long complaintId, MultipartFile file);
    org.springframework.core.io.Resource downloadAttachment(Long attachmentId);
}