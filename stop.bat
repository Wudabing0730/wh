@echo off
chcp 65001 >nul
title Warehouse Management System - Stopping...

echo ============================================
echo   仓库管理系统 - 正在停止...
echo ============================================
echo.

REM === 查找并停止后端 (Java/Spring Boot) ===
echo [1/2] 停止后端服务...
for /f "tokens=5" %%a in ('netstat -ano ^| findstr ":8080.*LISTENING"') do (
    taskkill /F /PID %%a >nul 2>&1
    echo [OK] 已终止后端进程 PID=%%a
)

REM === 查找并停止前端 (Node/Vite) ===
echo [2/2] 停止前端服务...
for /f "tokens=5" %%a in ('netstat -ano ^| findstr ":3000.*LISTENING"') do (
    taskkill /F /PID %%a >nul 2>&1
    echo [OK] 已终止前端进程 PID=%%a
)

REM === 关闭命令行窗口标题对应的进程 ===
taskkill /FI "WINDOWTITLE eq WMS-Backend*" /F >nul 2>&1
taskkill /FI "WINDOWTITLE eq WMS-Frontend*" /F >nul 2>&1

echo.
echo ============================================
echo   所有服务已停止。
echo ============================================

pause
