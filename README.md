# Mail Workflow System for Pharmacovigilance

A Spring Boot application that automatically monitors email inboxes and creates workflow items for pharmacovigilance case management. The system parses incoming emails to extract relevant information about adverse events, medication errors, product complaints, and other safety-related reports.

## Features

### Core Functionality
- **Automated Email Monitoring**: Polls email inbox at configurable intervals
- **Intelligent Email Parsing**: Extracts key information from emails including:
  - Patient identifiers
  - Adverse events descriptions
  - Suspected products/medications
  - Reporter type (Healthcare Professional, Consumer, etc.)
  - Medical history
  - Case type classification
  - Priority assessment

### Workflow Management
- **Automatic Workflow Item Creation**: Creates structured workflow items from emails
- **Priority Classification**: Automatically assigns priority levels (Low, Medium, High, Critical)
- **Case Type Detection**: Identifies case types:
  - Adverse Event
  - Product Complaint
  - Product Quality
  - Medication Error
  - Lack of Efficacy
  - Overdose
  - Misuse
  - Off-Label Use
  - Pregnancy Exposure
  - Other

### REST API
Complete REST API for workflow management including:
- Get all workflow items
- Get workflow items by status, assignee, or case type
- Update workflow status
- Assign workflow items to users
- Add processing notes
- Manual email monitoring trigger

## Technology Stack

- **Java 17**
- **Spring Boot 3.2.0**
- **Spring Data JPA**
- **Spring Integration Mail**
- **H2 Database** (development)
- **PostgreSQL** (production)
- **Jakarta Mail**
- **JSoup** (HTML parsing)
- **Lombok**

## Prerequisites

- Java 17 or higher
- Maven 3.6+
- Email account with IMAP access (Gmail, Outlook, etc.)
- (Optional) PostgreSQL for production deployment

## Setup Instructions

### 1. Clone the Repository

```bash
git clone <repository-url>
cd mail-workflow
```

### 2. Configure Email Settings

The application needs access to an email inbox. For Gmail:

1. Enable 2-Factor Authentication on your Google account
2. Generate an App Password:
   - Go to Google Account → Security → 2-Step Verification → App Passwords
   - Generate a new app password for "Mail"
   - Copy the 16-character password

3. Set environment variables or update `application.yml`:

```bash
export EMAIL_HOST=imap.gmail.com
export EMAIL_PORT=993
export EMAIL_USERNAME=your-email@gmail.com
export EMAIL_PASSWORD=your-16-char-app-password
```

Or copy `.env.example` to `.env` and fill in your credentials (not tracked by git).

### 3. Build the Application

```bash
mvn clean install
```

### 4. Run the Application

```bash
mvn spring-boot:run
```

Or run the JAR directly:

```bash
java -jar target/mail-workflow-1.0.0.jar
```

The application will start on `http://localhost:8080`

### 5. Access H2 Console (Development)

Visit `http://localhost:8080/h2-console`

- JDBC URL: `jdbc:h2:mem:mailworkflowdb`
- Username: `sa`
- Password: (leave empty)

## API Endpoints

### Workflow Items

#### Get All Workflow Items
```
GET /api/workflow
```

#### Get Workflow Item by ID
```
GET /api/workflow/{id}
```

#### Get Workflow Items by Status
```
GET /api/workflow/status/{status}
```
Status values: `NEW`, `PENDING_REVIEW`, `IN_REVIEW`, `REQUIRES_INFORMATION`, `IN_ASSESSMENT`, `APPROVED`, `REJECTED`, `COMPLETED`, `ARCHIVED`

#### Get Critical Workflow Items
```
GET /api/workflow/critical
```

#### Get Workflow Items by Assigned User
```
GET /api/workflow/assigned/{assignedTo}
```

#### Update Workflow Status
```
PUT /api/workflow/{id}/status
Content-Type: application/json

{
  "status": "IN_REVIEW"
}
```

#### Assign Workflow Item
```
PUT /api/workflow/{id}/assign
Content-Type: application/json

{
  "assignedTo": "john.doe@example.com"
}
```

#### Add Processing Notes
```
POST /api/workflow/{id}/notes
Content-Type: application/json

{
  "notes": "Additional investigation required"
}
```

#### Delete Workflow Item
```
DELETE /api/workflow/{id}
```

### Email Monitoring

#### Trigger Manual Email Check
```
POST /api/email-monitor/trigger
```

#### Get Monitoring Status
```
GET /api/email-monitor/status
```

## Configuration

### Email Polling Interval

By default, the application checks for new emails every 60 seconds. To change this:

```yaml
email:
  poll:
    interval: 300000  # 5 minutes (in milliseconds)
```

### Database Configuration

#### Development (H2)
The application uses H2 in-memory database by default. Data is lost when the application stops.

#### Production (PostgreSQL)
Set the following environment variables:

```bash
export DATABASE_URL=jdbc:postgresql://localhost:5432/mailworkflow
export DATABASE_USERNAME=postgres
export DATABASE_PASSWORD=your-password
```

Then run with the production profile:

```bash
java -jar target/mail-workflow-1.0.0.jar --spring.profiles.active=prod
```

## Email Parsing Logic

The application uses sophisticated pattern matching and keyword detection to:

1. **Classify Case Types**: Identifies the type of pharmacovigilance case based on keywords
2. **Assess Priority**: Determines urgency based on severity indicators
3. **Extract Patient Information**: Uses regex patterns to find patient identifiers
4. **Identify Adverse Events**: Locates descriptions of adverse reactions
5. **Find Suspected Products**: Extracts medication/product names
6. **Determine Reporter Type**: Classifies the reporter (HCP, consumer, etc.)

