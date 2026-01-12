@echo off
chcp 65001 >nul
echo ========================================
echo   连锁药店销售系统 - 停止服务
echo ========================================
echo.

cd /d "%~dp0"

echo [1/2] 停止前端服务 (端口8081)...
for /f "tokens=5" %%a in ('netstat -ano ^| findstr ":8081" ^| findstr "LISTENING"') do (
    taskkill /F /PID %%a >nul 2>&1
)
echo [OK] 前端已停止
echo.

echo [2/2] 停止后端服务 (Java进程)...
taskkill /F /IM java.exe >nul 2>&1
echo [OK] 后端已停止
echo.

echo ========================================
echo   所有服务已停止
echo ========================================
pause
