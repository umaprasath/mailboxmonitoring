#!/bin/bash

echo "🚀 Starting Pharmacovigilance Workflow System"
echo "=============================================="
echo ""

# Start backend in background
echo "📦 Starting Spring Boot backend..."
cd "$(dirname "$0")"
mvn spring-boot:run > logs/backend.log 2>&1 &
BACKEND_PID=$!
echo "   Backend PID: $BACKEND_PID"

# Wait for backend to start
echo "   Waiting for backend to start..."
sleep 15

# Check if backend is running
if curl -s http://localhost:8080/api/email-monitor/status > /dev/null 2>&1; then
    echo "   ✅ Backend started successfully on http://localhost:8080"
else
    echo "   ⚠️  Backend may still be starting..."
fi

echo ""

# Start frontend
echo "🎨 Starting React frontend..."
cd frontend
npm run dev &
FRONTEND_PID=$!
echo "   Frontend PID: $FRONTEND_PID"

echo ""
echo "=============================================="
echo "✅ System Started!"
echo ""
echo "🌐 Frontend:    http://localhost:3000"
echo "🔧 Backend API: http://localhost:8080"
echo "📚 Swagger UI:  http://localhost:8080/swagger-ui/index.html"
echo "💾 H2 Console:  http://localhost:8080/h2-console"
echo ""
echo "📋 To stop all services:"
echo "   pkill -f 'spring-boot:run'"
echo "   pkill -f 'vite'"
echo ""
echo "Press Ctrl+C to stop"
echo "=============================================="

# Wait for processes
wait


