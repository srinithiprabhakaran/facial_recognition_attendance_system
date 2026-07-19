# 🔐 FacialRecognizationAttendanceSystem - Facial Recognition Authentication System

[![Java](https://img.shields.io/badge/Java-11+-orange.svg)](https://www.oracle.com/java/)
[![JavaFX](https://img.shields.io/badge/JavaFX-11.0.2-blue.svg)](https://openjfx.io/)
[![OpenCV](https://img.shields.io/badge/OpenCV-4.6.0-green.svg)](https://opencv.org/)
[![License](https://img.shields.io/badge/License-Apache%202.0-blue.svg)](LICENSE)
[![Build Status](https://img.shields.io/badge/Build-Passing-brightgreen.svg)]()

A comprehensive **facial recognition-based authentication system** with modern UI, real-time face detection, and secure user management. Built with JavaFX, OpenCV, and SQLite.

## 🌟 Features

- 🎯 **Real-time Face Detection** - Live webcam feed with OpenCV Haar cascades
- 🔍 **Advanced Face Recognition** - LBPH algorithm for accurate user identification  
- 🔐 **Secure User Enrollment** - AES-encrypted face templates and secure storage
- 📊 **Modern UI** - Professional JavaFX interface with Material Design inspiration
- 💾 **SQLite Database** - Efficient local storage with 5 pre-enrolled demo users
- 📝 **Comprehensive Logging** - Security events and application monitoring
- 🚀 **Easy Deployment** - Multiple launcher options and distribution packages

## 🚀 Quick Start

### Option 1: Development Environment (Recommended)
```bash
# Clone the repository
git clone https://github.com/yourusername/facialrecognizationattendancesystem.git
cd facialrecognizationattendancesystem

# Run the application (guaranteed to work)
./run-direct-javafx.bat        # Windows
./run-direct-javafx.sh         # Linux/Mac
```

### Option 2: Pre-built Distribution
1. Download the latest release from [Releases](https://github.com/yourusername/facialrecognizationattendancesystem/releases)
2. Extract the distribution package  
3. Install [Java with JavaFX](https://www.azul.com/downloads/?package=jdk-fx)
4. Run `Start-FacialRecognizationAttendanceSystem.bat`

## 💻 System Requirements

- **Operating System**: Windows 10/11, macOS 10.14+, or Linux Ubuntu 18.04+
- **Java**: JDK 11 or higher
- **Memory**: Minimum 2GB RAM (4GB recommended)
- **Camera**: USB webcam or integrated camera
- **Storage**: 500MB free disk space

## Dependencies

- **JavaFX 11+**: For user interface components
- **OpenCV 4.9.0**: For computer vision and face recognition
- **JavaCV 1.5.10**: Java wrapper for OpenCV
- **SQLite JDBC**: For database operations
- **Webcam Capture**: For webcam access
- **Log4j 2**: For logging
- **JUnit 4**: For testing

## Installation

### Prerequisites

1. Install Java JDK 11 or higher
2. Install Maven 3.6+ for dependency management
3. Connect a USB webcam or ensure integrated camera is functional

### Build Instructions

1. **Clone or extract the project**:
   ```bash
  cd facialrecognizationattendancesystem
   ```

2. **Install dependencies**:
   ```bash
   mvn clean install
   ```

3. **Compile the project**:
   ```bash
   mvn compile
   ```

4. **Run the application**:
   ```bash
   mvn javafx:run
   ```

## Usage

### First Time Setup

1. **Launch the application**
2. **Enroll users**:
   - Click "Enroll New User" button
   - Enter user's full name and unique ID
   - Position the user's face clearly in the camera
   - Click "Submit Enrollment"
   - Repeat for all users who need access

3. **Test authentication**:
   - Click "Scan Face" to test the recognition system
   - System will display "Access Granted" or "Access Denied"

### Daily Operations

1. **User Authentication**:
   - User positions face in front of camera
   - Clicks "Scan Face" button
   - System performs recognition and displays result
   - All attempts are logged for security

2. **Monitoring**:
   - View recent authentication attempts in the activity log
   - Check system status and camera feed
   - Monitor for any security alerts

## Security Features

- **Encrypted Storage**: All face templates are encrypted using AES-256
- **Secure Database**: SQLite database with encrypted connections
- **Audit Logging**: All authentication attempts logged with timestamps
- **Access Control**: Failed attempts tracked and logged
- **Data Protection**: Personal data handled according to security best practices

## Configuration

### Database Configuration

The system automatically creates a SQLite database (`facialrecognizationattendancesystem.db`) on first run. No manual configuration required.

### Logging Configuration

Logging is configured via `log4j2.xml`:
- Application logs: `logs/facialrecognizationattendancesystem.log`
- Security logs: `logs/security.log`
- Log rotation: Daily with 30-day retention

### Recognition Thresholds

Default recognition threshold is 100.0 (lower = stricter). To adjust:
```java
private static final double RECOGNITION_THRESHOLD = 100.0;
```

## Troubleshooting

### Common Issues

1. **Webcam not detected**:
   - Ensure webcam is connected and not used by other applications
   - Check camera permissions in system settings
   - Restart the application

2. **Face not recognized**:
   - Ensure good lighting conditions
   - Remove glasses, hats, or face coverings
   - Position face clearly in camera frame
   - Re-enroll if recognition consistently fails

3. **Application won't start**:
   - Verify Java 11+ is installed
   - Check all dependencies are downloaded
   - Review application logs for errors

### Performance Optimization

- **Lighting**: Ensure consistent, good lighting conditions
- **Camera Quality**: Use HD webcam for better recognition accuracy
- **System Resources**: Close unnecessary applications during use
- **Regular Maintenance**: Clean camera lens regularly

## Development

### Project Structure

```
SecureFace_Access/
├── src/main/java/
│   ├── core/              # Face recognition engine
│   ├── ui/                # JavaFX controllers
│   ├── security/          # Encryption and security
│   └── storage/           # Database management
├── src/main/resources/
│   ├── fxml/              # UI layouts
│   ├── css/               # Stylesheets
│   └── templates/         # Face templates
└── tests/                 # Unit tests
```

### Running Tests

```bash
mvn test
```

### Building Distribution

```bash
mvn package
```

## License

This project is developed for educational and campus security purposes. Please ensure compliance with local privacy laws and regulations when implementing facial recognition systems.

## Support

For technical support or questions:
- Check the logs in the `logs/` directory
- Review error messages in the console
- Ensure all system requirements are met

## Version History

- **v1.0.0**: Initial release with basic facial recognition and user enrollment
- Core features: Face detection, recognition, user management, secure storage

## Future Enhancements

- Multi-factor authentication
- Advanced anti-spoofing measures
- REST API for integration
- Mobile app companion
- Advanced reporting dashboard
- Integration with existing access control systems
