package com.pharmacovigilance.mailworkflow.service;

import com.pharmacovigilance.mailworkflow.config.EmailConfig;
import com.pharmacovigilance.mailworkflow.model.EmailMessage;
import com.pharmacovigilance.mailworkflow.repository.EmailMessageRepository;
import jakarta.mail.*;
import jakarta.mail.internet.InternetAddress;
import jakarta.mail.internet.MimeMultipart;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.jsoup.Jsoup;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

@Service
@Slf4j
@RequiredArgsConstructor
public class EmailMonitoringService {

    private final EmailConfig emailConfig;
    private final EmailMessageRepository emailMessageRepository;
    private final EmailParsingService emailParsingService;
    private final WorkflowItemService workflowItemService;

    @Scheduled(fixedDelayString = "${email.poll.interval:60000}")
    public void monitorEmailBox() {
        log.info("Starting email monitoring cycle...");
        
        try {
            List<EmailMessage> newEmails = fetchNewEmails();
            log.info("Found {} new emails", newEmails.size());
            
            for (EmailMessage email : newEmails) {
                try {
                    processEmail(email);
                } catch (Exception e) {
                    log.error("Error processing email: {}", email.getMessageId(), e);
                    email.setErrorMessage(e.getMessage());
                    emailMessageRepository.save(email);
                }
            }
            
            log.info("Email monitoring cycle completed");
        } catch (Exception e) {
            log.error("Error during email monitoring", e);
        }
    }

    private List<EmailMessage> fetchNewEmails() throws MessagingException, IOException {
        List<EmailMessage> newEmails = new ArrayList<>();
        
        Session session = Session.getInstance(emailConfig.emailProperties());
        Store store = null;
        Folder folder = null;
        
        try {
            store = session.getStore(emailConfig.getProtocol());
            store.connect(emailConfig.getHost(), emailConfig.getUsername(), emailConfig.getPassword());
            
            folder = store.getFolder(emailConfig.getFolder());
            folder.open(Folder.READ_ONLY);
            
            int messageCount = folder.getMessageCount();
            log.info("Total messages in folder: {}", messageCount);
            
            // Get only the LATEST 20 messages to check for unread
            int latestToCheck = 20;
            int startIndex = Math.max(1, messageCount - latestToCheck + 1);
            Message[] recentMessages = folder.getMessages(startIndex, messageCount);
            
            log.info("Checking latest {} messages (from {} to {}) for UNREAD emails", 
                recentMessages.length, startIndex, messageCount);
            
            // Filter for unread messages from the latest batch
            List<Message> unreadMessages = new ArrayList<>();
            for (Message msg : recentMessages) {
                if (!msg.isSet(Flags.Flag.SEEN)) {
                    unreadMessages.add(msg);
                }
            }
            
            Message[] messages = unreadMessages.toArray(new Message[0]);
            log.info("Found {} UNREAD emails in the latest {} messages", messages.length, latestToCheck);
            
            int checkedCount = 0;
            int newCount = 0;
            int alreadyProcessedCount = 0;
            
            // Process the unread emails
            for (Message message : messages) {
                checkedCount++;
                String messageId = extractMessageId(message);
                
                if (messageId != null && !emailMessageRepository.existsByMessageId(messageId)) {
                    EmailMessage emailMessage = convertToEmailMessage(message);
                    newEmails.add(emailMessage);
                    newCount++;
                    log.info("📨 Found NEW unread email #{}: {}", newCount, emailMessage.getSubject());
                } else {
                    alreadyProcessedCount++;
                }
            }
            
            log.info("Email scan complete - Checked: {}, New: {}, Already processed: {}", 
                checkedCount, newCount, alreadyProcessedCount);
            
        } finally {
            if (folder != null && folder.isOpen()) {
                folder.close(false);
            }
            if (store != null && store.isConnected()) {
                store.close();
            }
        }
        
        return newEmails;
    }

    private EmailMessage convertToEmailMessage(Message message) throws MessagingException, IOException {
        String messageId = extractMessageId(message);
        String subject = message.getSubject();
        String fromAddress = extractFromAddress(message);
        String content = extractContent(message);
        String plainText = convertHtmlToPlainText(content);
        Date receivedDate = message.getReceivedDate();
        
        List<String> toAddresses = extractToAddresses(message);
        List<String> ccAddresses = extractCcAddresses(message);
        
        AttachmentInfo attachmentInfo = extractAttachments(message);
        
        return EmailMessage.builder()
                .messageId(messageId)
                .subject(subject)
                .fromAddress(fromAddress)
                .toAddresses(String.join(", ", toAddresses))
                .ccAddresses(String.join(", ", ccAddresses))
                .content(content)
                .plainTextContent(plainText)
                .receivedDate(receivedDate != null ? 
                    LocalDateTime.ofInstant(receivedDate.toInstant(), ZoneId.systemDefault()) : 
                    LocalDateTime.now())
                .processed(false)
                .attachments(attachmentInfo.getFileNames())
                .attachmentCount(attachmentInfo.getCount())
                .build();
    }

