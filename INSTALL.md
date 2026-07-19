# FacialRecognizationAttendanceSystem - Installation Guide

## Prerequisites Installation

### 1. Install Java Development Kit (JDK 11 or higher)

**Windows:**
1. Download JDK from [Oracle](https://www.oracle.com/java/technologies/javase-jdk11-downloads.html)
2. Run the installer and follow instructions
3. Add Java to PATH:
   - Open System Properties → Advanced → Environment Variables
   - Add `JAVA_HOME` variable pointing to JDK installation folder
   - Add `%JAVA_HOME%\bin` to the PATH variable

**Verify Installation:**
```cmd
java -version
javac -version
```

### 2. Install Apache Maven

**Windows:**
1. Download Maven from [Apache Maven](https://maven.apache.org/download.cgi)
2. Extract to a folder (e.g., `C:\apache-maven-3.9.5`)
3. Add Maven to PATH:
   - Add `MAVEN_HOME` variable pointing to Maven folder
   - Add `%MAVEN_HOME%\bin` to the PATH variable

**Verify Installation:**
```cmd
mvn -version
```

### 3. Install Visual Studio Code (Optional but Recommended)

1. Download from [VS Code](https://code.visualstudio.com/)
2. Install the following extensions:
   - Extension Pack for Java
   - JavaFX Support

## Project Setup

### Method 1: Using Batch Scripts (Windows)

1. **Build the project:**
   ```cmd
   build.bat
   ```

2. **Run the application:**
   ```cmd
   run.bat
   ```

### Method 2: Using Maven Commands

1. **Navigate to project directory:**
   ```cmd
   cd "d:\java\New folder"
   ```

2. **Build the project:**
   ```cmd
   mvn clean compile
   ```

3. **Run the application:**
   ```cmd
   mvn javafx:run
   ```

### Method 3: Using VS Code

1. Open the project folder in VS Code
2. Use Ctrl+Shift+P and type "Tasks: Run Task"
3. Select "Build FacialRecognizationAttendanceSystem"
4. Use F5 to run with debugging

## Webcam Setup

### Windows Camera Permissions
1. Go to Settings → Privacy → Camera
2. Ensure "Allow apps to access your camera" is enabled
3. Make sure no other applications are using the camera

### Camera Troubleshooting
- **Camera not detected**: Check Device Manager for camera drivers
- **Access denied**: Close other applications using the camera
- **Poor image quality**: Clean camera lens and improve lighting

## First Run Configuration

### 1. Database Initialization
- The application automatically creates `facialrecognizationattendancesystem.db` on first run
- No manual database setup required

### 2. Create Logs Directory
- The `logs/` directory is created automatically
- Check logs for troubleshooting information

### 3. Security Key Generation
- Encryption keys are generated automatically on first run
- Keys are stored securely in `security.key`

## Testing the Installation

### 1. Launch Application
```cmd
run.bat
```

### 2. Verify Components
- ✅ Camera feed displays in the main window
- ✅ "Scan Face" and "Enroll New User" buttons are enabled
- ✅ Status shows "Ready" or face detection count

### 3. Enroll Test User
1. Click "Enroll New User"
2. Enter test data:
   - Name: "Test User"
   - ID: "TEST001"
3. Position face in camera and submit

### 4. Test Recognition
1. Click "Scan Face"
2. System should recognize the enrolled user
3. Check activity log for authentication attempt

## Common Installation Issues

### Java Not Found
```
Error: Java is not installed or not in PATH
```
**Solution:** Install JDK and add to PATH (see Prerequisites)

### Maven Not Found
```
Error: Maven is not installed or not in PATH
```
**Solution:** Install Maven and add to PATH (see Prerequisites)

### JavaFX Runtime Error
```
Error: JavaFX runtime components are missing
```
**Solution:** The project includes JavaFX dependencies, but ensure you're using JDK 11+

### OpenCV Library Error
```
Error: Could not load OpenCV native library
```
**Solution:** Maven should download JavaCV automatically. If not, check internet connection and proxy settings.

### Camera Access Error
```
Error: No webcam detected
```
**Solution:** 
- Check camera connections
- Verify camera permissions
- Close other applications using the camera
- Restart the computer if necessary

### Database Connection Error
```
Error: Failed to connect to database
```
**Solution:**
- Ensure write permissions in the project directory
- Check that the `facialrecognizationattendancesystem.db` file is not locked by another process

## Performance Optimization

### System Requirements
- **RAM:** 4GB minimum, 8GB recommended
- **CPU:** Multi-core processor recommended
- **Storage:** SSD recommended for faster database operations
- **Camera:** HD webcam for better recognition accuracy

### JVM Tuning
For better performance, add these JVM arguments:
```
-Xmx2g -XX:+UseG1GC -XX:+UseStringDeduplication
```

## Security Considerations

### File Permissions
- Ensure proper file permissions on database and key files
- Restrict access to the application directory
- Regular backups of user data and encryption keys

### Network Security
- The application runs locally and doesn't require network access
- No external connections are made during normal operation
- All data is stored locally and encrypted

## Getting Help

### Log Files
Check these files for troubleshooting:
 - `logs/facialrecognizationattendancesystem.log` - General application logs
- `logs/security.log` - Security-related events

### Support Resources
1. Check the README.md for detailed documentation
2. Review the SETUP.md for quick start guide
3. Examine log files for specific error messages
4. Verify all prerequisites are properly installed

### Development Environment
For development or customization:
1. Use VS Code with Java extensions
2. Enable detailed logging by changing log level to DEBUG
3. Use the built-in debugger for troubleshooting
4. Run tests with `mvn test`
