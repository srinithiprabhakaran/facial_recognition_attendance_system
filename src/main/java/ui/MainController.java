package ui;

import core.FaceRecognitionEngine;
import core.WebcamManager;
import storage.User;
import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ListView;
import javafx.scene.control.ProgressIndicator;
import javafx.scene.control.TextField;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.image.WritableImage;
import javafx.scene.layout.VBox;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.bytedeco.opencv.opencv_core.Mat;
import org.bytedeco.javacv.Frame;
import org.bytedeco.javacv.JavaFXFrameConverter;
import org.bytedeco.javacv.OpenCVFrameConverter;

import java.util.Timer;
import java.util.TimerTask;
import java.util.List;
import java.nio.ByteBuffer;

public class MainController {

    @FXML
    private ImageView webcamImageView;

    @FXML
    private Label statusLabel;

    @FXML
    private Label userInfoLabel;

    @FXML
    private Button scanButton;

    @FXML
    private Button enrollButton;

    @FXML
    private VBox enrollContainer;

    @FXML
    private TextField enrollNameField;

    @FXML
    private TextField enrollIdField;

    @FXML
    private ListView<String> logListView;

    @FXML
    private ProgressIndicator progressIndicator;

    private static final Logger logger = LogManager.getLogger(MainController.class);
    private FaceRecognitionEngine faceRecognitionEngine;
    private WebcamManager webcamManager;
    private Timer cameraTimer;
    private final OpenCVFrameConverter.ToMat matConverter = new OpenCVFrameConverter.ToMat();
    private final JavaFXFrameConverter javaFXConverter = new JavaFXFrameConverter();

    @FXML
    public void initialize() {
        try {
            statusLabel.setText("Initializing face recognition...");
            faceRecognitionEngine = new FaceRecognitionEngine();
            
            // Try to initialize webcam
            try {
                faceRecognitionEngine.initialize();
                statusLabel.setText("Ready - Face recognition enabled");
                if (userInfoLabel != null) {
                    userInfoLabel.setText("Camera ready for face recognition");
                }
                if (logListView != null) {
                    logListView.getItems().add("System initialized successfully");
                    logListView.getItems().add("Face recognition engine loaded");
                    logListView.getItems().add("Camera ready for authentication");
                }
                
                // Start a simple camera test to verify it works
                startCameraPreview();
                
            } catch (Exception cameraError) {
                statusLabel.setText("Ready - Camera unavailable");
                if (userInfoLabel != null) {
                    userInfoLabel.setText("Face recognition ready (camera offline)");
                }
                if (logListView != null) {
                    logListView.getItems().add("System initialized");
                    logListView.getItems().add("Warning: Camera not accessible");
                    logListView.getItems().add("Check camera permissions and connections");
                }
                System.err.println("Camera initialization failed: " + cameraError.getMessage());
            }
            
        } catch (Exception e) {
            statusLabel.setText("Face recognition initialization failed: " + e.getMessage());
            if (userInfoLabel != null) {
                userInfoLabel.setText("System error - please restart");
            }
            System.err.println("Face recognition error: " + e.getMessage());
        }
    }
    
    /**
     * Start a simple camera preview to show the feed is working
     */
    private void startCameraPreview() {
        // Update status
        Platform.runLater(() -> {
            if (userInfoLabel != null) {
                userInfoLabel.setText("Starting camera feed...");
            }
            if (logListView != null) {
                logListView.getItems().add("Camera preview starting");
            }
        });
        
        // Start camera feed display
        cameraTimer = new Timer();
        cameraTimer.scheduleAtFixedRate(new TimerTask() {
            @Override
            public void run() {
                try {
                    Mat frame = faceRecognitionEngine.captureFrame();
                    if (frame != null && !frame.empty()) {
                        logger.debug("Captured frame: {}x{}", frame.cols(), frame.rows());
                        
                        // Convert Mat to JavaFX Image and display
                        Frame javaFrame = matConverter.convert(frame);
                        if (javaFrame != null) {
                            Image fxImage = javaFXConverter.convert(javaFrame);
                            if (fxImage != null) {
                                Platform.runLater(() -> {
                                    if (webcamImageView != null) {
                                        webcamImageView.setImage(fxImage);
                                        logger.debug("Image set to webcamImageView: {}x{}", fxImage.getWidth(), fxImage.getHeight());
                                        
                                        // Update status on first successful frame
                                        if (userInfoLabel != null) {
                                            userInfoLabel.setText("Camera feed active - Ready for scanning");
                                        }
                                    }
                                });
                            } else {
                                logger.warn("Failed to convert frame to JavaFX Image");
                            }
                        } else {
                            logger.warn("Failed to convert Mat to Frame");
                        }
                        
                        // Clean up the frame
                        frame.release();
                    } else {
                        logger.warn("Captured frame is null or empty");
                    }
                } catch (Exception e) {
                    // Log error but don't spam the console
                    logger.debug("Camera preview frame error: {}", e.getMessage());
                }
            }
        }, 0, 100); // Update every 100ms for smooth video
    }