### Supported Email Formats

The parser works with both plain text and HTML emails and can handle:
- Structured reports with labeled fields
- Unstructured narrative descriptions
- Multi-part MIME messages
- Emails with attachments (metadata stored)

## Logging

Logs are written to:
- Console (during development)
- `logs/mail-workflow.log` file

Log level can be adjusted in `application.yml`:

```yaml
logging:
  level:
    com.pharmacovigilance.mailworkflow: DEBUG
```

## Testing

### Manual Testing with Postman

1. Import the API endpoints into Postman
2. Send test emails to your configured inbox
3. Trigger manual email check: `POST http://localhost:8080/api/email-monitor/trigger`
4. View created workflow items: `GET http://localhost:8080/api/workflow`

### Sample Email for Testing

Subject: `Adverse Event Report - Patient experiencing severe headache`

Body:
```
Patient ID: PT-12345
Product: Aspirin 500mg
Adverse Event: Severe headache and dizziness
Medical History: Hypertension, managed with medication
Reporter: Dr. John Smith, Physician
```

This email will be automatically classified as:
- Case Type: ADVERSE_EVENT
- Priority: HIGH (due to "severe" keyword)
- Status: NEW

## Architecture

```
┌─────────────────┐
│  Email Server   │
│   (IMAP/IMAPS)  │
└────────┬────────┘
         │
         ▼
┌─────────────────────────────┐
│  Email Monitoring Service   │
│  (Scheduled polling)        │
└────────┬────────────────────┘
         │
         ▼
┌─────────────────────────────┐
│  Email Parsing Service      │
│  (NLP & Pattern matching)   │
└────────┬────────────────────┘
         │
         ▼
┌─────────────────────────────┐
│  Workflow Item Service      │
│  (Business logic)           │
└────────┬────────────────────┘
         │
         ▼
┌─────────────────────────────┐
│  Database (H2/PostgreSQL)   │
└─────────────────────────────┘
         ▲
         │
┌─────────────────────────────┐
│  REST API Controllers       │
│  (HTTP endpoints)           │
└─────────────────────────────┘
```

## Data Model

### WorkflowItem
- Email metadata (subject, sender, received date)
- Pharmacovigilance specific fields (patient ID, adverse event, suspected product)
- Workflow tracking (status, priority, assigned to)
- Timestamps (created, processed, last updated)
- Processing notes

### EmailMessage
- Raw email storage
- Processing status
- Attachment information

## Production Deployment

### Docker Deployment

Create a `Dockerfile`:

```dockerfile
FROM openjdk:17-jdk-slim
WORKDIR /app
COPY target/mail-workflow-1.0.0.jar app.jar
EXPOSE 8080
ENTRYPOINT ["java", "-jar", "app.jar"]
```

Build and run:

```bash
docker build -t mail-workflow .
docker run -p 8080:8080 \
  -e EMAIL_HOST=imap.gmail.com \
  -e EMAIL_USERNAME=your-email@gmail.com \
  -e EMAIL_PASSWORD=your-app-password \
  mail-workflow
```

### Environment Variables for Production

Required:
- `EMAIL_HOST`: IMAP server hostname
- `EMAIL_PORT`: IMAP server port (typically 993 for IMAPS)
- `EMAIL_USERNAME`: Email account username
- `EMAIL_PASSWORD`: Email account password or app password
- `DATABASE_URL`: PostgreSQL connection string
- `DATABASE_USERNAME`: Database username
- `DATABASE_PASSWORD`: Database password

Optional:
- `EMAIL_PROTOCOL`: Protocol to use (default: imaps)
- `EMAIL_FOLDER`: Email folder to monitor (default: INBOX)
- `EMAIL_POLL_INTERVAL`: Polling interval in milliseconds (default: 60000)

## Security Considerations

1. **Email Credentials**: Never commit email credentials to version control
2. **Database Security**: Use strong passwords for production databases
3. **API Security**: Consider adding Spring Security for authentication/authorization
4. **HTTPS**: Use HTTPS in production environments
5. **Input Validation**: Email content is sanitized before processing

## Future Enhancements

- [ ] User authentication and authorization
- [ ] Email notification system
- [ ] Advanced NLP for better email parsing
- [ ] Integration with regulatory reporting systems (FDA MedWatch, EudraVigilance)
- [ ] Dashboard UI for workflow visualization
- [ ] Export functionality (PDF, Excel)
- [ ] Audit trail logging
- [ ] Machine learning for automatic case classification

## Troubleshooting

### Email Connection Issues

**Problem**: Application can't connect to email server

**Solutions**:
- Verify IMAP is enabled in your email account settings
- Check firewall/network restrictions
- For Gmail: Ensure you're using an App Password, not your regular password
- Verify the host and port are correct

### No Emails Being Processed

**Problem**: Emails are in inbox but not creating workflow items

**Solutions**:
- Check application logs for errors
- Verify the email folder name is correct (case-sensitive)
- Ensure polling interval has elapsed
- Trigger manual check: `POST /api/email-monitor/trigger`

### Database Issues

**Problem**: JPA/Hibernate errors

**Solutions**:
- Check database connection settings
- Verify database is running (for PostgreSQL)
- Review schema changes in logs
- For H2: Try deleting the database file and restarting

## Support

For issues, questions, or contributions, please contact the development team or create an issue in the repository.

## License

[Specify your license here]

## Authors

- Initial Development: [Your Name/Team]
- Version: 1.0.0
- Last Updated: 2025

