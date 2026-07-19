@echo off
echo.
echo ===========================================
echo   FacialRecognizationAttendanceSystem - Quick Launcher
echo ===========================================
echo.
echo This script will help you run FacialRecognizationAttendanceSystem
echo.
echo Prerequisites Check:
echo.

REM Check Java
echo [1/3] Checking Java...
java -version >nul 2>&1
if errorlevel 1 (
    echo   ❌ Java not found
    echo.
    echo   Please install Java JDK 11+ from:
    echo   https://www.oracle.com/java/technologies/javase-jdk11-downloads.html
    echo.
    goto :error
) else (
    echo   ✅ Java found
)

REM Check Maven
echo [2/3] Checking Maven...
mvn -version >nul 2>&1
if errorlevel 1 (
    echo   ❌ Maven not found
    echo.
    echo   Please install Apache Maven from:
    echo   https://maven.apache.org/download.cgi
    echo.
    goto :error
) else (
    echo   ✅ Maven found
)

REM Check webcam (basic check)
echo [3/3] Checking project files...
if not exist "pom.xml" (
    echo   ❌ Project files not found
    echo   Please ensure you're running this from the facialrecognizationattendancesystem directory
    goto :error
) else (
    echo   ✅ Project files found
)

echo.
echo Prerequisites satisfied! 🎉
echo.
echo Building and launching FacialRecognizationAttendanceSystem...
echo.

REM Build the project
echo [BUILD] Compiling project...
mvn clean compile -q
if errorlevel 1 (
    echo.
    echo ❌ Build failed! Check the error messages above.
    goto :error
)

echo [BUILD] ✅ Build successful!
echo.

REM Launch the application
echo [LAUNCH] Starting FacialRecognizationAttendanceSystem...
echo.
echo 📷 Make sure your webcam is connected and not in use by other apps
echo.
mvn javafx:run

if errorlevel 1 (
    echo.
    echo ❌ Application failed to start
    echo.
    echo Common solutions:
    echo • Ensure webcam is connected and available
    echo • Close other applications using the camera
    echo • Check camera permissions in Windows Settings
    echo • Verify good lighting conditions
    goto :error
)

echo.
echo ✅ Application closed successfully
goto :end

:error
echo.
echo ❌ Setup incomplete. Please resolve the issues above and try again.
echo.
echo For detailed setup instructions, see INSTALL.md
echo.

:end
pause
