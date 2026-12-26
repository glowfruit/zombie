@echo off
setlocal EnableExtensions
cd /d "%~dp0\.."

echo ============================================
echo ZERO HOUR 26.4.1 - Windows full build
echo ============================================
echo.

where java >nul 2>nul
if errorlevel 1 goto no_java
java -version 2>&1 | findstr /C:"25." >nul
if errorlevel 1 goto wrong_java

where py >nul 2>nul
if errorlevel 1 goto no_python
py -3 -V
if errorlevel 1 goto wrong_python

set "GRADLE_VERSION=9.9.4"
set "GRADLE_HOME=%LOCALAPPDATA%\ZERO-HOUR\gradle-%GRADLE_VERSION%"
if exist "%GRADLE_HOME%\bin\gradle.bat" goto gradle_ready

echo Downloading Gradle %GRADLE_VERSION%...
if not exist "%LOCALAPPDATA%\ZERO-HOUR" mkdir "%LOCALAPPDATA%\ZERO-HOUR"
powershell -NoProfile -ExecutionPolicy Bypass -Command "$ProgressPreference='SilentlyContinue'; Invoke-WebRequest 'https://services.gradle.org/distributions/gradle-%GRADLE_VERSION%-bin.zip' -OutFile '%LOCALAPPDATA%\ZERO-HOUR\gradle.zip'; Expand-Archive -LiteralPath '%LOCALAPPDATA%\ZERO-HOUR\gradle.zip' -DestinationPath '%LOCALAPPDATA%\ZERO-HOUR' -Force; Remove-Item '%LOCALAPPDATA%\ZERO-HOUR\gradle.zip' -Force"
if errorlevel 1 goto gradle_failed

:gradle_ready
set "PATH=%GRADLE_HOME%\bin;%PATH%"
set "ZERO_HOUR_SERVER_XMX=6G"
echo World server memory limit: %ZERO_HOUR_SERVER_XMX%
echo.
echo [1/3] Generating datapack details...
py -3 tools\complete_world.py
if errorlevel 1 goto failed

echo.
echo [2/3] Compiling Fabric mod, resource pack and datapack...
gradle --no-daemon clean build
if errorlevel 1 goto failed

echo.
echo [3/3] Generating the real Minecraft world save...
py -3 tools\build_world_save.py
if errorlevel 1 goto failed

echo.
echo ============================================
echo BUILD COMPLETE
echo Final package:
echo build\distributions\ZeroHour_26.4.1_Complete_Pack.zip
echo ============================================
explorer "%CD%\build\distributions"
pause
exit /b 0

:no_java
echo [ERROR] Java 25 is required. Java was not found.
goto stop
:wrong_java
echo [ERROR] Java 25 is required. Current Java:
java -version
goto stop
:no_python
echo [ERROR] Python launcher py was not found.
goto stop
:wrong_python
echo [ERROR] Python 3 could not start.
goto stop
:gradle_failed
echo [ERROR] Gradle download or extraction failed.
goto stop
:failed
echo.
echo [ERROR] Build failed. See the error above.
echo Logs are in build\world-server\
goto stop
:stop
pause
exit /b 1
