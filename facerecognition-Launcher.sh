#!/bin/bash
echo "Starting FacialRecognizationAttendanceSystem Application..."
echo "==============================================="

# Get the directory where this script is located
SCRIPT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
cd "$SCRIPT_DIR"

# Set the JAR file name
JAR_NAME="facialrecognizationattendancesystem-1.0.0.jar"

# Check if JAR exists
if [ ! -f "$JAR_NAME" ]; then
    echo "ERROR: $JAR_NAME not found!"
    echo "Please make sure you're running this script from the application directory."
    exit 1
fi

# Set native library path
export JAVA_LIBRARY_PATH="$SCRIPT_DIR/lib:$SCRIPT_DIR/lib/x64:$SCRIPT_DIR/lib/x86"

# JavaFX module path
MODULE_PATH="$SCRIPT_DIR/lib"

# Run the application
java -Djava.library.path="$JAVA_LIBRARY_PATH" \
     -Dfile.encoding=UTF-8 \
     --module-path "$MODULE_PATH" \
     --add-modules javafx.controls,javafx.fxml,javafx.swing \
     --add-exports javafx.graphics/com.sun.javafx.application=ALL-UNNAMED \
     --add-exports javafx.base/com.sun.javafx.runtime=ALL-UNNAMED \
     -jar "$JAR_NAME"

if [ $? -ne 0 ]; then
    echo ""
    echo "ERROR: Application failed to start!"
    echo "Please check that:"
    echo "1. Java 11 or higher is installed"
    echo "2. All required files are in the correct location"
    echo "3. You have camera permissions"
    read -p "Press Enter to continue..."
fi
