# Frontend Setup Guide

## Quick Start

### 1. Navigate to Frontend Directory

```bash
cd /Users/umaprasath/side-hustle/mail-workflow/frontend
```

### 2. Install Dependencies

```bash
npm install
```

This will install:
- React 18.2.0
- React Router DOM 6.20.0
- Axios 1.6.2
- Tailwind CSS 3.3.6
- React Icons 4.12.0
- React Hot Toast 2.4.1
- Vite 5.0.8
- And other dependencies

### 3. Ensure Backend is Running

Make sure the Spring Boot backend is running on port 8080:

```bash
# In the parent directory
cd /Users/umaprasath/side-hustle/mail-workflow
mvn spring-boot:run
```

### 4. Start Frontend Development Server

```bash
npm run dev
```

The React app will start on **http://localhost:3000**

### 5. Access the Application

Open your browser and visit:
- **Frontend**: http://localhost:3000
- **Backend API**: http://localhost:8080
- **Swagger UI**: http://localhost:8080/swagger-ui/index.html

## What You'll See

### Dashboard
- 4 statistics cards (Total, New, Critical, In Review)
- Table showing all workflow items from emails
- Email monitoring status in the header
- "Check Emails Now" button to manually trigger email check

### Clicking a Workflow Item
- Full email content
- Extracted pharmacovigilance data (Patient ID, Product, Adverse Event, etc.)
- Ability to change status
- Assign to team members
- Add processing notes

## Testing the Integration

1. **Send a test email** to your configured Gmail account:

   **Subject:** `Adverse Event Report - Test Case`
   
   **Body:**
   ```
   Patient ID: TEST-2025-001
   Product: Test Medication 100mg
   Adverse Event: Severe allergic reaction
   Reporter: Dr. Test, Physician
   Medical History: No prior allergies
   ```

2. **Keep the email UNREAD** (important!)

3. In the frontend, click **"Check Emails Now"** button

4. Within seconds, a new workflow item will appear in the dashboard!

5. Click on the item to see all extracted information

## Troubleshooting

### Port 3000 Already in Use

```bash
# Kill the process using port 3000
lsof -ti:3000 | xargs kill
```

### Backend Connection Failed

- Verify backend is running: `curl http://localhost:8080/api/email-monitor/status`
- Check console for CORS errors
- Ensure `vite.config.js` proxy is configured correctly

### Build Errors

```bash
# Clear node_modules and reinstall
rm -rf node_modules package-lock.json
npm install
```

## Scripts

- `npm run dev` - Start development server
- `npm run build` - Build for production
- `npm run preview` - Preview production build
- `npm run lint` - Run ESLint

## Next Steps

1. Customize the UI theme in `tailwind.config.js`
2. Add authentication if needed
3. Deploy to production
4. Add more filtering options
5. Implement search functionality

Enjoy your Pharmacovigilance Workflow Management System! 🎉


