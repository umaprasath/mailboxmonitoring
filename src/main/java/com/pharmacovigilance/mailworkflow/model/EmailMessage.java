package com.pharmacovigilance.mailworkflow.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Entity
@Table(name = "email_messages")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class EmailMessage {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true)
    private String messageId;

    @Column(nullable = false)
    private String subject;

    @Column(nullable = false)
    private String fromAddress;

    @Column(columnDefinition = "TEXT")
    private String toAddresses;

    @Column(columnDefinition = "TEXT")
    private String ccAddresses;

    @Column(columnDefinition = "TEXT")
    private String content;

    @Column(columnDefinition = "TEXT")
    private String plainTextContent;

    private LocalDateTime receivedDate;

    private LocalDateTime processedDate;

    @Column(nullable = false)
    private Boolean processed;

    @Column(columnDefinition = "TEXT")
    private String attachments;

    private Integer attachmentCount;

    @Column(columnDefinition = "TEXT")
    private String errorMessage;

    @PrePersist
    protected void onCreate() {
        if (processed == null) {
            processed = false;
        }
    }
}

