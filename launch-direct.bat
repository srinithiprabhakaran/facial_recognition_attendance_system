@echo off
echo.
echo ==========================================
echo   FacialRecognizationAttendanceSystem - Direct Path Launcher
echo ==========================================
echo.

REM Set Java and Maven paths directly
set JAVA_HOME=C:\Program Files\Java\jdk-11
set JAVA_BIN=%JAVA_HOME%\bin\java.exe

echo Using Java: %JAVA_BIN%
echo.

REM Set Maven path directly to detected installation
set MAVEN_BIN=C:\Program Files\apache-maven-3.9.11-bin\apache-maven-3.9.11\bin\mvn.cmd

REM Check if Maven exists at the detected location
if not exist "%MAVEN_BIN%" (
    echo ❌ Maven not found at: %MAVEN_BIN%
    echo.
    echo Please check your Maven installation
    pause
    exit /b 1
)

echo Using Maven: %MAVEN_BIN%
echo.

REM Verify Maven works
echo [TEST] Testing Maven...
"%MAVEN_BIN%" -version
if errorlevel 1 (
    echo ❌ Maven test failed
    pause
    exit /b 1
)

echo.
echo ✅ Both Java and Maven are working!
echo.
echo [BUILD] Building FacialRecognizationAttendanceSystem...
"%MAVEN_BIN%" clean compile

if errorlevel 1 (
    echo.
    echo ❌ Build failed! Check error messages above.
    pause
    exit /b 1
)

echo.
echo ✅ Build successful!
echo.
echo 📷 Make sure your webcam is connected and not in use
echo.
echo [LAUNCH] Starting FacialRecognizationAttendanceSystem...
echo.
"%MAVEN_BIN%" javafx:run

if errorlevel 1 (
    echo.
    echo ❌ Application failed to start
    echo.
    echo Common solutions:
    echo • Connect webcam and close other camera apps
    echo • Check Windows camera permissions
    echo • Ensure good lighting
    echo • Try unplugging/reconnecting webcam
    pause
    exit /b 1
)

echo.
echo ✅ FacialRecognizationAttendanceSystem closed successfully
pause
