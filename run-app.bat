@echo off
echo Starting FacialRecognizationAttendanceSystem Application...
echo Setting up environment...

set JAVA_LIBRARY_PATH=%~dp0lib\native
set MAVEN_REPO=%USERPROFILE%\.m2\repository
set JAVAFX_CONTROLS=%MAVEN_REPO%\org\openjfx\javafx-controls\11.0.2\javafx-controls-11.0.2.jar
set JAVAFX_FXML=%MAVEN_REPO%\org\openjfx\javafx-fxml\11.0.2\javafx-fxml-11.0.2.jar
set JAVAFX_BASE=%MAVEN_REPO%\org\openjfx\javafx-base\11.0.2\javafx-base-11.0.2.jar
set JAVAFX_GRAPHICS=%MAVEN_REPO%\org\openjfx\javafx-graphics\11.0.2\javafx-graphics-11.0.2.jar
set CLASSPATH=%~dp0target\classes;%~dp0lib\opencv-4120.jar;%JAVAFX_CONTROLS%;%JAVAFX_FXML%;%JAVAFX_BASE%;%JAVAFX_GRAPHICS%

echo Java Library Path: %JAVA_LIBRARY_PATH%
echo Starting application...

java -Djava.library.path="%JAVA_LIBRARY_PATH%" -cp "%CLASSPATH%" Main

pause
