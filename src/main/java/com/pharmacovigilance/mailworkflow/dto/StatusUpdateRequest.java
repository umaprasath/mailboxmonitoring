package com.pharmacovigilance.mailworkflow.dto;

import com.pharmacovigilance.mailworkflow.model.WorkflowStatus;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Data
@Schema(description = "Request object for updating workflow item status")
public class StatusUpdateRequest {
    
    @Schema(description = "New status for the workflow item", 
            example = "IN_REVIEW",
            required = true,
            allowableValues = {"NEW", "PENDING_REVIEW", "IN_REVIEW", "REQUIRES_INFORMATION", 
                              "IN_ASSESSMENT", "APPROVED", "REJECTED", "COMPLETED", "ARCHIVED"})
    private WorkflowStatus status;
}

