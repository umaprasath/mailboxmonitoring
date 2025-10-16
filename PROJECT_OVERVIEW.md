# Pharmacovigilance Email Workflow System

## Complete Full-Stack Application

A comprehensive system for monitoring emails and creating pharmacovigilance workflow items with intelligent case classification.

## Architecture

```
┌─────────────────────────────────────────────────────────────┐
│                      Email Server (Gmail)                    │
│                         IMAP/IMAPS                           │
└────────────────────────┬────────────────────────────────────┘
                         │
                         ▼
┌─────────────────────────────────────────────────────────────┐
│              Spring Boot Backend (Port 8080)                 │
│  ┌────────────────────────────────────────────────────┐    │
│  │  Email Monitoring Service (Every 60 seconds)       │    │
│  │  - Checks for UNREAD emails (latest 20)           │    │
│  │  - Extracts email content & metadata               │    │
│  └─────────────────┬──────────────────────────────────┘    │
│                    │                                         │
│                    ▼                                         │
│  ┌────────────────────────────────────────────────────┐    │
│  │  Email Parsing Service                             │    │
│  │  - NLP & Pattern Matching                          │    │
│  │  - Extracts: Patient ID, Product, Adverse Event    │    │
│  │  - Classifies: Case Type & Priority                │    │
│  └─────────────────┬──────────────────────────────────┘    │
│                    │                                         │
│                    ▼                                         │
│  ┌────────────────────────────────────────────────────┐    │
│  │  Workflow Item Service                             │    │
│  │  - Creates structured workflow items               │    │
│  │  - Manages case lifecycle                          │    │
│  └─────────────────┬──────────────────────────────────┘    │
│                    │                                         │
│                    ▼                                         │
│  ┌────────────────────────────────────────────────────┐    │
│  │  REST API Controllers                              │    │
│  │  - /api/workflow (CRUD operations)                 │    │
│  │  - /api/email-monitor (Monitoring control)         │    │
│  │  - Swagger/OpenAPI Documentation                   │    │
│  └────────────────────────────────────────────────────┘    │
│                    │                                         │
│                    ▼                                         │
│  ┌────────────────────────────────────────────────────┐    │
│  │  Database (H2/PostgreSQL)                          │    │
│  │  - workflow_items table                            │    │
│  │  - email_messages table                            │    │
│  └────────────────────────────────────────────────────┘    │
└──────────────────────┬──────────────────────────────────────┘
                       │ REST API (JSON)
                       ▼
┌─────────────────────────────────────────────────────────────┐
│              React Frontend (Port 3000)                      │
│  ┌────────────────────────────────────────────────────┐    │
│  │  Dashboard                                         │    │
│  │  - Statistics cards                                │    │
│  │  - Workflow items table                            │    │
│  │  - Real-time updates (10s refresh)                 │    │
│  └────────────────────────────────────────────────────┘    │
│  ┌────────────────────────────────────────────────────┐    │
│  │  Workflow Detail View                              │    │
│  │  - Email content display                           │    │
│  │  - Pharmacovigilance data                          │    │
│  │  - Status management                               │    │
│  │  - Assignment & Notes                              │    │
│  └────────────────────────────────────────────────────┘    │
│  ┌────────────────────────────────────────────────────┐    │
│  │  Email Monitor Status Widget                       │    │
│  │  - Live monitoring indicator                       │    │
│  │  - Manual trigger button                           │    │
│  └────────────────────────────────────────────────────┘    │
└─────────────────────────────────────────────────────────────┘
```

## Components

### Backend (Spring Boot)
- **Location**: `/Users/umaprasath/side-hustle/mail-workflow/`
- **Port**: 8080
- **Tech Stack**: Java 17, Spring Boot 3.2.0, JPA, JavaMail
- **Database**: H2 (dev), PostgreSQL (prod)
- **Documentation**: Swagger/OpenAPI