    private String extractMessageId(Message message) throws MessagingException {
        String[] headers = message.getHeader("Message-ID");
        if (headers != null && headers.length > 0) {
            return headers[0];
        }
        // Fallback: generate a pseudo message ID
        return "generated-" + System.currentTimeMillis() + "-" + message.getSubject().hashCode();
    }

    private String extractFromAddress(Message message) throws MessagingException {
        Address[] froms = message.getFrom();
        if (froms != null && froms.length > 0) {
            return ((InternetAddress) froms[0]).getAddress();
        }
        return "unknown";
    }

    private List<String> extractToAddresses(Message message) throws MessagingException {
        List<String> addresses = new ArrayList<>();
        Address[] recipients = message.getRecipients(Message.RecipientType.TO);
        if (recipients != null) {
            for (Address address : recipients) {
                addresses.add(((InternetAddress) address).getAddress());
            }
        }
        return addresses;
    }

    private List<String> extractCcAddresses(Message message) throws MessagingException {
        List<String> addresses = new ArrayList<>();
        Address[] recipients = message.getRecipients(Message.RecipientType.CC);
        if (recipients != null) {
            for (Address address : recipients) {
                addresses.add(((InternetAddress) address).getAddress());
            }
        }
        return addresses;
    }

    private String extractContent(Message message) throws MessagingException, IOException {
        Object content = message.getContent();
        
        if (content instanceof String) {
            return (String) content;
        } else if (content instanceof MimeMultipart) {
            return extractMultipartContent((MimeMultipart) content);
        }
        
        return "";
    }

    private String extractMultipartContent(MimeMultipart multipart) throws MessagingException, IOException {
        StringBuilder result = new StringBuilder();
        
        for (int i = 0; i < multipart.getCount(); i++) {
            BodyPart bodyPart = multipart.getBodyPart(i);
            
            if (bodyPart.isMimeType("text/plain")) {
                result.append(bodyPart.getContent().toString());
            } else if (bodyPart.isMimeType("text/html")) {
                result.append(bodyPart.getContent().toString());
            } else if (bodyPart.getContent() instanceof MimeMultipart) {
                result.append(extractMultipartContent((MimeMultipart) bodyPart.getContent()));
            }
        }
        
        return result.toString();
    }

    private AttachmentInfo extractAttachments(Message message) throws MessagingException, IOException {
        List<String> fileNames = new ArrayList<>();
        
        Object content = message.getContent();
        if (content instanceof MimeMultipart) {
            MimeMultipart multipart = (MimeMultipart) content;
            
            for (int i = 0; i < multipart.getCount(); i++) {
                BodyPart bodyPart = multipart.getBodyPart(i);
                
                if (Part.ATTACHMENT.equalsIgnoreCase(bodyPart.getDisposition())) {
                    String fileName = bodyPart.getFileName();
                    if (fileName != null) {
                        fileNames.add(fileName);
                    }
                }
            }
        }
        
        return new AttachmentInfo(fileNames.size(), String.join(", ", fileNames));
    }

    private String convertHtmlToPlainText(String html) {
        if (html == null || html.isEmpty()) {
            return "";
        }
        
        // Remove HTML tags and get plain text
        return Jsoup.parse(html).text();
    }

    private void processEmail(EmailMessage email) {
        log.info("=================================================================");
        log.info("📧 PROCESSING NEW EMAIL");
        log.info("=================================================================");
        log.info("Subject: {}", email.getSubject());
        log.info("From: {}", email.getFromAddress());
        log.info("To: {}", email.getToAddresses());
        log.info("Received Date: {}", email.getReceivedDate());
        log.info("Attachments: {} file(s)", email.getAttachmentCount());
        log.info("-----------------------------------------------------------------");
        log.info("Plain Text Content:");
        log.info("{}", email.getPlainTextContent() != null && email.getPlainTextContent().length() > 500 
            ? email.getPlainTextContent().substring(0, 500) + "..." 
            : email.getPlainTextContent());
        log.info("=================================================================");
        
        // Save email
        EmailMessage savedEmail = emailMessageRepository.save(email);
        
        // Parse and create workflow item
        workflowItemService.createWorkflowItemFromEmail(savedEmail);
        
        // Mark as processed
        savedEmail.setProcessed(true);
        savedEmail.setProcessedDate(LocalDateTime.now());
        emailMessageRepository.save(savedEmail);
        
        log.info("✅ Successfully processed email: {}", email.getSubject());
        log.info("=================================================================");
    }

    private static class AttachmentInfo {
        private final int count;
        private final String fileNames;

        public AttachmentInfo(int count, String fileNames) {
            this.count = count;
            this.fileNames = fileNames;
        }

        public int getCount() {
            return count;
        }

        public String getFileNames() {
            return fileNames;
        }
    }
}

