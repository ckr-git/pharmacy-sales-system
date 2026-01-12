@echo off
chcp 65001 >nul
echo ========================================
echo   连锁药店销售系统 - 一键启动
echo ========================================
echo.

REM 获取脚本所在目录
cd /d "%~dp0"

echo [1/4] 检查环境...
java -version >nul 2>&1
if %errorlevel% neq 0 (
    echo [错误] 未找到Java！
    pause
    exit /b 1
)
echo [OK] Java

call mvn -v >nul 2>&1
if %errorlevel% neq 0 (
    echo [错误] 未找到Maven！
    pause
    exit /b 1
)
echo [OK] Maven

python --version >nul 2>&1
if %errorlevel% neq 0 (
    echo [错误] 未找到Python！
    pause
    exit /b 1
)
echo [OK] Python
echo.

echo [2/4] 检查后端状态...
netstat -ano | findstr ":8080" >nul 2>&1
if %errorlevel% equ 0 (
    echo [OK] 后端已在运行
    set BACKEND_RUNNING=1
) else (
    echo [--] 后端未运行，将启动...
    set BACKEND_RUNNING=0
)
echo.

echo [3/4] 启动后端服务...
if %BACKEND_RUNNING%==0 (
    start "后端服务" cmd /c "cd /d %~dp0 && call mvn spring-boot:run"
    echo [等待] 后端启动中，请稍候10秒...
    timeout /t 10 /nobreak >nul
) else (
    echo [跳过] 后端已在运行
)
echo.

echo [4/4] 启动前端服务...
cd frontend
start "前端服务" cmd /c "python -m http.server 8081"
echo [OK] 前端已启动
echo.

timeout /t 2 /nobreak >nul
start http://localhost:8081/login.html

echo ========================================
echo   系统启动完成！
echo.
echo   前端: http://localhost:8081
echo   后端: http://localhost:8080
echo   账号: admin / 123456
echo ========================================
echo.
echo 按任意键退出此窗口（服务继续运行）
pause >nul
