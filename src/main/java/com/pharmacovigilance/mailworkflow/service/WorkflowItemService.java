package com.pharmacovigilance.mailworkflow.service;

import com.pharmacovigilance.mailworkflow.model.EmailMessage;
import com.pharmacovigilance.mailworkflow.model.WorkflowItem;
import com.pharmacovigilance.mailworkflow.model.WorkflowStatus;
import com.pharmacovigilance.mailworkflow.repository.WorkflowItemRepository;
import com.pharmacovigilance.mailworkflow.service.EmailParsingService.ParsedEmailData;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Service
@Slf4j
@RequiredArgsConstructor
public class WorkflowItemService {

    private final WorkflowItemRepository workflowItemRepository;
    private final EmailParsingService emailParsingService;

    @Transactional
    public WorkflowItem createWorkflowItemFromEmail(EmailMessage email) {
        log.info("Creating workflow item from email: {}", email.getMessageId());
        
        // Check if workflow item already exists for this email
        if (workflowItemRepository.existsByEmailMessageId(email.getMessageId())) {
            log.warn("Workflow item already exists for email: {}", email.getMessageId());
            return workflowItemRepository.findByEmailMessageId(email.getMessageId()).orElse(null);
        }
        
        // Parse email to extract relevant information
        ParsedEmailData parsedData = emailParsingService.parseEmail(email);
        
        // Extract sender name from email
        String senderName = extractSenderName(email.getFromAddress());
        
        // Create workflow item
        WorkflowItem workflowItem = WorkflowItem.builder()
                .emailMessageId(email.getMessageId())
                .subject(email.getSubject())
                .senderEmail(email.getFromAddress())
                .senderName(senderName)
                .emailBody(email.getContent())
                .plainTextBody(email.getPlainTextContent())
                .status(WorkflowStatus.NEW)
                .priority(parsedData.getPriority())
                .caseType(parsedData.getCaseType())
                .patientIdentifier(parsedData.getPatientIdentifier())
                .adverseEvent(parsedData.getAdverseEvent())
                .suspectedProduct(parsedData.getSuspectedProduct())
                .reporterType(parsedData.getReporterType())
                .medicalHistory(parsedData.getMedicalHistory())
                .extractedKeywords(parsedData.getExtractedKeywords())
                .emailReceivedDate(email.getReceivedDate())
                .attachmentInfo(email.getAttachments())
                .build();
        
        WorkflowItem saved = workflowItemRepository.save(workflowItem);
        log.info("Created workflow item with ID: {} for email: {}", saved.getId(), email.getMessageId());
        
        return saved;
    }

    public List<WorkflowItem> getAllWorkflowItems() {
        return workflowItemRepository.findAll();
    }

    public Optional<WorkflowItem> getWorkflowItemById(Long id) {
        return workflowItemRepository.findById(id);
    }

    public List<WorkflowItem> getWorkflowItemsByStatus(WorkflowStatus status) {
        return workflowItemRepository.findByStatus(status);
    }

    public List<WorkflowItem> getWorkflowItemsByAssignedTo(String assignedTo) {
        return workflowItemRepository.findByAssignedTo(assignedTo);
    }

    public List<WorkflowItem> getCriticalWorkflowItems() {
        return workflowItemRepository.findCriticalItemsByStatus(WorkflowStatus.NEW);
    }

    @Transactional
    public WorkflowItem updateWorkflowItemStatus(Long id, WorkflowStatus newStatus) {
        Optional<WorkflowItem> optionalItem = workflowItemRepository.findById(id);
        
        if (optionalItem.isEmpty()) {
            throw new RuntimeException("Workflow item not found with id: " + id);
        }
        
        WorkflowItem item = optionalItem.get();
        item.setStatus(newStatus);
        
        if (newStatus == WorkflowStatus.COMPLETED || newStatus == WorkflowStatus.ARCHIVED) {
            item.setProcessedAt(LocalDateTime.now());
        }
        
        return workflowItemRepository.save(item);
    }

    @Transactional
    public WorkflowItem assignWorkflowItem(Long id, String assignedTo) {
        Optional<WorkflowItem> optionalItem = workflowItemRepository.findById(id);
        
        if (optionalItem.isEmpty()) {
            throw new RuntimeException("Workflow item not found with id: " + id);
        }
        
        WorkflowItem item = optionalItem.get();
        item.setAssignedTo(assignedTo);
        
        // Automatically move to IN_REVIEW status when assigned
        if (item.getStatus() == WorkflowStatus.NEW) {
            item.setStatus(WorkflowStatus.IN_REVIEW);
        }
        
        return workflowItemRepository.save(item);
    }

    @Transactional
    public WorkflowItem addProcessingNotes(Long id, String notes) {
        Optional<WorkflowItem> optionalItem = workflowItemRepository.findById(id);
        
        if (optionalItem.isEmpty()) {
            throw new RuntimeException("Workflow item not found with id: " + id);
        }
        
        WorkflowItem item = optionalItem.get();
        
        String existingNotes = item.getProcessingNotes();
        String timestamp = LocalDateTime.now().toString();
        String newNote = "[" + timestamp + "] " + notes;
        
        if (existingNotes != null && !existingNotes.isEmpty()) {
            item.setProcessingNotes(existingNotes + "\n" + newNote);
        } else {
            item.setProcessingNotes(newNote);
        }
        
        return workflowItemRepository.save(item);
    }

    @Transactional
    public void deleteWorkflowItem(Long id) {
        workflowItemRepository.deleteById(id);
        log.info("Deleted workflow item with ID: {}", id);
    }

    private String extractSenderName(String email) {
        if (email == null) {
            return "Unknown";
        }
        
        // Try to extract name if format is "Name <email@domain.com>"
        if (email.contains("<")) {
            return email.substring(0, email.indexOf("<")).trim();
        }
        
        // Otherwise return the part before @
        if (email.contains("@")) {
            return email.substring(0, email.indexOf("@"));
        }
        
        return email;
    }
}

