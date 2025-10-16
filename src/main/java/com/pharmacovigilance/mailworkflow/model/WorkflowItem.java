package com.pharmacovigilance.mailworkflow.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Entity
@Table(name = "workflow_items")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class WorkflowItem {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true)
    private String emailMessageId;

    @Column(nullable = false)
    private String subject;

    @Column(nullable = false)
    private String senderEmail;

    private String senderName;

    @Column(columnDefinition = "TEXT")
    private String emailBody;

    @Column(columnDefinition = "TEXT")
    private String plainTextBody;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private WorkflowStatus status;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private Priority priority;

    @Enumerated(EnumType.STRING)
    private CaseType caseType;

    // Pharmacovigilance specific fields
    private String patientIdentifier;
    private String adverseEvent;
    private String suspectedProduct;
    private String reporterType;
    
    @Column(columnDefinition = "TEXT")
    private String medicalHistory;

    @Column(columnDefinition = "TEXT")
    private String extractedKeywords;

    @Column(nullable = false)
    private LocalDateTime emailReceivedDate;

    @Column(nullable = false)
    private LocalDateTime createdAt;

    private LocalDateTime processedAt;

    private LocalDateTime lastUpdatedAt;

    @Column(columnDefinition = "TEXT")
    private String processingNotes;

    private String assignedTo;

    @Column(columnDefinition = "TEXT")
    private String attachmentInfo;

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
        lastUpdatedAt = LocalDateTime.now();
        if (status == null) {
            status = WorkflowStatus.NEW;
        }
        if (priority == null) {
            priority = Priority.MEDIUM;
        }
    }

    @PreUpdate
    protected void onUpdate() {
        lastUpdatedAt = LocalDateTime.now();
    }
}

