@echo off
echo Starting FacialRecognizationAttendanceSystem...
echo =============================

REM Check if Maven is available
mvn -version 2>nul
if errorlevel 1 (
    echo ERROR: Maven is not available
    echo Please run build.bat first to set up the environment
    pause
    exit /b 1
)

echo.
echo Launching application...
mvn javafx:run

if errorlevel 1 (
    echo.
    echo FAILED TO START APPLICATION!
    echo.
    echo Common issues:
    echo 1. Make sure you have built the project first: build.bat
    echo 2. Ensure your webcam is connected and not in use
    echo 3. Check that all dependencies are installed
    echo.
    echo Check the console output above for specific error messages.
    pause
    exit /b 1
)

echo.
echo Application closed.
pause
