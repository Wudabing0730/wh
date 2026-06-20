@echo off
title WMS - Starting...

echo ============================================
echo   Warehouse Management System
echo   Starting all services...
echo ============================================
echo.

set "PROJECT_DIR=%~dp0"
set "BACKEND_DIR=%PROJECT_DIR%wms-server"
set "FRONTEND_DIR=%PROJECT_DIR%wms-web"

echo [1/3] Checking MySQL connection...
mysql -u root -p123456 -e "SELECT 1" >nul 2>nul
if errorlevel 1 (
    echo [WARN] MySQL not running or unreachable. Please start MySQL first.
    pause
    exit /b 1
)
echo [OK] MySQL connected.
echo.

echo [2/3] Starting backend (Spring Boot, port 8080)...
start "WMS-Backend" cmd /c "cd /d "%BACKEND_DIR%" && title WMS-Backend && mvn spring-boot:run -DskipTests"
echo [OK] Backend starting, waiting for compilation...

echo        Waiting for backend on port 8080...
set "TRY=0"
:waitb
ping -n 3 127.0.0.1 >nul
netstat -ano 2>nul | find ":8080" | find "LISTENING" >nul
if not errorlevel 1 goto backend_ok
set /a TRY+=1
if %TRY% LSS 20 goto waitb

echo [WARN] Backend startup timeout. Please check manually.
goto start_frontend

:backend_ok
echo [OK] Backend ready (http://localhost:8080).
echo.

:start_frontend
echo [3/3] Starting frontend (Vue 3, port 3000)...
start "WMS-Frontend" cmd /c "cd /d "%FRONTEND_DIR%" && title WMS-Frontend && npm run dev"
echo [OK] Frontend starting...
echo.

echo        Waiting for frontend on port 3000...
set "TRY=0"
:waitf
ping -n 2 127.0.0.1 >nul
netstat -ano 2>nul | find ":3000" | find "LISTENING" >nul
if not errorlevel 1 goto frontend_ok
set /a TRY+=1
if %TRY% LSS 15 goto waitf

echo [WARN] Frontend startup timeout. Please open http://localhost:3000 manually.
goto done

:frontend_ok
echo [OK] Frontend ready.
start http://localhost:3000

:done
echo.
echo ============================================
echo   System started successfully!
echo   Frontend : http://localhost:3000
echo   Backend  : http://localhost:8080
echo   API Docs : http://localhost:8080/doc.html
echo   Login    : admin / admin123
echo ============================================
echo.
echo Close this window to keep services running.
echo Use stop.bat to stop all services.

pause