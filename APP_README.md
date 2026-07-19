# FacialRecognizationAttendanceSystem - Application Distribution

This directory contains the packaged FacialRecognizationAttendanceSystem application.

## What's Included

-- `facialrecognizationattendancesystem-1.0.0.jar` - Main application JAR file
-- `FacialRecognizationAttendanceSystem-Launcher.bat` - Windows launcher script
-- `FacialRecognizationAttendanceSystem-Launcher.sh` - Linux/macOS launcher script (make executable with `chmod +x`)
- `lib/` - Native libraries (OpenCV, OpenBLAS)
- `resources/` - Application resources (UI, CSS, configuration)
-- `facialrecognizationattendancesystem.db` - SQLite database with user data
- `logs/` - Application log files

## System Requirements

- **Java**: Version 11 or higher
- **Operating System**: Windows 10+, macOS 10.14+, or Linux (Ubuntu 18.04+)
- **Memory**: 4GB RAM minimum, 8GB recommended
- **Storage**: 500MB free space
- **Camera**: Built-in or USB webcam
- **Permissions**: Camera access required

## Quick Start

### Windows
1. Double-click `FacialRecognizationAttendanceSystem-Launcher.bat`
2. Allow camera permissions when prompted

### Linux/macOS
1. Open terminal in this directory
2. Run: `chmod +x FacialRecognizationAttendanceSystem-Launcher.sh`
3. Run: `./FacialRecognizationAttendanceSystem-Launcher.sh`
4. Allow camera permissions when prompted

## Features

- **Real-time Face Recognition**: Advanced computer vision-based authentication
- **User Management**: Enroll new users and manage existing profiles
- **Security Logging**: Comprehensive audit trail of access attempts
- **Modern UI**: Responsive, mobile-inspired interface
- **Database Security**: AES-256 encrypted biometric data storage

## Pre-enrolled Test Users

The application comes with several test users:
- Goat (ID: goatli2025)
- Sanjay (ID: 927624BIT093)
- Virat (ID: Goatli18)
- dharshan (ID: 45434567889)
- krishna (ID: 927624bit051)

## Support

For technical support or issues:
1. Check the log files in the `logs/` directory
2. Ensure camera permissions are granted
3. Verify Java version compatibility
4. Review system requirements

## Security Notes

- All biometric data is encrypted with AES-256
- Authentication attempts are logged for audit purposes
- Face templates are stored securely in the local database
- No biometric data is transmitted over networks
