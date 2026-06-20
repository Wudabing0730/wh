@echo off
title WMS - Stopping...

echo ============================================
echo   Warehouse Management System
echo   Stopping all services...
echo ============================================
echo.

echo [1/2] Stopping backend (port 8080)...
for /f "tokens=5" %%a in ('netstat -ano ^| findstr ":8080.*LISTENING"') do (
    taskkill /F /PID %%a >nul 2>&1
    echo [OK] Killed backend process PID=%%a
)

echo [2/2] Stopping frontend (port 3000)...
for /f "tokens=5" %%a in ('netstat -ano ^| findstr ":3000.*LISTENING"') do (
    taskkill /F /PID %%a >nul 2>&1
    echo [OK] Killed frontend process PID=%%a
)

taskkill /FI "WINDOWTITLE eq WMS-Backend*" /F >nul 2>&1
taskkill /FI "WINDOWTITLE eq WMS-Frontend*" /F >nul 2>&1

echo.
echo ============================================
echo   All services stopped.
echo ============================================

pause