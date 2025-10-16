package com.pharmacovigilance.mailworkflow.repository;

import com.pharmacovigilance.mailworkflow.model.WorkflowItem;
import com.pharmacovigilance.mailworkflow.model.WorkflowStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface WorkflowItemRepository extends JpaRepository<WorkflowItem, Long> {

    Optional<WorkflowItem> findByEmailMessageId(String emailMessageId);

    List<WorkflowItem> findByStatus(WorkflowStatus status);

    List<WorkflowItem> findByAssignedTo(String assignedTo);

    List<WorkflowItem> findBySenderEmail(String senderEmail);

    @Query("SELECT w FROM WorkflowItem w WHERE w.status = :status AND w.priority = com.pharmacovigilance.mailworkflow.model.Priority.CRITICAL")
    List<WorkflowItem> findCriticalItemsByStatus(@Param("status") WorkflowStatus status);

    @Query("SELECT w FROM WorkflowItem w WHERE w.createdAt >= :startDate AND w.createdAt <= :endDate")
    List<WorkflowItem> findByDateRange(@Param("startDate") LocalDateTime startDate, @Param("endDate") LocalDateTime endDate);

    @Query("SELECT w FROM WorkflowItem w WHERE w.caseType = :caseType")
    List<WorkflowItem> findByCaseType(@Param("caseType") com.pharmacovigilance.mailworkflow.model.CaseType caseType);

    boolean existsByEmailMessageId(String emailMessageId);
}

