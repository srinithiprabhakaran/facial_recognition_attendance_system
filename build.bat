@echo off
echo FacialRecognizationAttendanceSystem - Build Script
echo ================================

echo.
echo Checking Java installation...
java -version 2>nul
if errorlevel 1 (
    echo ERROR: Java is not installed or not in PATH
    echo Please install Java JDK 11 or higher from:
    echo https://www.oracle.com/java/technologies/javase-jdk11-downloads.html
    echo.
    echo After installation, add Java to your PATH environment variable.
    pause
    exit /b 1
)

echo.
echo Checking Maven installation...
mvn -version 2>nul
if errorlevel 1 (
    echo ERROR: Maven is not installed or not in PATH
    echo Please install Apache Maven from:
    echo https://maven.apache.org/download.cgi
    echo.
    echo After installation, add Maven to your PATH environment variable.
    pause
    exit /b 1
)

echo.
echo Building FacialRecognizationAttendanceSystem...
mvn clean compile

if errorlevel 1 (
    echo.
    echo BUILD FAILED!
    echo Please check the error messages above.
    pause
    exit /b 1
)

echo.
echo BUILD SUCCESSFUL!
echo.
echo To run the application, use:
echo mvn javafx:run
echo.
echo Or use the run script:
echo run.bat
echo.
pause
