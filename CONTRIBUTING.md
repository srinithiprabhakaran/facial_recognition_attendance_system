# Contributing to FacialRecognizationAttendanceSystem

🎉 First off, thanks for taking the time to contribute! 🎉

The following is a set of guidelines for contributing to FacialRecognizationAttendanceSystem. These are mostly guidelines, not rules. Use your best judgment, and feel free to propose changes to this document in a pull request.

## Table of Contents

- [Code of Conduct](#code-of-conduct)
- [What Should I Know Before I Get Started?](#what-should-i-know-before-i-get-started)
- [How Can I Contribute?](#how-can-i-contribute)
- [Style Guidelines](#style-guidelines)
- [Development Setup](#development-setup)

## Code of Conduct

This project and everyone participating in it is governed by our Code of Conduct. By participating, you are expected to uphold this code.

## What Should I Know Before I Get Started?

### Project Architecture

FacialRecognizationAttendanceSystem is structured around several key modules:

- **Core Module** (`core/`): Face recognition engine and camera management
- **UI Module** (`ui/`): JavaFX controllers and interface logic
- **Security Module** (`security/`): Encryption and security utilities
- **Storage Module** (`storage/`): Database management and data models

### Technology Stack

- **Java 11+**: Primary programming language
- **JavaFX 11+**: Desktop UI framework
- **OpenCV 4.6.0**: Computer vision and face recognition
- **SQLite**: Local database storage
- **Maven**: Build and dependency management

## How Can I Contribute?

### Reporting Bugs

Before creating bug reports, please check the existing issues as you might find that the bug has already been reported. When you create a bug report, please include as many details as possible:

- **Use a clear and descriptive title**
- **Describe the exact steps to reproduce the problem**
- **Provide specific examples to demonstrate the steps**
- **Describe the behavior you observed after following the steps**
- **Explain which behavior you expected to see instead**
- **Include screenshots if applicable**
- **Include relevant log files from the `logs/` directory**

### Suggesting Enhancements

Enhancement suggestions are welcome! When creating an enhancement suggestion:

- **Use a clear and descriptive title**
- **Provide a detailed description of the suggested enhancement**
- **Explain why this enhancement would be useful**
- **Include mockups or examples if applicable**

### Pull Requests

1. **Fork the repository** and create your branch from `main`
2. **Follow the coding standards** outlined in this document
3. **Add tests** for any new functionality
4. **Ensure all tests pass** with `mvn test`
5. **Update documentation** as needed
6. **Create a pull request** with a clear title and description

## Style Guidelines

### Java Code Style

Follow the existing code style in the project, which is based on standard Java conventions:

#### Naming Conventions
- **Classes**: PascalCase (e.g., `FaceRecognitionEngine`)
- **Methods and Variables**: camelCase (e.g., `recognizeFace()`, `userName`)
- **Constants**: UPPER_SNAKE_CASE (e.g., `RECOGNITION_THRESHOLD`)
- **Packages**: lowercase with dots (e.g., `core.recognition`)

#### Code Structure
```java
public class ExampleClass {
    // Constants first
    private static final double THRESHOLD = 100.0;
    
    // Instance variables
    private String userName;
    private boolean isActive;
    
    // Constructors
    public ExampleClass(String userName) {
        this.userName = userName;
        this.isActive = true;
    }
    
    // Public methods
    public boolean performAction() {
        // Implementation
        return true;
    }
    
    // Private methods
    private void helperMethod() {
        // Implementation
    }
}
```

#### Documentation
- **Add JavaDoc comments** for all public methods and classes
- **Include parameter descriptions** and return value documentation
- **Document any exceptions** that might be thrown

```java
/**
 * Recognizes a face from the provided image.
 * 
 * @param image the input image containing a face
 * @param threshold the recognition confidence threshold
 * @return recognition result containing user information, or null if no match
 * @throws IllegalArgumentException if image is null or invalid
 */
public RecognitionResult recognizeFace(Mat image, double threshold) {
    // Implementation
}
```

### Security Guidelines

When contributing code that handles sensitive data:

- **Use prepared statements** for all database queries
- **Encrypt sensitive data** using the existing `EncryptionManager`
- **Never log sensitive information** (passwords, biometric data)
- **Validate all input data** before processing
- **Handle errors gracefully** without exposing internal details

### UI Guidelines

For JavaFX UI contributions:

- **Use FXML files** for layouts instead of programmatic UI creation
- **Apply consistent styling** using the existing CSS
- **Use proper event handling** with `@FXML` annotations
- **Update UI from background threads** using `Platform.runLater()`
- **Follow Material Design principles** for visual consistency

### Testing

- **Write unit tests** for all new functionality
- **Mock external dependencies** (camera, database) in tests
- **Test error scenarios** and edge cases
- **Use meaningful test names** that describe what is being tested
- **Maintain good test coverage** for critical components

```java
@Test
public void testFaceRecognition_WithValidImage_ReturnsCorrectUser() {
    // Given
    Mat testImage = loadTestImage("valid_face.jpg");
    
    // When
    RecognitionResult result = faceEngine.recognizeFace(testImage, 100.0);
    
    // Then
    assertNotNull(result);
    assertEquals("testuser", result.getUserId());
}
```

## Development Setup

### Prerequisites

1. **Java Development Kit 11+**
2. **Maven 3.6+**
3. **Git**
4. **IDE** (IntelliJ IDEA recommended)

### Setup Steps

1. **Clone your fork**:
   ```bash
   git clone https://github.com/yourusername/facialrecognizationattendancesystem.git
   cd facialrecognizationattendancesystem
   ```

2. **Install dependencies**:
   ```bash
   mvn clean install
   ```

3. **Run the application**:
   ```bash
   mvn javafx:run
   # OR use the launcher script
   ./run-direct-javafx.bat
   ```

4. **Run tests**:
   ```bash
   mvn test
   ```

### Development Workflow

1. **Create a feature branch**:
   ```bash
   git checkout -b feature/your-feature-name
   ```

2. **Make your changes** following the style guidelines

3. **Test your changes**:
   ```bash
   mvn clean test
   ./run-direct-javafx.bat  # Test the application manually
   ```

4. **Commit your changes**:
   ```bash
   git add .
   git commit -m "Add feature: your feature description"
   ```

5. **Push to your fork**:
   ```bash
   git push origin feature/your-feature-name
   ```

6. **Create a pull request** on GitHub

## Areas for Contribution

We especially welcome contributions in these areas:

### 🚀 New Features
- Multi-factor authentication
- Advanced anti-spoofing measures
- REST API for integration
- Mobile app companion
- Improved face detection algorithms

### 🎨 UI/UX Improvements
- Theme system (dark mode, light mode)
- Better responsive design
- Accessibility improvements
- Animation and transitions

### 🔒 Security Enhancements
- Additional encryption options
- Audit trail improvements
- Role-based access control
- Integration with enterprise security systems

### 📱 Platform Support
- Android application
- iOS application
- Web-based interface
- Linux ARM support

### 📚 Documentation
- User guides and tutorials
- Developer documentation
- Video demonstrations
- Translation to other languages

### ⚡ Performance
- Face recognition optimization
- Memory usage improvements
- Startup time reduction
- Database query optimization

## Getting Help

If you need help with your contribution:

- 📖 Check the [Wiki](https://github.com/yourusername/facialrecognizationattendancesystem/wiki)
- 💬 Start a [Discussion](https://github.com/yourusername/facialrecognizationattendancesystem/discussions)
- 🐛 Create an [Issue](https://github.com/yourusername/facialrecognizationattendancesystem/issues) for bugs
- 📧 Contact the maintainers directly for security-related issues

## Recognition

Contributors will be recognized in the project's README and release notes. Significant contributions may result in being added as a project maintainer.

Thank you for contributing to FacialRecognizationAttendanceSystem! 🙏
