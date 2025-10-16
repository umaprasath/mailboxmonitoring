package com.pharmacovigilance.mailworkflow.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Data
@Schema(description = "Request object for adding processing notes to a workflow item")
public class NotesRequest {
    
    @Schema(description = "Processing notes to add (will be timestamped automatically)", 
            example = "Additional patient information received - need to verify consent forms",
            required = true)
    private String notes;
}

