package com.pharmacovigilance.mailworkflow.service;

import com.pharmacovigilance.mailworkflow.model.CaseType;
import com.pharmacovigilance.mailworkflow.model.EmailMessage;
import com.pharmacovigilance.mailworkflow.model.Priority;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

@Service
@Slf4j
public class EmailParsingService {

    // Keywords for adverse events
    private static final Set<String> ADVERSE_EVENT_KEYWORDS = Set.of(
        "adverse event", "side effect", "reaction", "symptom", "toxicity",
        "allergy", "anaphylaxis", "rash", "nausea", "vomiting", "headache",
        "dizziness", "fever", "pain", "swelling", "bleeding", "seizure",
        "death", "hospitalization", "emergency", "serious"
    );

    // Keywords for product quality issues
    private static final Set<String> PRODUCT_QUALITY_KEYWORDS = Set.of(
        "defect", "contamination", "packaging", "damaged", "broken",
        "expired", "discoloration", "foreign material", "recall"
    );

    // Keywords for medication errors
    private static final Set<String> MEDICATION_ERROR_KEYWORDS = Set.of(
        "wrong dose", "overdose", "incorrect", "mistake", "error",
        "wrong medication", "administration error", "dispensing error"
    );

    // Keywords for lack of efficacy
    private static final Set<String> EFFICACY_KEYWORDS = Set.of(
        "not working", "ineffective", "no improvement", "lack of efficacy",
        "treatment failure", "no effect", "didn't work"
    );

    // Critical keywords that require immediate attention
    private static final Set<String> CRITICAL_KEYWORDS = Set.of(
        "death", "died", "fatal", "life-threatening", "hospitalization",
        "emergency room", "icu", "intensive care", "urgent", "critical"
    );

    // Reporter types
    private static final Map<String, String> REPORTER_TYPE_KEYWORDS = Map.of(
        "physician", "Healthcare Professional",
        "doctor", "Healthcare Professional",
        "nurse", "Healthcare Professional",
        "pharmacist", "Healthcare Professional",
        "patient", "Consumer",
        "consumer", "Consumer",
        "lawyer", "Legal Representative",
        "attorney", "Legal Representative"
    );

    public ParsedEmailData parseEmail(EmailMessage email) {
        log.info("Parsing email: {}", email.getSubject());
        
        String content = email.getPlainTextContent() != null ? 
            email.getPlainTextContent() : email.getContent();
        
        ParsedEmailData data = new ParsedEmailData();
        
        // Determine case type
        data.setCaseType(determineCaseType(email.getSubject(), content));
        
        // Determine priority
        data.setPriority(determinePriority(email.getSubject(), content));
        
        // Extract patient identifier
        data.setPatientIdentifier(extractPatientIdentifier(content));
        
        // Extract adverse event description
        data.setAdverseEvent(extractAdverseEvent(content));
        
        // Extract suspected product
        data.setSuspectedProduct(extractSuspectedProduct(content));
        
        // Extract reporter type
        data.setReporterType(extractReporterType(content, email.getFromAddress()));
        
        // Extract medical history
        data.setMedicalHistory(extractMedicalHistory(content));
        
        // Extract keywords
        data.setExtractedKeywords(extractKeywords(email.getSubject(), content));
        
        log.info("Parsed email data - Case Type: {}, Priority: {}", 
            data.getCaseType(), data.getPriority());
        
        return data;
    }

    private CaseType determineCaseType(String subject, String content) {
        String combinedText = (subject + " " + content).toLowerCase();
        
        // Check for medication error
        if (containsAnyKeyword(combinedText, MEDICATION_ERROR_KEYWORDS)) {
            return CaseType.MEDICATION_ERROR;
        }
        
        // Check for product quality issues
        if (containsAnyKeyword(combinedText, PRODUCT_QUALITY_KEYWORDS)) {
            return CaseType.PRODUCT_QUALITY;
        }
        
        // Check for lack of efficacy
        if (containsAnyKeyword(combinedText, EFFICACY_KEYWORDS)) {
            return CaseType.LACK_OF_EFFICACY;
        }
        
        // Check for overdose
        if (combinedText.contains("overdose") || combinedText.contains("too much")) {
            return CaseType.OVERDOSE;
        }
        
        // Check for pregnancy exposure
        if (combinedText.contains("pregnancy") || combinedText.contains("pregnant")) {
            return CaseType.PREGNANCY_EXPOSURE;
        }
        
        // Check for adverse event (most common)
        if (containsAnyKeyword(combinedText, ADVERSE_EVENT_KEYWORDS)) {
            return CaseType.ADVERSE_EVENT;
        }
        
        // Default to OTHER
        return CaseType.OTHER;
    }

