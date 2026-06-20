@echo off
chcp 65001 >nul
title Warehouse Management System - Starting...

echo ============================================
echo   仓库管理系统 - 正在启动...
echo ============================================
echo.

REM === 设置项目根目录 ===
set "PROJECT_DIR=%~dp0"
set "BACKEND_DIR=%PROJECT_DIR%wms-server"
set "FRONTEND_DIR=%PROJECT_DIR%wms-web"

REM === 1. 检查 MySQL 连接 ===
echo [1/3] 检测 MySQL 数据库连接...
"C:\Program Files\MySQL\MySQL Server 8.0\bin\mysql.exe" -u root -p123456 -e "SELECT 1" >nul 2>&1
if %ERRORLEVEL% NEQ 0 (
    echo [警告] MySQL 未运行或无法连接，请先启动 MySQL 服务。
    echo        如果 MySQL 安装路径不同，请修改本脚本中的路径。
    pause
    exit /b 1
)
echo [OK] MySQL 数据库连接正常。
echo.

REM === 2. 启动后端服务 ===
echo [2/3] 启动后端服务 (Spring Boot, 端口 8080)...
start "WMS-Backend" cmd /c "chcp 65001 >nul && cd /d "%BACKEND_DIR%" && title WMS-Backend && mvn spring-boot:run"
echo [OK] 后端服务启动中，请等待编译和启动完成...

REM 等待后端启动（轮询检测端口8080）
echo        等待后端服务就绪...
set "RETRY=0"
:wait_backend
ping -n 3 127.0.0.1 >nul
netstat -ano | findstr ":8080.*LISTENING" >nul
if %ERRORLEVEL% EQU 0 goto backend_ok
set /a RETRY+=1
if %RETRY% LSS 20 goto wait_backend

echo [警告] 后端启动超时，请手动检查。
goto start_frontend

:backend_ok
echo [OK] 后端服务已就绪 (http://localhost:8080)。
echo.

REM === 3. 启动前端服务 ===
:start_frontend
echo [3/3] 启动前端服务 (Vue 3, 端口 3000)...
start "WMS-Frontend" cmd /c "chcp 65001 >nul && cd /d "%FRONTEND_DIR%" && title WMS-Frontend && npm run dev"
echo [OK] 前端服务启动中...
echo.

REM === 打开浏览器 ===
echo        等待前端服务就绪...
set "RETRY=0"
:wait_frontend
ping -n 2 127.0.0.1 >nul
netstat -ano | findstr ":3000.*LISTENING" >nul
if %ERRORLEVEL% EQU 0 goto frontend_ok
set /a RETRY+=1
if %RETRY% LSS 15 goto wait_frontend

echo [警告] 前端启动超时，请手动访问 http://localhost:3000
goto done

:frontend_ok
echo [OK] 前端服务已就绪。
start http://localhost:3000

:done
echo.
echo ============================================
echo   系统已启动:
echo   前端: http://localhost:3000
echo   后端: http://localhost:8080
echo   文档: http://localhost:8080/doc.html
echo   账号: admin / admin123
echo ============================================
echo.
echo 关闭本窗口不会停止服务。请使用 stop.bat 停止所有服务。

pause
