@echo off
echo Starting FacialRecognizationAttendanceSystem with direct JavaFX...
echo ================================================

cd /d "%~dp0"

REM Set up the JavaFX module path with Windows-specific JARs
set JAVAFX_PATH=lib\javafx-base-11.0.2-win.jar;lib\javafx-controls-11.0.2-win.jar;lib\javafx-graphics-11.0.2-win.jar;lib\javafx-fxml-11.0.2-win.jar;lib\javafx-swing-11.0.2-win.jar

REM Run the application
java --module-path "%JAVAFX_PATH%" --add-modules javafx.controls,javafx.fxml,javafx.swing -Djava.library.path=lib -cp "target/classes;lib/*" Main

if errorlevel 1 (
    echo.
    echo Application failed to start!
    echo Check the error messages above.
    pause
    exit /b 1
)

echo.
echo Application completed.
pause
