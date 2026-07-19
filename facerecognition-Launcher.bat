@echo off
echo Starting FacialRecognizationAttendanceSystem Application...
echo ===============================================

REM Set the JAR file name
set JAR_NAME=facialrecognizationattendancesystem-1.0.0.jar

REM Check if JAR exists
if not exist "%JAR_NAME%" (
    echo ERROR: %JAR_NAME% not found!
    echo Please make sure you're running this script from the application directory.
    pause
    exit /b 1
)

REM Set native library path
set JAVA_LIBRARY_PATH=%~dp0lib;%~dp0lib\x64;%~dp0lib\x86

REM JavaFX module path (if needed)
set MODULE_PATH=%~dp0lib

REM Run the application
java -Djava.library.path="%JAVA_LIBRARY_PATH%" ^
     -Dfile.encoding=UTF-8 ^
     --module-path "%MODULE_PATH%" ^
     --add-modules javafx.controls,javafx.fxml,javafx.swing ^
     --add-exports javafx.graphics/com.sun.javafx.application=ALL-UNNAMED ^
     --add-exports javafx.base/com.sun.javafx.runtime=ALL-UNNAMED ^
     -jar "%JAR_NAME%"

if errorlevel 1 (
    echo.
    echo ERROR: Application failed to start!
    echo Please check that:
    echo 1. Java 11 or higher is installed
    echo 2. All required files are in the correct location
    echo 3. You have camera permissions
    pause
)
