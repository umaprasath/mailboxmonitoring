package com.pharmacovigilance.mailworkflow.controller;

import com.pharmacovigilance.mailworkflow.dto.AssignmentRequest;
import com.pharmacovigilance.mailworkflow.dto.NotesRequest;
import com.pharmacovigilance.mailworkflow.dto.StatusUpdateRequest;
import com.pharmacovigilance.mailworkflow.model.WorkflowItem;
import com.pharmacovigilance.mailworkflow.model.WorkflowStatus;
import com.pharmacovigilance.mailworkflow.service.WorkflowItemService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;

@Tag(name = "Workflow Management", description = "APIs for managing pharmacovigilance workflow items")
@RestController
@RequestMapping("/api/workflow")
@RequiredArgsConstructor
@Slf4j
@CrossOrigin(origins = "*")
public class WorkflowItemController {

    private final WorkflowItemService workflowItemService;

    @Operation(summary = "Get all workflow items", description = "Retrieves all pharmacovigilance workflow items from the system")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Successfully retrieved all workflow items")
    })
    @GetMapping
    public ResponseEntity<List<WorkflowItem>> getAllWorkflowItems() {
        log.info("GET /api/workflow - Getting all workflow items");
        List<WorkflowItem> items = workflowItemService.getAllWorkflowItems();
        return ResponseEntity.ok(items);
    }

    @Operation(summary = "Get workflow item by ID", description = "Retrieves a specific workflow item by its unique identifier")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Workflow item found"),
        @ApiResponse(responseCode = "404", description = "Workflow item not found")
    })
    @GetMapping("/{id}")
    public ResponseEntity<WorkflowItem> getWorkflowItemById(
            @Parameter(description = "Workflow item ID", required = true) @PathVariable Long id) {
        log.info("GET /api/workflow/{} - Getting workflow item by ID", id);
        Optional<WorkflowItem> item = workflowItemService.getWorkflowItemById(id);
        return item.map(ResponseEntity::ok)
                   .orElse(ResponseEntity.notFound().build());
    }

    @Operation(summary = "Get workflow items by status", description = "Retrieves all workflow items with a specific status")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Successfully retrieved workflow items")
    })
    @GetMapping("/status/{status}")
    public ResponseEntity<List<WorkflowItem>> getWorkflowItemsByStatus(
            @Parameter(description = "Workflow status", required = true) @PathVariable WorkflowStatus status) {
        log.info("GET /api/workflow/status/{} - Getting workflow items by status", status);
        List<WorkflowItem> items = workflowItemService.getWorkflowItemsByStatus(status);
        return ResponseEntity.ok(items);
    }

    @Operation(summary = "Get workflow items by assigned user", description = "Retrieves all workflow items assigned to a specific user")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Successfully retrieved assigned workflow items")
    })
    @GetMapping("/assigned/{assignedTo}")
    public ResponseEntity<List<WorkflowItem>> getWorkflowItemsByAssignedTo(
            @Parameter(description = "User email or identifier", required = true) @PathVariable String assignedTo) {
        log.info("GET /api/workflow/assigned/{} - Getting workflow items by assigned user", assignedTo);
        List<WorkflowItem> items = workflowItemService.getWorkflowItemsByAssignedTo(assignedTo);
        return ResponseEntity.ok(items);
    }

    @Operation(summary = "Get critical workflow items", description = "Retrieves all workflow items marked as CRITICAL priority")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Successfully retrieved critical workflow items")
    })
    @GetMapping("/critical")
    public ResponseEntity<List<WorkflowItem>> getCriticalWorkflowItems() {
        log.info("GET /api/workflow/critical - Getting critical workflow items");
        List<WorkflowItem> items = workflowItemService.getCriticalWorkflowItems();
        return ResponseEntity.ok(items);
    }

    @Operation(summary = "Update workflow item status", description = "Updates the status of a workflow item (e.g., NEW, IN_REVIEW, COMPLETED)")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Status updated successfully"),
        @ApiResponse(responseCode = "404", description = "Workflow item not found")
    })
    @PutMapping("/{id}/status")
    public ResponseEntity<WorkflowItem> updateWorkflowItemStatus(
            @Parameter(description = "Workflow item ID", required = true) @PathVariable Long id,
            @RequestBody StatusUpdateRequest request) {
        log.info("PUT /api/workflow/{}/status - Updating status to {}", id, request.getStatus());
        try {
            WorkflowItem updated = workflowItemService.updateWorkflowItemStatus(id, request.getStatus());
            return ResponseEntity.ok(updated);
        } catch (RuntimeException e) {
            log.error("Error updating workflow item status", e);
            return ResponseEntity.notFound().build();
        }
    }

    @Operation(summary = "Assign workflow item", description = "Assigns a workflow item to a specific user or reviewer")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Assignment successful"),
        @ApiResponse(responseCode = "404", description = "Workflow item not found")
    })
    @PutMapping("/{id}/assign")
    public ResponseEntity<WorkflowItem> assignWorkflowItem(
            @Parameter(description = "Workflow item ID", required = true) @PathVariable Long id,
            @RequestBody AssignmentRequest request) {
        log.info("PUT /api/workflow/{}/assign - Assigning to {}", id, request.getAssignedTo());
        try {
            WorkflowItem updated = workflowItemService.assignWorkflowItem(id, request.getAssignedTo());
            return ResponseEntity.ok(updated);
        } catch (RuntimeException e) {
            log.error("Error assigning workflow item", e);
            return ResponseEntity.notFound().build();
        }
    }

    @Operation(summary = "Add processing notes", description = "Adds timestamped processing notes to a workflow item")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Notes added successfully"),
        @ApiResponse(responseCode = "404", description = "Workflow item not found")
    })
    @PostMapping("/{id}/notes")
    public ResponseEntity<WorkflowItem> addProcessingNotes(
            @Parameter(description = "Workflow item ID", required = true) @PathVariable Long id,
            @RequestBody NotesRequest request) {
        log.info("POST /api/workflow/{}/notes - Adding processing notes", id);
        try {
            WorkflowItem updated = workflowItemService.addProcessingNotes(id, request.getNotes());
            return ResponseEntity.ok(updated);
        } catch (RuntimeException e) {
            log.error("Error adding processing notes", e);
            return ResponseEntity.notFound().build();
        }
    }

    @Operation(summary = "Delete workflow item", description = "Permanently deletes a workflow item from the system")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "204", description = "Workflow item deleted successfully"),
        @ApiResponse(responseCode = "500", description = "Error deleting workflow item")
    })
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteWorkflowItem(
            @Parameter(description = "Workflow item ID", required = true) @PathVariable Long id) {
        log.info("DELETE /api/workflow/{} - Deleting workflow item", id);
        try {
            workflowItemService.deleteWorkflowItem(id);
            return ResponseEntity.noContent().build();
        } catch (Exception e) {
            log.error("Error deleting workflow item", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }
}

