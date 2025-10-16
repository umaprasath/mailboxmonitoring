package com.pharmacovigilance.mailworkflow.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Data
@Schema(description = "Request object for assigning a workflow item to a user")
public class AssignmentRequest {
    
    @Schema(description = "Email or identifier of the user to assign the workflow item to", 
            example = "john.doe@example.com",
            required = true)
    private String assignedTo;
}

