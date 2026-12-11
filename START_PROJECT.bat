@echo off
setlocal

set "PROJECT_DIR=%~dp0"

where java >nul 2>nul
if errorlevel 1 (
    echo Java was not found. Install Java 21 or newer and try again.
    pause
    exit /b 1
)

where npm >nul 2>nul
if errorlevel 1 (
    echo npm was not found. Install Node.js and try again.
    pause
    exit /b 1
)

if not defined SPRING_DATASOURCE_URL if not defined DB_URL (
    echo Set SPRING_DATASOURCE_URL or DB_URL in your Windows environment.
    pause
    exit /b 1
)
if not defined SPRING_DATASOURCE_USERNAME if not defined DB_USERNAME (
    echo Set SPRING_DATASOURCE_USERNAME or DB_USERNAME in your Windows environment.
    pause
    exit /b 1
)
if not defined SPRING_DATASOURCE_PASSWORD if not defined DB_PASSWORD (
    echo Set SPRING_DATASOURCE_PASSWORD or DB_PASSWORD in your Windows environment.
    pause
    exit /b 1
)

if not defined JWT_SECRET (
    echo JWT_SECRET is not set. Generating a private key for this launch only.
    for /f "usebackq delims=" %%A in (`powershell -NoProfile -Command "$bytes = New-Object byte[] 32; $rng = [System.Security.Cryptography.RandomNumberGenerator]::Create(); $rng.GetBytes($bytes); $rng.Dispose(); [Convert]::ToBase64String($bytes)"`) do set "JWT_SECRET=%%A"
    if not defined JWT_SECRET (
        echo Could not generate JWT_SECRET. Configure it in your Windows user environment.
        pause
        exit /b 1
    )
    echo Login sessions will need to be renewed after restarting the application.
)

if not exist "%PROJECT_DIR%backend\mvnw.cmd" (
    echo Backend Maven wrapper was not found.
    pause
    exit /b 1
)
if not exist "%PROJECT_DIR%frontend\node_modules\vite\bin\vite.js" (
    echo Frontend packages are missing. Run npm ci in the frontend folder first.
    pause
    exit /b 1
)

start "CivicConnect Backend" cmd /k "cd /d ""%PROJECT_DIR%backend"" && mvnw.cmd spring-boot:run"
start "CivicConnect Frontend" cmd /k "cd /d ""%PROJECT_DIR%frontend"" && npm run dev -- --host 127.0.0.1"

echo CivicConnect is starting in two terminal windows.
echo Frontend: http://localhost:5173
echo Backend health: http://localhost:8080/api/health
endlocal
