@echo off
setlocal

set "PROJECT_DIR=%~dp0"
set "BACKEND_URL=http://127.0.0.1:8080/api/health"
set "FRONTEND_URL=http://127.0.0.1:5173/"
set "BACKEND_STARTUP_TIMEOUT=120"
set "FRONTEND_STARTUP_TIMEOUT=45"
set "FRONTEND_STARTED=0"
set "OPEN_BROWSER=1"
if /I "%CIVICCONNECT_OPEN_BROWSER%"=="0" set "OPEN_BROWSER=0"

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

echo Checking whether the CivicConnect backend is already ready...
powershell -NoProfile -Command "try { $response = Invoke-RestMethod -Uri '%BACKEND_URL%' -TimeoutSec 2; if ($response.status -eq 'UP' -and $response.service -eq 'CivicConnect') { exit 0 } } catch {}; exit 1" >nul 2>&1
if errorlevel 1 (
    powershell -NoProfile -Command "$client = New-Object System.Net.Sockets.TcpClient; try { $client.Connect('127.0.0.1', 8080); exit 0 } catch { exit 1 } finally { $client.Dispose() }" >nul 2>&1
    if not errorlevel 1 (
        echo ERROR: Port 8080 is occupied, but the CivicConnect backend health check is not ready.
        echo Close the other service using port 8080, or inspect its terminal, then try again.
        pause
        exit /b 1
    )

    echo Starting Spring Boot backend...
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
    start "CivicConnect Backend" cmd /k "cd /d ""%PROJECT_DIR%backend"" && mvnw.cmd spring-boot:run"

    powershell -NoProfile -Command "$deadline = [DateTime]::UtcNow.AddSeconds(%BACKEND_STARTUP_TIMEOUT%); while ([DateTime]::UtcNow -lt $deadline) { try { $response = Invoke-RestMethod -Uri '%BACKEND_URL%' -TimeoutSec 2; if ($response.status -eq 'UP' -and $response.service -eq 'CivicConnect') { exit 0 } } catch {}; Start-Sleep -Seconds 3 }; exit 1" >nul 2>&1
    if errorlevel 1 goto backend_timeout
)

:backend_ready
echo Backend health check passed.
echo Checking whether the CivicConnect frontend is already running...
powershell -NoProfile -Command "try { $response = Invoke-WebRequest -Uri '%FRONTEND_URL%' -UseBasicParsing -TimeoutSec 2; if ($response.StatusCode -eq 200 -and $response.Content -match '/@vite/client' -and $response.Content -match '/src/main.jsx') { exit 0 } } catch {}; exit 1" >nul 2>&1
if errorlevel 1 (
    powershell -NoProfile -Command "$client = New-Object System.Net.Sockets.TcpClient; try { $client.Connect('127.0.0.1', 5173); exit 0 } catch { exit 1 } finally { $client.Dispose() }" >nul 2>&1
    if not errorlevel 1 (
        echo ERROR: Port 5173 is occupied by a service other than the CivicConnect frontend.
        echo Close the other service using port 5173, then try again.
        pause
        exit /b 1
    )

    echo Starting React frontend...
    start "CivicConnect Frontend" cmd /k "cd /d ""%PROJECT_DIR%frontend"" && npm run dev -- --host 127.0.0.1"
    set "FRONTEND_STARTED=1"
    powershell -NoProfile -Command "$deadline = [DateTime]::UtcNow.AddSeconds(%FRONTEND_STARTUP_TIMEOUT%); while ([DateTime]::UtcNow -lt $deadline) { try { $response = Invoke-WebRequest -Uri '%FRONTEND_URL%' -UseBasicParsing -TimeoutSec 2; if ($response.StatusCode -eq 200 -and $response.Content -match '/@vite/client' -and $response.Content -match '/src/main.jsx') { exit 0 } } catch {}; Start-Sleep -Seconds 3 }; exit 1" >nul 2>&1
    if errorlevel 1 goto frontend_timeout
)

:frontend_ready
if not "%OPEN_BROWSER%"=="1" goto browser_skipped
if not "%FRONTEND_STARTED%"=="1" goto browser_skipped
echo Frontend is ready. Opening %FRONTEND_URL%
start "" "%FRONTEND_URL%"
goto browser_done

:browser_skipped
echo Frontend is ready. Browser not opened because the site was already running or browser launch was disabled.

:browser_done
echo CivicConnect is running.
echo Frontend: %FRONTEND_URL%
echo Backend health: %BACKEND_URL%
endlocal
exit /b 0

:backend_timeout
echo ERROR: Spring Boot did not become ready within %BACKEND_STARTUP_TIMEOUT% seconds.
echo The frontend was not started. Check the CivicConnect Backend terminal for startup errors.
pause
exit /b 1

:frontend_timeout
echo ERROR: The React frontend did not become ready within %FRONTEND_STARTUP_TIMEOUT% seconds.
echo Check the CivicConnect Frontend terminal for startup errors.
pause
exit /b 1
