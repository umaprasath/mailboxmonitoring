# Quick Setup Guide

## Step 1: Gmail Configuration

1. Go to your Google Account: https://myaccount.google.com/
2. Click **Security** in the left navigation
3. Enable **2-Step Verification** if not already enabled
4. Go to **App Passwords** (search for it in the search bar)
5. Select app: **Mail**
6. Select device: **Other** (enter "Mail Workflow")
7. Click **Generate**
8. Copy the 16-character password (example: `abcd efgh ijkl mnop`)

## Step 2: Configure Application

Create a file named `.env` in the project root:

```bash
EMAIL_HOST=imap.gmail.com
EMAIL_PORT=993
EMAIL_USERNAME=your-email@gmail.com
EMAIL_PASSWORD=abcd efgh ijkl mnop
EMAIL_PROTOCOL=imaps
EMAIL_FOLDER=INBOX
EMAIL_POLL_INTERVAL=60000
```

Replace:
- `your-email@gmail.com` with your Gmail address
- `abcd efgh ijkl mnop` with your generated App Password (no spaces)

## Step 3: Run Application

### Option A: Using Maven

```bash
# Build
mvn clean install

# Run
mvn spring-boot:run
```

### Option B: Using Docker Compose

```bash
# Start both application and PostgreSQL database
docker-compose up -d
```

### Option C: Using Java directly

```bash
# Build
mvn clean package

# Run
java -jar target/mail-workflow-1.0.0.jar
```

## Step 4: Verify Application is Running

Open your browser and visit:
- Application: http://localhost:8080/api/workflow
- H2 Console (dev mode): http://localhost:8080/h2-console

## Step 5: Test Email Processing

### Send a Test Email

Send an email to your configured inbox with:

**Subject:** `Adverse Event Report - Test Case`

**Body:**
```
Patient ID: TEST-001
Product: Test Medication 100mg
Adverse Event: Patient experienced mild nausea and headache after taking the medication
Reporter: Dr. Jane Smith, Physician
Medical History: No significant medical history
```

### Trigger Email Processing

1. Wait 60 seconds for automatic polling, or
2. Trigger manually:
   ```bash
   curl -X POST http://localhost:8080/api/email-monitor/trigger
   ```

### View Created Workflow Item

```bash
curl http://localhost:8080/api/workflow
```

## Step 6: Using the API

### Get all workflow items
```bash
curl http://localhost:8080/api/workflow
```

### Get critical items
```bash
curl http://localhost:8080/api/workflow/critical
```

### Update status
```bash
curl -X PUT http://localhost:8080/api/workflow/1/status \
  -H "Content-Type: application/json" \
  -d '{"status": "IN_REVIEW"}'
```

### Assign to user
```bash
curl -X PUT http://localhost:8080/api/workflow/1/assign \
  -H "Content-Type: application/json" \
  -d '{"assignedTo": "reviewer@example.com"}'
```

### Add notes
```bash
curl -X POST http://localhost:8080/api/workflow/1/notes \
  -H "Content-Type: application/json" \
  -d '{"notes": "Need to verify patient consent"}'
```

## Troubleshooting

### Issue: Can't connect to email server

**Solution:** Verify your Gmail App Password is correct and has no spaces

### Issue: No workflow items created

**Solution:** Check logs at `logs/mail-workflow.log` for errors

### Issue: Application won't start

**Solution:** Make sure Java 17 is installed:
```bash
java -version
```

## Next Steps

1. Configure additional email accounts if needed
2. Set up production database (PostgreSQL)
3. Add user authentication
4. Customize email parsing rules for your use case
5. Integrate with your existing pharmacovigilance systems

## Support

For issues, check the main README.md or application logs.

