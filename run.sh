#!/bin/bash

# FacialRecognizationAttendanceSystem Launcher Script for Linux/macOS
# ================================================

echo "FacialRecognizationAttendanceSystem - Facial Recognition System"
echo "============================================="
echo ""

# Function to check if command exists
command_exists() {
    command -v "$1" >/dev/null 2>&1
}

# Check Java installation
echo "Checking Java installation..."
if ! command_exists java; then
    echo "ERROR: Java is not installed or not in PATH"
    echo "Please install Java JDK 11 or higher"
    echo "For Ubuntu/Debian: sudo apt install openjdk-11-jdk"
    echo "For macOS: brew install openjdk@11"
    exit 1
fi

java_version=$(java -version 2>&1 | head -n 1 | cut -d'"' -f2)
echo "Java version: $java_version"

# Check Maven installation
echo "Checking Maven installation..."
if ! command_exists mvn; then
    echo "ERROR: Maven is not installed or not in PATH"
    echo "Please install Apache Maven"
    echo "For Ubuntu/Debian: sudo apt install maven"
    echo "For macOS: brew install maven"
    exit 1
fi

maven_version=$(mvn -version | head -n 1)
echo "Maven version: $maven_version"

# Check if running from correct directory
if [ ! -f "pom.xml" ]; then
    echo "ERROR: pom.xml not found"
    echo "Please run this script from the facialrecognizationattendancesystem project directory"
    exit 1
fi

echo ""
echo "Building project..."
mvn clean compile

if [ $? -ne 0 ]; then
    echo ""
    echo "BUILD FAILED!"
    echo "Please check the error messages above."
    exit 1
fi

echo ""
echo "BUILD SUCCESSFUL!"
echo ""
echo "Starting FacialRecognizationAttendanceSystem..."
mvn javafx:run

if [ $? -ne 0 ]; then
    echo ""
    echo "FAILED TO START APPLICATION!"
    echo ""
    echo "Common issues:"
    echo "1. Make sure your webcam is connected and not in use"
    echo "2. Check camera permissions"
    echo "3. Ensure display server is available (for Linux)"
    echo ""
    echo "Check the console output above for specific error messages."
    exit 1
fi

echo ""
echo "Application closed."
