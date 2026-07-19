# FacialRecognizationAttendanceSystem - Sample Data Setup

## Quick Start Guide

### 1. Initial Setup
1. Build the project: `mvn clean compile`
2. Run the application: `mvn javafx:run`
3. The system will automatically create the database on first run

### 2. Enroll Test Users
1. Click "Enroll New User" button
2. Enter sample user data:
   - Name: "John Doe"
   - User ID: "MKCE001"
3. Position face clearly in camera and submit

### 3. Test Authentication
1. Click "Scan Face" to test recognition
2. Check the activity log for authentication attempts

## Sample Configuration

### Recognition Threshold
- Default: 100.0 (adjust in MainController.java)
- Lower values = stricter recognition
- Higher values = more permissive recognition

### Database Schema
The application automatically creates these tables:
- `users`: User profiles and face template references
- `auth_logs`: Authentication attempt history

### Logging Levels
- DEBUG: Detailed operation logging
- INFO: General application events
- WARN: Potential issues
- ERROR: Critical errors

## Troubleshooting

### Common Setup Issues
1. **Maven build fails**: Ensure Java 11+ is installed
2. **JavaFX runtime error**: Add JavaFX modules to VM options
3. **OpenCV not found**: Verify JavaCV dependencies are downloaded
4. **Webcam not detected**: Check camera permissions and connections

### Performance Tips
1. Use good lighting for better face detection
2. Keep only one person in camera frame during enrollment/recognition
3. Allow the camera to warm up before first use
4. Clean the camera lens if recognition quality is poor

### Development Notes
- The face recognition model is trained locally and saved as `face_model.yml`
- Face templates are encrypted and stored in the database
- All authentication attempts are logged for security auditing
- The application supports multiple users with unique IDs
