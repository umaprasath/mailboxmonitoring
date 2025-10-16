package com.pharmacovigilance.mailworkflow.repository;

import com.pharmacovigilance.mailworkflow.model.EmailMessage;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface EmailMessageRepository extends JpaRepository<EmailMessage, Long> {

    Optional<EmailMessage> findByMessageId(String messageId);

    List<EmailMessage> findByProcessed(Boolean processed);

    boolean existsByMessageId(String messageId);
}