### Frontend (React)
- **Location**: `/Users/umaprasath/side-hustle/mail-workflow/frontend/`
- **Port**: 3000
- **Tech Stack**: React 18, Vite, Tailwind CSS, React Router
- **Features**: Dashboard, Detail View, Real-time Updates

## Quick Start - Full System

### Option 1: Use Startup Script

```bash
cd /Users/umaprasath/side-hustle/mail-workflow
./start-all.sh
```

### Option 2: Manual Start

**Terminal 1 - Backend:**
```bash
cd /Users/umaprasath/side-hustle/mail-workflow
mvn spring-boot:run
```

**Terminal 2 - Frontend:**
```bash
cd /Users/umaprasath/side-hustle/mail-workflow/frontend
npm install  # First time only
npm run dev
```

## Email to Workflow Flow

1. **Email Received** → Gmail inbox (UNREAD)
2. **Backend Monitors** → Every 60 seconds
3. **Email Parsed** → Extracts Patient ID, Product, Adverse Event, etc.
4. **Case Classified** → Determines Case Type & Priority
5. **Workflow Created** → Stored in database
6. **Frontend Displays** → Auto-refresh shows new item
7. **User Manages** → Update status, assign, add notes

## API Endpoints

### Workflow Management
- `GET /api/workflow` - Get all items
- `GET /api/workflow/{id}` - Get specific item
- `GET /api/workflow/critical` - Get critical items
- `PUT /api/workflow/{id}/status` - Update status
- `PUT /api/workflow/{id}/assign` - Assign to user
- `POST /api/workflow/{id}/notes` - Add notes

### Email Monitoring
- `POST /api/email-monitor/trigger` - Manual check
- `GET /api/email-monitor/status` - Get status

## Environment Setup

### Backend Configuration
Edit `src/main/resources/application.yml`:
```yaml
email:
  username: your-email@gmail.com
  password: your-app-password
```

### Frontend Configuration
The frontend proxies API calls through Vite (see `vite.config.js`)

## Features Implemented

✅ Automated email monitoring (IMAP)  
✅ Intelligent email parsing (NLP & regex)  
✅ Case type classification  
✅ Priority assessment  
✅ Patient data extraction  
✅ Adverse event detection  
✅ Product identification  
✅ Workflow management (CRUD)  
✅ Status tracking  
✅ Assignment management  
✅ Processing notes  
✅ REST API with Swagger  
✅ React dashboard  
✅ Real-time updates  
✅ Responsive design  

## Use Case Example

**Scenario**: A physician emails a patient safety report

1. Email arrives in Gmail inbox
2. Backend detects unread email
3. Parser extracts:
   - Patient ID: "PT-2025-001"
   - Product: "Aspirin 500mg"
   - Adverse Event: "Severe allergic reaction"
   - Priority: HIGH (contains "severe")
   - Case Type: ADVERSE_EVENT
4. Workflow item created in database
5. Frontend dashboard updates
6. Safety officer sees new HIGH priority case
7. Officer clicks item to review
8. Assigns to medical reviewer
9. Adds investigation notes
10. Updates status to IN_REVIEW

## Production Deployment

### Backend
- Package: `mvn clean package`
- Deploy JAR to server
- Configure PostgreSQL database
- Set environment variables

### Frontend
- Build: `npm run build`
- Deploy `dist/` to CDN/hosting (Netlify, Vercel, S3)
- Or serve via Spring Boot static resources

### Docker Deployment
Use included `docker-compose.yml`:
```bash
docker-compose up -d
```

## Monitoring & Logs

- **Backend logs**: `logs/mail-workflow.log`
- **Frontend dev logs**: Console in browser
- **Email processing**: Detailed console output with email content

## Support

See individual README files:
- Backend: `/README.md`
- Frontend: `/frontend/README.md`
- Setup: `/frontend/SETUP.md`

---

Built with ❤️ for Pharmacovigilance Teams