    @FXML
    public void handleScanFace() {
        if (faceRecognitionEngine == null) {
            statusLabel.setText("Face recognition not available");
            return;
        }
        
        statusLabel.setText("Scanning face...");
        if (progressIndicator != null) {
            progressIndicator.setVisible(true);
        }
        
        new Thread(() -> {
            try {
                // Wait a moment for camera to stabilize
                Thread.sleep(500);
                
                // Capture frame for scanning (separate from preview)
                Mat scanFrame = null;
                final Exception[] lastError = {null};
                
                for (int attempt = 0; attempt < 3; attempt++) {
                    try {
                        scanFrame = faceRecognitionEngine.captureFrame();
                        if (scanFrame != null && !scanFrame.empty()) {
                            // Verify frame dimensions
                            if (scanFrame.cols() > 0 && scanFrame.rows() > 0) {
                                break;
                            }
                        }
                        Thread.sleep(200); // Wait between attempts
                    } catch (Exception e) {
                        lastError[0] = e;
                        System.err.println("Frame capture attempt " + (attempt + 1) + " failed: " + e.getMessage());
                    }
                }
                
                if (scanFrame == null || scanFrame.empty()) {
                    Platform.runLater(() -> {
                        statusLabel.setText("Error: Could not capture camera frame");
                        userInfoLabel.setText("Camera capture failed - please try again");
                        if (progressIndicator != null) {
                            progressIndicator.setVisible(false);
                        }
                        if (logListView != null) {
                            String errorMsg = lastError[0] != null ? lastError[0].getMessage() : "Unknown error";
                            logListView.getItems().add("Scan failed: " + errorMsg);
                        }
                    });
                    return;
                }
                
                // Try face detection and recognition
                try {
                    String result = faceRecognitionEngine.recognizeFace(scanFrame);
                    Platform.runLater(() -> {
                        if (result != null && !result.trim().isEmpty()) {
                            statusLabel.setText("Face recognized: " + result);
                            userInfoLabel.setText("Access granted for: " + result);
                            if (logListView != null) {
                                logListView.getItems().add("Access granted: " + result);
                            }
                        } else {
                            statusLabel.setText("Face not recognized");
                            userInfoLabel.setText("Access denied - face not in database");
                            if (logListView != null) {
                                logListView.getItems().add("Face scan completed: Not recognized");
                            }
                        }
                        if (progressIndicator != null) {
                            progressIndicator.setVisible(false);
                        }
                    });
                } catch (Exception recognitionError) {
                    Platform.runLater(() -> {
                        statusLabel.setText("Recognition failed");
                        userInfoLabel.setText("Error during face analysis");
                        if (logListView != null) {
                            logListView.getItems().add("Recognition error: " + recognitionError.getMessage());
                        }
                        if (progressIndicator != null) {
                            progressIndicator.setVisible(false);
                        }
                    });
                    System.err.println("Face recognition error: " + recognitionError.getMessage());
                }
                
            } catch (Exception e) {
                Platform.runLater(() -> {
                    statusLabel.setText("Scan failed - please try again");
                    userInfoLabel.setText("Error: " + e.getMessage());
                    if (logListView != null) {
                        logListView.getItems().add("Scan error: " + e.getMessage());
                    }
                    if (progressIndicator != null) {
                        progressIndicator.setVisible(false);
                    }
                });
                System.err.println("Face scanning error: " + e.getMessage());
                e.printStackTrace();
            }
        }).start();
    }

    @FXML
    public void handleEnrollUser() {
        statusLabel.setText("Opening enrollment form...");
        if (enrollContainer != null) {
            enrollContainer.setVisible(true);
        }
        if (logListView != null) {
            logListView.getItems().add("Enrollment form opened");
        }
    }