    private Priority determinePriority(String subject, String content) {
        String combinedText = (subject + " " + content).toLowerCase();
        
        // Check for critical keywords
        if (containsAnyKeyword(combinedText, CRITICAL_KEYWORDS)) {
            return Priority.CRITICAL;
        }
        
        // Check for serious adverse events
        if (combinedText.contains("serious") || combinedText.contains("severe")) {
            return Priority.HIGH;
        }
        
        // Check for expedited reporting indicators
        if (combinedText.contains("expedited") || combinedText.contains("urgent")) {
            return Priority.HIGH;
        }
        
        // Check for mild events
        if (combinedText.contains("mild") || combinedText.contains("minor")) {
            return Priority.LOW;
        }
        
        // Default to medium
        return Priority.MEDIUM;
    }

    private String extractPatientIdentifier(String content) {
        // Look for common patient identifier patterns
        List<Pattern> patterns = Arrays.asList(
            Pattern.compile("patient\\s*(?:id|identifier|#)?\\s*:?\\s*([A-Z0-9-]+)", Pattern.CASE_INSENSITIVE),
            Pattern.compile("subject\\s*(?:id)?\\s*:?\\s*([A-Z0-9-]+)", Pattern.CASE_INSENSITIVE),
            Pattern.compile("case\\s*(?:id|number)?\\s*:?\\s*([A-Z0-9-]+)", Pattern.CASE_INSENSITIVE),
            Pattern.compile("patient\\s+initials?\\s*:?\\s*([A-Z]{2,4})", Pattern.CASE_INSENSITIVE)
        );
        
        for (Pattern pattern : patterns) {
            Matcher matcher = pattern.matcher(content);
            if (matcher.find()) {
                return matcher.group(1).trim();
            }
        }
        
        return null;
    }

    private String extractAdverseEvent(String content) {
        // Look for adverse event descriptions
        List<Pattern> patterns = Arrays.asList(
            Pattern.compile("adverse\\s+event\\s*:?\\s*(.{10,200})", Pattern.CASE_INSENSITIVE),
            Pattern.compile("reaction\\s*:?\\s*(.{10,200})", Pattern.CASE_INSENSITIVE),
            Pattern.compile("symptoms?\\s*:?\\s*(.{10,200})", Pattern.CASE_INSENSITIVE),
            Pattern.compile("experienced\\s+(.{10,200})", Pattern.CASE_INSENSITIVE)
        );
        
        for (Pattern pattern : patterns) {
            Matcher matcher = pattern.matcher(content);
            if (matcher.find()) {
                String event = matcher.group(1).trim();
                // Extract until period, newline, or semicolon
                int endIdx = Math.min(
                    Math.min(
                        event.indexOf('.') > 0 ? event.indexOf('.') : event.length(),
                        event.indexOf('\n') > 0 ? event.indexOf('\n') : event.length()
                    ),
                    event.indexOf(';') > 0 ? event.indexOf(';') : event.length()
                );
                return event.substring(0, endIdx).trim();
            }
        }
        
        return null;
    }

    private String extractSuspectedProduct(String content) {
        // Look for product/medication names
        List<Pattern> patterns = Arrays.asList(
            Pattern.compile("product\\s*:?\\s*([A-Za-z0-9\\s-]+)", Pattern.CASE_INSENSITIVE),
            Pattern.compile("medication\\s*:?\\s*([A-Za-z0-9\\s-]+)", Pattern.CASE_INSENSITIVE),
            Pattern.compile("drug\\s*:?\\s*([A-Za-z0-9\\s-]+)", Pattern.CASE_INSENSITIVE),
            Pattern.compile("taking\\s+([A-Za-z0-9]+)", Pattern.CASE_INSENSITIVE),
            Pattern.compile("administered\\s+([A-Za-z0-9]+)", Pattern.CASE_INSENSITIVE)
        );
        
        for (Pattern pattern : patterns) {
            Matcher matcher = pattern.matcher(content);
            if (matcher.find()) {
                String product = matcher.group(1).trim();
                // Extract first word or two
                String[] words = product.split("\\s+");
                return words.length > 0 ? words[0] : product;
            }
        }
        
        return null;
    }

