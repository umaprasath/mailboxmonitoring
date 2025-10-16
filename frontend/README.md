# Pharmacovigilance Workflow UI

A modern React.js frontend application for managing pharmacovigilance workflow items created from email monitoring.

## Features

- 📊 **Dashboard** - Real-time view of all workflow items
- 📧 **Email Integration** - Displays cases automatically created from emails
- 🔍 **Detail View** - Complete case information with pharmacovigilance data
- ⚡ **Live Updates** - Auto-refresh every 10 seconds
- 🎨 **Modern UI** - Clean, responsive design with Tailwind CSS
- 🚨 **Priority Alerts** - Visual indicators for critical cases
- 👤 **Assignment Management** - Assign cases to team members
- 📝 **Notes** - Add timestamped processing notes
- 🔄 **Status Tracking** - Update case status workflow

## Technology Stack

- **React 18** - Modern React with Hooks
- **Vite** - Lightning-fast build tool
- **React Router** - Client-side routing
- **Axios** - HTTP client for API calls
- **Tailwind CSS** - Utility-first CSS framework
- **React Icons** - Beautiful icon library
- **React Hot Toast** - Elegant notifications
- **date-fns** - Date formatting

## Prerequisites

- Node.js 16+ and npm/yarn
- Backend API running on http://localhost:8080

## Quick Start

### 1. Install Dependencies

```bash
cd frontend
npm install
```

### 2. Start Development Server

```bash
npm run dev
```

The application will start on **http://localhost:3000**

### 3. Build for Production

```bash
npm run build
```

Built files will be in the `dist/` directory.

## Project Structure

```
frontend/
├── src/
│   ├── components/
│   │   ├── Layout.jsx              # Main layout with header/nav
│   │   ├── EmailMonitorStatus.jsx  # Email monitoring status widget
│   │   └── WorkflowCard.jsx        # Workflow item card component
│   ├── pages/
│   │   ├── Dashboard.jsx           # Main dashboard page
│   │   └── WorkflowDetail.jsx      # Workflow item detail page
│   ├── services/
│   │   └── api.js                  # API service layer
│   ├── App.jsx                     # Root component
│   ├── main.jsx                    # Application entry point
│   └── index.css                   # Global styles
├── index.html
├── package.json
├── vite.config.js
└── tailwind.config.js
```

## Configuration

### API Base URL

The frontend is configured to proxy API requests to `http://localhost:8080` (see `vite.config.js`).

To change the API URL:
1. Update `vite.config.js` proxy settings
2. Or update `src/services/api.js` with the production URL

### Environment Variables

Create a `.env` file:

```
VITE_API_BASE_URL=http://localhost:8080/api
```

## Features in Detail

### Dashboard

- Displays all workflow items in a table view
- Statistics cards showing:
  - Total cases
  - New cases
  - Critical cases
  - Cases in review
- Filter by critical priority
- Auto-refresh every 10 seconds
- Click any row to view details

### Workflow Detail Page

**Case Information:**
- Email subject, sender, received date
- Full email content
- Attachments information

**Pharmacovigilance Data:**
- Case type classification
- Patient identifier
- Suspected product/medication
- Adverse event description
- Reporter type
- Medical history
- Extracted keywords

**Management Actions:**
- Update case status
- Assign to team members
- Add processing notes
- View metadata

### Email Monitoring Status

Real-time monitoring widget showing:
- Active/inactive status with pulse animation
- Manual "Check Emails Now" button
- Auto-refreshes every 30 seconds

## API Integration

The frontend integrates with the Spring Boot backend using the following endpoints:

### Workflow APIs
- `GET /api/workflow` - Get all workflow items
- `GET /api/workflow/{id}` - Get specific workflow item
- `GET /api/workflow/status/{status}` - Get items by status
- `GET /api/workflow/critical` - Get critical items
- `PUT /api/workflow/{id}/status` - Update status
- `PUT /api/workflow/{id}/assign` - Assign to user
- `POST /api/workflow/{id}/notes` - Add notes

### Email Monitor APIs
- `POST /api/email-monitor/trigger` - Trigger manual email check
- `GET /api/email-monitor/status` - Get monitoring status

## Development

### Hot Module Replacement

Vite provides instant hot module replacement (HMR) during development. Changes appear instantly without full page reload.

### Linting

```bash
npm run lint
```

### Preview Production Build

```bash
npm run build
npm run preview
```

## Customization

### Tailwind Configuration

Edit `tailwind.config.js` to customize colors, spacing, and theme:

```js
theme: {
  extend: {
    colors: {
      primary: {
        // Your custom colors
      },
    },
  },
}
```

### Auto-Refresh Intervals

Adjust refresh rates in the components:
- Dashboard: Line with `setInterval(fetchWorkflowItems, 10000)` 
- Email Status: Line with `setInterval(fetchStatus, 30000)`

## Production Deployment

### Option 1: Static Hosting (Netlify, Vercel)

1. Build the project:
   ```bash
   npm run build
   ```

2. Deploy the `dist/` folder to your hosting service

3. Update API URL to production backend

### Option 2: Docker

Create `Dockerfile`:

```dockerfile
FROM node:18-alpine as build
WORKDIR /app
COPY package*.json ./
RUN npm install
COPY . .
RUN npm run build

FROM nginx:alpine
COPY --from=build /app/dist /usr/share/nginx/html
COPY nginx.conf /etc/nginx/conf.d/default.conf
EXPOSE 80
CMD ["nginx", "-g", "daemon off;"]
```

### Option 3: Serve with Spring Boot

Build the React app and copy the `dist/` folder to Spring Boot's `src/main/resources/static` directory.

## CORS Configuration

Ensure your Spring Boot backend allows CORS requests from the frontend domain. The SecurityConfig already includes CORS support.

## Troubleshooting

### API Connection Issues

**Problem**: Frontend can't connect to backend

**Solutions**:
- Verify backend is running on port 8080
- Check `vite.config.js` proxy configuration
- Ensure CORS is enabled in Spring Boot

### Build Errors

**Problem**: Tailwind CSS not working

**Solutions**:
- Run `npm install` to ensure all dependencies are installed
- Check `tailwind.config.js` content paths
- Verify `@tailwind` directives in `index.css`

### Runtime Errors

**Problem**: Data not displaying

**Solutions**:
- Open browser console (F12) to check for errors
- Verify API responses using Network tab
- Check backend logs for errors

## Screenshots

### Dashboard
- Statistics cards with total, new, critical, and in-review cases
- Sortable table with all workflow items
- Color-coded priority indicators

### Detail View
- Complete email content display
- Pharmacovigilance-specific fields
- Assignment and note-taking functionality
- Status management

## Browser Support

- Chrome (latest)
- Firefox (latest)
- Safari (latest)
- Edge (latest)

## Contributing

1. Create a feature branch
2. Make your changes
3. Test thoroughly
4. Submit a pull request

## License

[Specify your license]

## Support

For issues or questions, please contact the development team.


