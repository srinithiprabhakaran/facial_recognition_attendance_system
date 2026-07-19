# FacialRecognizationAttendanceSystem - Distribution Package Creation Script
# This script creates a complete application distribution

Write-Host "===============================================" -ForegroundColor Cyan
Write-Host "  FacialRecognizationAttendanceSystem - Distribution Builder" -ForegroundColor Cyan  
Write-Host "===============================================" -ForegroundColor Cyan

# Set variables
$AppName = "facialrecognizationattendancesystem"
$Version = "1.0.0"
$DistDir = "dist"
$AppDir = "$DistDir\$AppName-$Version"

Write-Host "Creating distribution directory..." -ForegroundColor Yellow

# Clean and create distribution directory
if (Test-Path $DistDir) { Remove-Item -Recurse -Force $DistDir }
New-Item -ItemType Directory -Path $AppDir -Force | Out-Null

Write-Host "Copying application files..." -ForegroundColor Yellow

# Copy main application JAR (the fat JAR from maven-shade-plugin)
Copy-Item "target\facialrecognizationattendancesystem-$Version.jar" -Destination $AppDir

# Copy native libraries
Copy-Item -Recurse "lib" -Destination $AppDir

# Copy database
Copy-Item "facialrecognizationattendancesystem.db" -Destination $AppDir

# Copy documentation
Copy-Item "README.md" -Destination $AppDir
Copy-Item "QUICK_START.md" -Destination $AppDir
Copy-Item "APP_README.md" -Destination "$AppDir\README.txt"

# Create logs directory
New-Item -ItemType Directory -Path "$AppDir\logs" -Force | Out-Null

Write-Host "Creating launcher scripts..." -ForegroundColor Yellow

# Create Windows launcher
$WinLauncher = @"
@echo off
title SecureFace Access - Professional Face Recognition System
cls
echo.
echo ===============================================
echo   SecureFace Access v$Version
echo   Professional Face Recognition System  
echo ===============================================
echo.

cd /d "%~dp0"

REM Check for Java
java -version >nul 2>&1
if errorlevel 1 (
    echo ERROR: Java is not installed or not in PATH!
    echo Please install Java 11 or higher.
    echo Download from: https://adoptopenjdk.net/
    pause
    exit /b 1
)

REM Set native library path
set "NATIVE_PATH=%~dp0lib;%~dp0lib\x64;%~dp0lib\x86"

echo Starting SecureFace Access...
echo Please wait while the application loads...
echo.

REM Launch with optimal settings for JavaFX fat JAR
java -Xms512m -Xmx2g ^
     -Djava.library.path="%NATIVE_PATH%" ^
     -Dfile.encoding=UTF-8 ^
     -Djava.awt.headless=false ^
     -Dprism.verbose=false ^
     -jar "SecureFace-Access-$Version.jar"

if errorlevel 1 (
    echo.
    echo ===============================================
    echo   Application Error
    echo ===============================================
    echo Please check the logs directory for details.
    pause
)
"@

$WinLauncher | Out-File -FilePath "$AppDir\Start-FacialRecognizationAttendanceSystem.bat" -Encoding ascii

Write-Host "Creating application info..." -ForegroundColor Yellow

# Create application info file
$AppInfo = @"
FacialRecognizationAttendanceSystem v$Version
Professional Face Recognition System

SYSTEM REQUIREMENTS:
- Windows 10/11, macOS 10.14+, or Linux Ubuntu 18.04+
- Java 11 or higher
- Webcam (built-in or USB)
- 4GB RAM minimum, 8GB recommended
- 500MB free disk space

QUICK START:
1. Double-click 'Start-FacialRecognizationAttendanceSystem.bat' (Windows)
2. Allow camera permissions when prompted
3. Use 'New User' button to enroll faces
4. Use 'Scan Face' for authentication

PRE-ENROLLED USERS:
- Goat (ID: goatli2025)
- Sanjay (ID: 927624BIT093) 
- Virat (ID: Goatli18)
- dharshan (ID: 45434567889)
- krishna (ID: 927624bit051)

FEATURES:
✓ Real-time face detection and recognition
✓ Secure biometric data storage (AES-256)
✓ Modern, responsive user interface
✓ Comprehensive security logging
✓ Multi-user support with enrollment
✓ Professional access control system

For technical support, check the logs directory.
"@

$AppInfo | Out-File -FilePath "$AppDir\Application-Info.txt" -Encoding ascii

Write-Host "Creating final distribution archive..." -ForegroundColor Yellow

# Create ZIP archive
$ZipPath = "$DistDir\SecureFace-Access-$Version-Complete.zip"
Compress-Archive -Path $AppDir -DestinationPath $ZipPath -Force

Write-Host ""
Write-Host "===============================================" -ForegroundColor Green
Write-Host "  DISTRIBUTION PACKAGE CREATED SUCCESSFULLY" -ForegroundColor Green
Write-Host "===============================================" -ForegroundColor Green
Write-Host "Package location: $ZipPath" -ForegroundColor White
Write-Host "Application directory: $AppDir" -ForegroundColor White
Write-Host ""
Write-Host "To test the application:" -ForegroundColor Yellow
Write-Host "1. Navigate to: $AppDir" -ForegroundColor White  
Write-Host "2. Double-click: Start-SecureFace.bat" -ForegroundColor White
Write-Host ""
Write-Host "Distribution is ready for deployment!" -ForegroundColor Green