    private String extractReporterType(String content, String fromAddress) {
        String lowerContent = content.toLowerCase();
        
        for (Map.Entry<String, String> entry : REPORTER_TYPE_KEYWORDS.entrySet()) {
            if (lowerContent.contains(entry.getKey())) {
                return entry.getValue();
            }
        }
        
        // Check email domain
        if (fromAddress != null) {
            if (fromAddress.contains("hospital") || fromAddress.contains("clinic") || 
                fromAddress.contains("medical")) {
                return "Healthcare Professional";
            }
        }
        
        return "Unknown";
    }

    private String extractMedicalHistory(String content) {
        // Look for medical history section
        List<Pattern> patterns = Arrays.asList(
            Pattern.compile("medical\\s+history\\s*:?\\s*(.{20,500})", Pattern.CASE_INSENSITIVE),
            Pattern.compile("past\\s+medical\\s+history\\s*:?\\s*(.{20,500})", Pattern.CASE_INSENSITIVE),
            Pattern.compile("relevant\\s+medical\\s+history\\s*:?\\s*(.{20,500})", Pattern.CASE_INSENSITIVE)
        );
        
        for (Pattern pattern : patterns) {
            Matcher matcher = pattern.matcher(content);
            if (matcher.find()) {
                String history = matcher.group(1).trim();
                // Extract reasonable portion
                return history.length() > 500 ? history.substring(0, 500) : history;
            }
        }
        
        return null;
    }

    private String extractKeywords(String subject, String content) {
        Set<String> foundKeywords = new HashSet<>();
        String combinedText = (subject + " " + content).toLowerCase();
        
        // Check all keyword sets
        for (String keyword : ADVERSE_EVENT_KEYWORDS) {
            if (combinedText.contains(keyword)) {
                foundKeywords.add(keyword);
            }
        }
        
        for (String keyword : PRODUCT_QUALITY_KEYWORDS) {
            if (combinedText.contains(keyword)) {
                foundKeywords.add(keyword);
            }
        }
        
        for (String keyword : MEDICATION_ERROR_KEYWORDS) {
            if (combinedText.contains(keyword)) {
                foundKeywords.add(keyword);
            }
        }
        
        for (String keyword : CRITICAL_KEYWORDS) {
            if (combinedText.contains(keyword)) {
                foundKeywords.add(keyword);
            }
        }
        
        return String.join(", ", foundKeywords);
    }

    private boolean containsAnyKeyword(String text, Set<String> keywords) {
        for (String keyword : keywords) {
            if (text.contains(keyword)) {
                return true;
            }
        }
        return false;
    }

    public static class ParsedEmailData {
        private CaseType caseType;
        private Priority priority;
        private String patientIdentifier;
        private String adverseEvent;
        private String suspectedProduct;
        private String reporterType;
        private String medicalHistory;
        private String extractedKeywords;

        public CaseType getCaseType() {
            return caseType;
        }

        public void setCaseType(CaseType caseType) {
            this.caseType = caseType;
        }

        public Priority getPriority() {
            return priority;
        }

        public void setPriority(Priority priority) {
            this.priority = priority;
        }

        public String getPatientIdentifier() {
            return patientIdentifier;
        }

        public void setPatientIdentifier(String patientIdentifier) {
            this.patientIdentifier = patientIdentifier;
        }

        public String getAdverseEvent() {
            return adverseEvent;
        }

        public void setAdverseEvent(String adverseEvent) {
            this.adverseEvent = adverseEvent;
        }

        public String getSuspectedProduct() {
            return suspectedProduct;
        }

        public void setSuspectedProduct(String suspectedProduct) {
            this.suspectedProduct = suspectedProduct;
        }

        public String getReporterType() {
            return reporterType;
        }

        public void setReporterType(String reporterType) {
            this.reporterType = reporterType;
        }

        public String getMedicalHistory() {
            return medicalHistory;
        }

        public void setMedicalHistory(String medicalHistory) {
            this.medicalHistory = medicalHistory;
        }

        public String getExtractedKeywords() {
            return extractedKeywords;
        }

        public void setExtractedKeywords(String extractedKeywords) {
            this.extractedKeywords = extractedKeywords;
        }
    }
}