    @FXML
    public void handleEnrollSubmit() {
        String name = enrollNameField.getText().trim();
        String userId = enrollIdField.getText().trim();
        
        // Enhanced validation
        if (name.isEmpty() || userId.isEmpty()) {
            statusLabel.setText("Please fill all enrollment fields");
            addToActivityLog("Enrollment failed: Missing required fields");
            return;
        }
        
        if (name.length() < 2) {
            statusLabel.setText("Name must be at least 2 characters long");
            addToActivityLog("Enrollment failed: Invalid name format");
            return;
        }
        
        if (userId.length() < 3) {
            statusLabel.setText("User ID must be at least 3 characters long");
            addToActivityLog("Enrollment failed: Invalid user ID format");
            return;
        }
        
        if (faceRecognitionEngine == null) {
            statusLabel.setText("Face recognition not available");
            addToActivityLog("Enrollment failed: Face recognition engine not available");
            return;
        }
        
        statusLabel.setText("Capturing face for enrollment...");
        if (progressIndicator != null) {
            progressIndicator.setVisible(true);
        }
        
        // Perform enrollment in background thread
        new Thread(() -> {
            try {
                logger.info("Starting enrollment for user: {} (ID: {})", name, userId);
                
                // Capture multiple frames to get the best one
                Mat bestFrame = null;
                int maxFaces = 0;
                
                for (int attempt = 0; attempt < 5; attempt++) {
                    Thread.sleep(200); // Allow camera to stabilize
                    
                    Mat frame = faceRecognitionEngine.captureFrame();
                    if (frame != null && !frame.empty()) {
                        // Count faces in this frame
                        List<org.bytedeco.opencv.opencv_core.Rect> faces = faceRecognitionEngine.detectFaces(frame);
                        
                        logger.debug("Attempt {}: Captured frame {}x{}, detected {} faces", 
                            attempt + 1, frame.cols(), frame.rows(), faces.size());
                        
                        if (faces.size() > maxFaces) {
                            if (bestFrame != null) {
                                bestFrame.release(); // Clean up previous best frame
                            }
                            bestFrame = frame.clone();
                            maxFaces = faces.size();
                        }
                        
                        frame.release(); // Clean up the original frame
                        
                        if (maxFaces > 0) {
                            break; // Found at least one face, can proceed
                        }
                    } else {
                        logger.warn("Attempt {}: Failed to capture frame", attempt + 1);
                    }
                }
                
                if (bestFrame == null || maxFaces == 0) {
                    Platform.runLater(() -> {
                        statusLabel.setText("Enrollment failed - no face detected");
                        addToActivityLog("Enrollment failed for: " + name + " - No face detected in camera");
                        if (progressIndicator != null) {
                            progressIndicator.setVisible(false);
                        }
                    });
                    return;
                }
                
                logger.info("Best frame selected with {} face(s) for user: {}", maxFaces, name);
                
                // Create user object
                User newUser = new User();
                newUser.setName(name);
                newUser.setUserId(userId);
                newUser.setCreatedAt(java.time.LocalDateTime.now());
                
                // Attempt enrollment
                boolean enrollmentSuccess = faceRecognitionEngine.enrollUser(newUser, bestFrame);
                
                // Clean up the best frame
                bestFrame.release();
                
                Platform.runLater(() -> {
                    if (enrollmentSuccess) {
                        statusLabel.setText("User enrolled successfully!");
                        addToActivityLog("New user enrolled: " + name + " (ID: " + newUser.getUserId() + ")");
                        
                        // Clear form
                        enrollNameField.clear();
                        enrollIdField.clear();
                        
                        // Hide enrollment form
                        if (enrollContainer != null) {
                            enrollContainer.setVisible(false);
                        }
                    } else {
                        statusLabel.setText("Enrollment failed - please try again");
                        addToActivityLog("Enrollment failed for: " + name + " - Processing error");
                    }
                    
                    if (progressIndicator != null) {
                        progressIndicator.setVisible(false);
                    }
                });
                
            } catch (Exception e) {
                logger.error("Error during enrollment process for user: {} (ID: {})", name, userId, e);
                Platform.runLater(() -> {
                    statusLabel.setText("Enrollment failed - system error");
                    addToActivityLog("Enrollment failed for: " + name + " - System error: " + e.getMessage());
                    if (progressIndicator != null) {
                        progressIndicator.setVisible(false);
                    }
                });
            }
        }).start();
    }
    
    /**
     * Cleanup method to stop camera feed and release resources
     */
    public void cleanup() {
        if (cameraTimer != null) {
            cameraTimer.cancel();
            cameraTimer = null;
        }
        if (faceRecognitionEngine != null) {
            faceRecognitionEngine.cleanup();
        }
    }

    /**
     * Add message to activity log
     */
    private void addToActivityLog(String message) {
        if (logListView != null) {
            Platform.runLater(() -> {
                logListView.getItems().add(message);
                // Scroll to the bottom to show the latest entry
                logListView.scrollTo(logListView.getItems().size() - 1);
            });
        }
    }
}