package com.wipro.smart_complaint_portal.dto;

import com.wipro.smart_complaint_portal.enums.ComplaintStatus;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class ComplaintStatusUpdateDto {
    @NotNull(message = "Status cannot be null")
    private ComplaintStatus status;
}