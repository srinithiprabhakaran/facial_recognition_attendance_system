@echo off
echo.
echo ========================================
echo   FacialRecognizationAttendanceSystem - PATH Setup Helper
echo ========================================
echo.
echo This script will help you verify your Java and Maven installation
echo and provide guidance for setting up the PATH environment variable.
echo.

REM Check if Java is in PATH
echo [1/2] Checking Java installation...
java -version >nul 2>&1
if errorlevel 1 (
    echo   ❌ Java not found in PATH
    echo.
    echo   Java JDK installation steps:
    echo   1. Find your Java installation directory (usually in C:\Program Files\Java\)
    echo   2. Look for a folder like 'jdk-11.x.x' or 'jdk-17.x.x'
    echo   3. Add the 'bin' folder to your PATH (e.g., C:\Program Files\Java\jdk-11.0.19\bin)
    echo.
    
    REM Try to find Java installation
    echo   Searching for Java installations...
    if exist "C:\Program Files\Java\" (
        echo   Found Java directory: C:\Program Files\Java\
        dir "C:\Program Files\Java\" /b
    ) else if exist "C:\Program Files\OpenJDK\" (
        echo   Found OpenJDK directory: C:\Program Files\OpenJDK\
        dir "C:\Program Files\OpenJDK\" /b
    ) else (
        echo   No Java installation found in common locations
        echo   Please verify Java JDK 11+ is installed
    )
    echo.
) else (
    echo   ✅ Java found and working
    java -version
)

echo.
echo [2/2] Checking Maven installation...
mvn -version >nul 2>&1
if errorlevel 1 (
    echo   ❌ Maven not found in PATH
    echo.
    echo   Maven installation steps:
    echo   1. Download Maven from: https://maven.apache.org/download.cgi
    echo   2. Extract to a folder like C:\apache-maven-3.9.5
    echo   3. Add the 'bin' folder to your PATH (e.g., C:\apache-maven-3.9.5\bin)
    echo.
    
    REM Try to find Maven installation
    echo   Searching for Maven installations...
    if exist "C:\apache-maven*" (
        echo   Found Maven directory:
        dir C:\apache-maven* /b
    ) else (
        echo   No Maven installation found
        echo   Please download and extract Maven
    )
    echo.
) else (
    echo   ✅ Maven found and working
    mvn -version
)

echo.
echo ========================================
echo   How to Add to Windows PATH:
echo ========================================
echo.
echo 1. Press Win + X and select 'System'
echo 2. Click 'Advanced system settings'
echo 3. Click 'Environment Variables'
echo 4. Under 'System Variables', find and select 'Path'
echo 5. Click 'Edit' then 'New'
echo 6. Add these paths (adjust to your installation):
echo    - For Java: C:\Program Files\Java\jdk-11.x.x\bin
echo    - For Maven: C:\apache-maven-3.x.x\bin
echo 7. Click 'OK' to save
echo 8. Open a NEW PowerShell/Command Prompt window
echo 9. Run this script again to verify
echo.
echo ========================================
echo   Alternative Quick Test:
echo ========================================
echo.
echo If you know where Java and Maven are installed, you can test directly:
echo.
echo Example commands (adjust paths to your installation):
echo "C:\Program Files\Java\jdk-11.0.19\bin\java.exe" -version
echo "C:\apache-maven-3.9.5\bin\mvn.cmd" -version
echo.

pause
