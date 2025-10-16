package com.pharmacovigilance.mailworkflow.model;

public enum WorkflowStatus {
    NEW,
    PENDING_REVIEW,
    IN_REVIEW,
    REQUIRES_INFORMATION,
    IN_ASSESSMENT,
    APPROVED,
    REJECTED,
    COMPLETED,
    ARCHIVED
}

