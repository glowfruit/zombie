@echo off
setlocal EnableExtensions
cd /d "%~dp0\.."

echo ============================================
echo ZERO HOUR 26.4.1 - Windows full build
echo ============================================
echo.

where java >nul 2>nul
if errorlevel 1 (
  echo [ERROR] Java 25 JDK is required. Install Microsoft OpenJDK 25 and reopen this window.
  pause
  exit /b 1
)
java -version 2>&1 | findstr /C:"25." >nul
if errorlevel 1 (
  echo [ERROR] Java 25 is required. Current Java:
  java -version
  pause
  exit /b 1
)

where py >nul 2>nul
if errorlevel 1 (
  echo [ERROR] Python 3 launcher (py) is required. Install Python 3 and enable the launcher.
  pause
  exit /b 1
)
py -3 --version
if errorlevel 1 (
  echo [ERROR] Python 3 was not found.
  pause
  exit /b 1
)

set GRADLE_VERSION=9.9.4
set GRADLE_HOME=%LOCALAPPDATA%\ZERO-HOUR\gradle-%GRADLE_VERSION%
if not exist "%GRADLE_HOME%\bin\gradle.bat" (
  echo Downloading Gradle %GRADLE_VERSION%...
  if not exist "%LOCALAPPDATA%\ZERO-HOUR" mkdir "%LOCALAPPDATA%\ZERO-HOUR"
  powershell -NoProfile -ExecutionPolicy Bypass -Command "$ProgressPreference='SilentlyContinue'; Invoke-WebRequest 'https://services.gradle.org/distributions/gradle-%GRADLE_VERSION%-bin.zip' -OutFile '%LOCALAPPDATA%\ZERO-HOUR\gradle.zip'; Expand-Archive -LiteralPath '%LOCALAPPDATA%\ZERO-HOUR\gradle.zip' -DestinationPath '%LOCALAPPDATA%\ZERO-HOUR' -Force; Remove-Item '%LOCALAPPDATA%\ZERO-HOUR\gradle.zip' -Force"
  if errorlevel 1 (
    echo [ERROR] Gradle download failed.
    pause
    exit /b 1
  )
)
set PATH=%GRADLE_HOME%\bin;%PATH%

for /f %%M in ('powershell -NoProfile -Command "$r=(Get-CimInstance Win32_ComputerSystem).TotalPhysicalMemory/1GB; if($r -ge 16){'8G'} elseif($r -ge 12){'7G'} elseif($r -ge 10){'6G'} else {'4G'}"') do set ZERO_HOUR_SERVER_XMX=%%M
echo World server memory limit: %ZERO_HOUR_SERVER_XMX%
if "%ZERO_HOUR_SERVER_XMX%"=="4G" echo [WARNING] Limited RAM detected. World generation may need more memory.
echo.
echo [1/3] Generating datapack details...
py -3 tools\complete_world.py
if errorlevel 1 goto :failed

echo.
echo [2/3] Compiling Fabric mod, resource pack and datapack...
gradle --no-daemon clean build
if errorlevel 1 goto :failed

echo.
echo [3/3] Generating the real Minecraft world save...
py -3 tools\build_world_save.py
if errorlevel 1 goto :failed

echo.
echo ============================================
echo BUILD COMPLETE
echo Final package:
echo build\distributions\ZeroHour_26.4.1_Complete_Pack.zip
echo ============================================
explorer "%CD%\build\distributions"
pause
exit /b 0

:failed
echo.
echo [ERROR] Build failed. See the error above.
echo Logs are in build\world-server\
pause
exit /b 1
