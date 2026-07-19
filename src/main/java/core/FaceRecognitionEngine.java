package core;

import org.bytedeco.opencv.opencv_core.*;
import org.bytedeco.opencv.opencv_face.*;
import static org.bytedeco.opencv.global.opencv_core.*;
import static org.bytedeco.opencv.global.opencv_imgproc.*;
import static org.bytedeco.opencv.global.opencv_videoio.*;
import org.bytedeco.javacpp.indexer.IntIndexer;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.bytedeco.opencv.opencv_videoio.VideoCapture;
import org.bytedeco.opencv.opencv_objdetect.CascadeClassifier;
import storage.DatabaseManager;
import storage.User;

import java.io.File;
import java.net.URL;
import java.util.List;
import java.util.ArrayList;
import java.util.Map;
import java.util.HashMap;

/**
 * Core facial recognition engine using OpenCV
 * Handles face detection, training, and recognition
 */
public class FaceRecognitionEngine {
    
    private static final Logger logger = LogManager.getLogger(FaceRecognitionEngine.class);
    private static final String HAAR_CASCADE_PATH = "opencv/haarcascade_frontalface_alt.xml";
    private static final String MODEL_PATH = "data/lbph_model.yml";
    
    private CascadeClassifier faceDetector;
    private LBPHFaceRecognizer faceRecognizer;
    private boolean isInitialized = false;
    private VideoCapture videoCapture;
    private Map<Integer, User> enrolledUsers = new HashMap<>();
    private DatabaseManager dbManager;
    
    public FaceRecognitionEngine() {
        this.dbManager = DatabaseManager.getInstance();
        initializeEngine();
        loadEnrolledUsers();
    }
    
    /**
     * Initialize the face recognition engine
     */
    private void initializeEngine() {
        try {
            // Initialize face detector with Haar cascade
            faceDetector = new CascadeClassifier();
            
            // Try multiple cascade file paths
            String[] cascadePaths = {
                "haarcascade_frontalface_alt.xml",
                "src/main/resources/opencv/haarcascade_frontalface_alt.xml",
                "opencv/haarcascade_frontalface_alt.xml",
                "haarcascade_frontalface_default.xml"
            };
            
            boolean loaded = false;
            for (String path : cascadePaths) {
                if (faceDetector.load(path)) {
                    logger.info("Successfully loaded Haar cascade from: " + path);
                    loaded = true;
                    break;
                } else {
                    logger.debug("Failed to load cascade from: " + path);
                }
            }
            
            if (!loaded) {
                throw new RuntimeException("Failed to load Haar cascade classifier from any path");
            }
            
            // Initialize LBPH face recognizer
            faceRecognizer = LBPHFaceRecognizer.create();

            // If a saved model exists from previous runs, try loading it so labels remain consistent
            try {
                loadModel(MODEL_PATH);
            } catch (Exception e) {
                logger.debug("No pre-saved model loaded: {}", e.getMessage());
            }
            
            // Create a simple dummy training to initialize the model
            // This prevents the "model not computed" error
            initializeDummyModel();
            
            isInitialized = true;
            logger.info("Face recognition engine initialized successfully");
            
        } catch (Exception e) {
            logger.error("Failed to initialize face recognition engine", e);
            throw new RuntimeException("Face recognition engine initialization failed", e);
        }
    }
    
    /**
     * Initialize a dummy model to prevent "not computed" errors
     * This creates a minimal training set so the model can make predictions
     */
    private void initializeDummyModel() {
        try {
            // Create a dummy training set with minimal data
            MatVector images = new MatVector(1);
            Mat labels = new Mat(1, 1, CV_32SC1);
            
            // Create a small dummy image (50x50 grayscale)
            Mat dummyImage = new Mat(50, 50, CV_8UC1, new Scalar(128)); // Fill with gray
            
            images.put(0, dummyImage);
            
            // Set label using indexer
            IntIndexer labelIndexer = labels.createIndexer();
            labelIndexer.put(0, 0, 0); // Label 0 for dummy user
            labelIndexer.release();
            
            // Train the model with dummy data
            faceRecognizer.train(images, labels);
            
            logger.info("Dummy model initialized to prevent prediction errors");
            
        } catch (Exception e) {
            logger.warn("Failed to initialize dummy model, recognition may not work: {}", e.getMessage());
        }
    }
    
    /**
     * Detect faces in the given image
     * @param image Input image matrix
     * @return List of detected face rectangles
     */
    /**
     * Enhanced face detection with better preprocessing and validation
     */
    public List<Rect> detectFaces(Mat image) {
        if (!isInitialized) {
            throw new IllegalStateException("Face recognition engine not initialized");
        }
        
        List<Rect> faces = new ArrayList<>();
        
        try {
            if (image == null || image.empty()) {
                logger.warn("Cannot detect faces: input image is null or empty");
                return faces;
            }
            
            // Convert to grayscale for better detection
            Mat grayImage = new Mat();
            if (image.channels() == 3) {
                cvtColor(image, grayImage, COLOR_BGR2GRAY);
            } else {
                grayImage = image.clone();
            }
            
            // Apply histogram equalization to improve contrast
            Mat equalizedImage = new Mat();
            equalizeHist(grayImage, equalizedImage);
            
            // Apply Gaussian blur to reduce noise
            Mat blurredImage = new Mat();
            GaussianBlur(equalizedImage, blurredImage, new Size(3, 3), 0);
            
            // Detect faces with multiple scale factors for better detection
            RectVector faceDetections = new RectVector();
            
            // Use more sensitive detection parameters for better face detection
            faceDetector.detectMultiScale(
                blurredImage, 
                faceDetections,
                1.05,    // Smaller scale factor for better detection
                2,       // Fewer min neighbors for more sensitivity
                0,       // Flags
                new Size(20, 20),  // Smaller min size
                new Size(400, 400) // Larger max size
            );
            
            // If no faces found with strict settings, try more relaxed parameters
            if (faceDetections.size() == 0) {
                logger.debug("No faces found with standard parameters, trying relaxed detection...");
                faceDetector.detectMultiScale(
                    blurredImage, 
                    faceDetections,
                    1.1,     // Standard scale factor
                    1,       // Very few min neighbors
                    0,       // Flags
                    new Size(15, 15),  // Very small min size
                    new Size(500, 500) // Large max size
                );
            }
            
            // Convert to list and validate detections
            for (int i = 0; i < faceDetections.size(); i++) {
                Rect face = new Rect(faceDetections.get(i));
                
                // More lenient face validation - accept smaller faces
                if (face.width() >= 30 && face.height() >= 30) {
                    faces.add(face);
                    logger.debug("Valid face detected: {}x{} at ({}, {})", 
                        face.width(), face.height(), face.x(), face.y());
                } else {
                    logger.debug("Rejected very small face: {}x{}", face.width(), face.height());
                }
            }
            
            logger.info("Detected {} valid faces in image ({}x{} pixels)", 
                faces.size(), image.cols(), image.rows());
            
            // Clean up temporary matrices
            grayImage.release();
            equalizedImage.release();
            blurredImage.release();
            
        } catch (Exception e) {
            logger.error("Error detecting faces: {}", e.getMessage(), e);
        }
        
        return faces;
    }
    
    /**
     * Extract face from image based on detected rectangle
     * @param image Source image
     * @param faceRect Rectangle containing the face
     * @return Cropped face image
     */
    public Mat extractFace(Mat image, Rect faceRect) {
        try {
            // Convert to grayscale
            Mat grayImage = new Mat();
            cvtColor(image, grayImage, COLOR_BGR2GRAY);
            
            // Extract face region
            Mat face = new Mat(grayImage, faceRect);
            
            // Resize to standard size (100x100)
            Mat resizedFace = new Mat();
            resize(face, resizedFace, new Size(100, 100));
            
            return resizedFace;
            
        } catch (Exception e) {
            logger.error("Error extracting face", e);
            return null;
        }
    }
    
    /**
     * Train the face recognizer with labeled images
     * @param images List of face images
     * @param labels Corresponding labels for each image
     */
    public void trainRecognizer(List<Mat> images, List<Integer> labels) {
        if (!isInitialized) {
            throw new IllegalStateException("Face recognition engine not initialized");
        }
        
        try {
            if (images.isEmpty() || labels.isEmpty() || images.size() != labels.size()) {
                throw new IllegalArgumentException("Images and labels must be non-empty and of same size");
            }
            
            // Convert lists to OpenCV format
            MatVector imageVector = new MatVector(images.size());
            for (int i = 0; i < images.size(); i++) {
                imageVector.put(i, images.get(i));
            }
            
            Mat labelsMat = new Mat(labels.size(), 1, CV_32SC1);
            for (int i = 0; i < labels.size(); i++) {
                labelsMat.ptr(i).putInt(labels.get(i));
            }
            
            // Train the recognizer
            faceRecognizer.train(imageVector, labelsMat);
            logger.info("Face recognizer trained with {} images", images.size());
            
        } catch (Exception e) {
            logger.error("Error training face recognizer", e);
            throw new RuntimeException("Failed to train face recognizer", e);
        }
    }
    
    /**
     * Recognize a face and return the predicted label and confidence
     * @param faceImage Face image to recognize
     * @return Recognition result containing label and confidence
     */
    public RecognitionResult recognize(Mat faceImage) {
        if (!isInitialized) {
            throw new IllegalStateException("Face recognition engine not initialized");
        }
        
        try {
            int[] label = new int[1];
            double[] confidence = new double[1];
            
            faceRecognizer.predict(faceImage, label, confidence);
            
            RecognitionResult result = new RecognitionResult(label[0], confidence[0]);
            logger.debug("Recognition result: label={}, confidence={}", result.getLabel(), result.getConfidence());
            
            return result;
            
        } catch (Exception e) {
            logger.error("Error recognizing face", e);
            return new RecognitionResult(-1, Double.MAX_VALUE);
        }
    }
    
    /**
     * Save the trained model to file
     * @param filePath Path to save the model
     */
    public void saveModel(String filePath) {
        try {
            faceRecognizer.save(filePath);
            logger.info("Model saved to: {}", filePath);
        } catch (Exception e) {
            logger.error("Error saving model", e);
        }
    }
    
    /**
     * Load a pre-trained model from file
     * @param filePath Path to the model file
     */
    public void loadModel(String filePath) {
        try {
            if (new File(filePath).exists()) {
                faceRecognizer.read(filePath);
                logger.info("Model loaded from: {}", filePath);
            } else {
                logger.warn("Model file not found: {}", filePath);
            }
        } catch (Exception e) {
            logger.error("Error loading model", e);
        }
    }
    
    /**
     * Initialize the webcam for frame capture
     */
    public void initialize() {
        try {
            logger.info("Initializing webcam...");
            
            // Try different camera indices if the default doesn't work
            for (int i = 0; i < 3; i++) {
                videoCapture = new VideoCapture(i);
                if (videoCapture.isOpened()) {
                    logger.info("Successfully opened camera at index: {}", i);
                    
                    // Set camera properties for better performance
                    videoCapture.set(3, 640);  // CAP_PROP_FRAME_WIDTH
                    videoCapture.set(4, 480);  // CAP_PROP_FRAME_HEIGHT
                    videoCapture.set(5, 30);   // CAP_PROP_FPS
                    videoCapture.set(38, 1);   // CAP_PROP_BUFFERSIZE - Reduce buffer to avoid old frames
                    
                    return;
                }
                videoCapture.release();
            }
            
            logger.error("Failed to open any camera");
            throw new RuntimeException("Failed to open webcam - no cameras available");
            
        } catch (Exception e) {
            logger.error("Error initializing webcam", e);
            throw new RuntimeException("Failed to initialize webcam: " + e.getMessage(), e);
        }
    }
    
    private Mat mockFrame = null;
    
    private Mat createMockFrame() {
        if (mockFrame == null) {
            try {
                // Create a 640x480 BGR image (standard camera resolution)
                mockFrame = new Mat(480, 640, CV_8UC3);
                
                // Fill with gray background using a different approach
                // Create a gray color value
                byte grayValue = (byte) 128;
                
                // Fill the image manually - more reliable than Scalar.all()
                for (int y = 0; y < mockFrame.rows(); y++) {
                    for (int x = 0; x < mockFrame.cols(); x++) {
                        // Set BGR values (Blue, Green, Red)
                        mockFrame.ptr(y, x).put(0, grayValue); // Blue
                        mockFrame.ptr(y, x).put(1, grayValue); // Green  
                        mockFrame.ptr(y, x).put(2, grayValue); // Red
                    }
                }
                
                // Draw a larger, more visible white face rectangle
                int faceX = 220, faceY = 140, faceW = 200, faceH = 200;
                byte whiteValue = (byte) 255;
                
                // Draw white rectangle manually
                for (int y = faceY; y < faceY + faceH && y < mockFrame.rows(); y++) {
                    for (int x = faceX; x < faceX + faceW && x < mockFrame.cols(); x++) {
                        mockFrame.ptr(y, x).put(0, whiteValue); // Blue
                        mockFrame.ptr(y, x).put(1, whiteValue); // Green
                        mockFrame.ptr(y, x).put(2, whiteValue); // Red
                    }
                }
                
                // Draw black eye circles
                byte blackValue = (byte) 0;
                int leftEyeX = 270, leftEyeY = 200, eyeRadius = 15;
                int rightEyeX = 370, rightEyeY = 200;
                
                // Draw left eye
                for (int y = leftEyeY - eyeRadius; y <= leftEyeY + eyeRadius; y++) {
                    for (int x = leftEyeX - eyeRadius; x <= leftEyeX + eyeRadius; x++) {
                        if (x >= 0 && x < mockFrame.cols() && y >= 0 && y < mockFrame.rows()) {
                            int dx = x - leftEyeX;
                            int dy = y - leftEyeY;
                            if (dx * dx + dy * dy <= eyeRadius * eyeRadius) {
                                mockFrame.ptr(y, x).put(0, blackValue);
                                mockFrame.ptr(y, x).put(1, blackValue);
                                mockFrame.ptr(y, x).put(2, blackValue);
                            }
                        }
                    }
                }
                
                // Draw right eye
                for (int y = rightEyeY - eyeRadius; y <= rightEyeY + eyeRadius; y++) {
                    for (int x = rightEyeX - eyeRadius; x <= rightEyeX + eyeRadius; x++) {
                        if (x >= 0 && x < mockFrame.cols() && y >= 0 && y < mockFrame.rows()) {
                            int dx = x - rightEyeX;
                            int dy = y - rightEyeY;
                            if (dx * dx + dy * dy <= eyeRadius * eyeRadius) {
                                mockFrame.ptr(y, x).put(0, blackValue);
                                mockFrame.ptr(y, x).put(1, blackValue);
                                mockFrame.ptr(y, x).put(2, blackValue);
                            }
                        }
                    }
                }
                
                // Draw mouth (simple horizontal line)
                int mouthY = 280, mouthStartX = 280, mouthEndX = 360;
                for (int x = mouthStartX; x <= mouthEndX && x < mockFrame.cols(); x++) {
                    if (mouthY < mockFrame.rows()) {
                        mockFrame.ptr(mouthY, x).put(0, blackValue);
                        mockFrame.ptr(mouthY, x).put(1, blackValue);
                        mockFrame.ptr(mouthY, x).put(2, blackValue);
                    }
                }
                
                logger.info("Mock frame created successfully: {}x{} pixels", mockFrame.cols(), mockFrame.rows());
                
            } catch (Exception e) {
                logger.error("Failed to create mock frame: {}", e.getMessage());
                // Create a simple solid color frame as fallback
                mockFrame = new Mat(480, 640, CV_8UC3);
                // Fill with a simple pattern if drawing fails
                try {
                    Scalar darkGray = new Scalar(64, 64, 64, 0);
                    mockFrame.put(darkGray);
                } catch (Exception e2) {
                    logger.error("Even fallback frame creation failed: {}", e2.getMessage());
                }
            }
        }
        return mockFrame.clone();
    }
    
    /**
     * Capture a frame from the webcam
     * @return Captured frame as Mat
     */
    public Mat captureFrame() {
        // First try actual webcam
        if (videoCapture != null && videoCapture.isOpened()) {
            Mat frame = new Mat();
            try {
                // Clear the buffer by reading a few frames first to get the latest frame
                Mat tempFrame = new Mat();
                for (int i = 0; i < 2; i++) {
                    if (!videoCapture.read(tempFrame)) {
                        logger.warn("Failed to read buffer frame {}", i);
                    }
                }
                
                // Now capture the actual frame
                if (videoCapture.read(frame) && !frame.empty()) {
                    logger.debug("Successfully captured frame: {}x{}", frame.cols(), frame.rows());
                    return frame.clone(); // Return a clone to avoid memory issues
                }
            } catch (Exception e) {
                logger.warn("Error capturing frame from webcam: {}", e.getMessage());
            }
        }
        
        // Fall back to mock frame if webcam fails
        logger.warn("Webcam unavailable, using mock frame for testing");
        return createMockFrame();
    }
    
    /**
     * Recognize a face in the given frame
     * @param frame Input frame
     * @return Recognized face label or null if not recognized
     */
    /**
     * Enhanced face recognition with better preprocessing
     */
    public String recognizeFace(Mat frame) {
        try {
            if (frame == null || frame.empty()) {
                logger.debug("Cannot recognize face: frame is null or empty");
                return null;
            }
            
            if (!isInitialized) {
                logger.warn("Cannot recognize face: engine not initialized");
                return null;
            }
            
            if (enrolledUsers.isEmpty()) {
                logger.debug("Cannot recognize face: no users enrolled");
                return null;
            }
            
            Mat faceROI = null;

            // If the provided frame is small (likely already a cropped face), skip running detectMultiScale
            boolean isSmallImage = frame.cols() <= 120 && frame.rows() <= 120;
            if (isSmallImage) {
                // treat frame itself as the face ROI
                faceROI = frame.clone();
            } else {
                // Detect faces in the frame
                List<Rect> faces = detectFaces(frame);
                if (faces.isEmpty()) {
                    logger.debug("No faces detected in recognition frame");
                    return null;
                }

                // Use the largest detected face
                Rect largestFace = faces.get(0);
                for (Rect face : faces) {
                    if (face.area() > largestFace.area()) {
                        largestFace = face;
                    }
                }

                logger.debug("Using face region: {}x{} for recognition", 
                    largestFace.width(), largestFace.height());

                // Extract face region
                faceROI = new Mat(frame, largestFace);
                if (faceROI.empty()) {
                    logger.warn("Failed to extract face region for recognition");
                    return null;
                }
            }
            
            // Convert to grayscale
            Mat grayFace = new Mat();
            if (faceROI.channels() == 3) {
                cvtColor(faceROI, grayFace, COLOR_BGR2GRAY);
            } else {
                grayFace = faceROI.clone();
            }
            
            // Apply histogram equalization (same as during enrollment)
            Mat equalizedFace = new Mat();
            equalizeHist(grayFace, equalizedFace);
            
            // Resize to standard size
            Mat resizedFace = new Mat();
            resize(equalizedFace, resizedFace, new Size(100, 100));
            
            // Perform prediction
            int[] label = new int[1];
            double[] confidence = new double[1];
            
            try {
                faceRecognizer.predict(resizedFace, label, confidence);
                
                logger.debug("Recognition result - Label: {}, Confidence: {}", label[0], confidence[0]);
                
                // Lower confidence means better match in LBPH (threshold: 50 for stricter matching)
                if (confidence[0] < 70) {
                    User recognizedUser = enrolledUsers.get(label[0]);
                    if (recognizedUser != null) {
                        String result = "Hello " + recognizedUser.getName() + " (ID: " + recognizedUser.getUserId() + ")";
                        logger.info("Face recognized: {} with confidence: {:.2f}", result, confidence[0]);
                        
                        // Update last access time
                        recognizedUser.setLastAccess(java.time.LocalDateTime.now());
                        try {
                            dbManager.updateUser(recognizedUser);
                        } catch (Exception e) {
                            logger.warn("Failed to update last access time for user: {}", recognizedUser.getName());
                        }
                        
                        // Clean up
                        faceROI.release();
                        grayFace.release();
                        equalizedFace.release();
                        resizedFace.release();
                        
                        return result;
                    } else {
                        logger.warn("User with label {} not found in enrolled users cache", label[0]);
                    }
                } else {
                    logger.debug("Face not recognized - confidence too low: {:.2f} (threshold: 70)", confidence[0]);
                }
                
            } catch (Exception predictionError) {
                logger.error("Error during face prediction: {}", predictionError.getMessage(), predictionError);
            }
            
            // Clean up
            faceROI.release();
            grayFace.release();
            equalizedFace.release();
            resizedFace.release();

            return null;
            
        } catch (Exception e) {
            logger.error("Error during face recognition: {}", e.getMessage(), e);
            return null;
        }
    }

    /**
     * Recognize a face in the given frame and return the matched User object (or null)
     * @param frame Input frame
     * @return matched User or null if not recognized
     */
    public storage.User recognizeAndGetUser(Mat frame) {
        try {
            if (frame == null || frame.empty()) {
                logger.debug("Cannot recognize face: frame is null or empty");
                return null;
            }

            if (!isInitialized) {
                logger.warn("Cannot recognize face: engine not initialized");
                return null;
            }

            if (enrolledUsers.isEmpty()) {
                logger.debug("Cannot recognize face: no users enrolled");
                return null;
            }

            Mat faceROI = null;

            // If the provided frame is likely already a cropped face (small), skip detection
            boolean isSmallImage = frame.cols() <= 120 && frame.rows() <= 120;
            if (isSmallImage) {
                faceROI = frame.clone();
            } else {
                List<Rect> faces = detectFaces(frame);
                if (faces.isEmpty()) {
                    logger.debug("No faces detected in recognition frame");
                    return null;
                }

                Rect largestFace = faces.get(0);
                for (Rect face : faces) {
                    if (face.area() > largestFace.area()) {
                        largestFace = face;
                    }
                }

                faceROI = new Mat(frame, largestFace);
                if (faceROI.empty()) {
                    logger.warn("Failed to extract face region for recognition");
                    return null;
                }
            }

            Mat grayFace = new Mat();
            if (faceROI.channels() == 3) {
                cvtColor(faceROI, grayFace, COLOR_BGR2GRAY);
            } else {
                grayFace = faceROI.clone();
            }

            Mat equalizedFace = new Mat();
            equalizeHist(grayFace, equalizedFace);

            Mat resizedFace = new Mat();
            resize(equalizedFace, resizedFace, new Size(100, 100));

            int[] label = new int[1];
            double[] confidence = new double[1];

            try {
                faceRecognizer.predict(resizedFace, label, confidence);

                logger.debug("Recognition result - Label: {}, Confidence: {}", label[0], confidence[0]);

                if (confidence[0] < 70) {
                    storage.User recognizedUser = enrolledUsers.get(label[0]);
                    if (recognizedUser != null) {
                        recognizedUser.setLastAccess(java.time.LocalDateTime.now());
                        try {
                            dbManager.updateUser(recognizedUser);
                        } catch (Exception e) {
                            logger.warn("Failed to update last access time for user: {}", recognizedUser.getName());
                        }

                        faceROI.release();
                        grayFace.release();
                        equalizedFace.release();
                        resizedFace.release();
                        return recognizedUser;
                    }
                }
            } catch (Exception e) {
                logger.error("Error during face prediction: {}", e.getMessage(), e);
            }

            faceROI.release();
            grayFace.release();
            equalizedFace.release();
            resizedFace.release();
            return null;

        } catch (Exception e) {
            logger.error("Error during face recognition: {}", e.getMessage(), e);
            return null;
        }
    }
    
    /**
     * Check if the engine is properly initialized
     * @return true if initialized, false otherwise
     */
    public boolean isInitialized() {
        return isInitialized;
    }
    
    /**
     * Check if webcam is available and working
     * @return true if webcam is ready, false otherwise
     */
    public boolean isWebcamReady() {
        return videoCapture != null && videoCapture.isOpened();
    }
    
    /**
     * Load enrolled users from database
     */
    private void loadEnrolledUsers() {
        try {
            List<User> users = dbManager.getAllUsers();
            for (User user : users) {
                if (user.getFaceData() != null) {
                    enrolledUsers.put(user.getId(), user);
                    logger.info("Loaded enrolled user: {} (ID: {})", user.getName(), user.getUserId());
                }
            }
            logger.info("Loaded {} enrolled users from database", enrolledUsers.size());

            // If we loaded users from the database, retrain the recognizer so predictions
            // after an application restart will map to the persisted user IDs.
            if (!enrolledUsers.isEmpty()) {
                try {
                    retrainModel();
                    logger.info("Retrained recognizer with persisted users ({} users)", enrolledUsers.size());
                } catch (Exception e) {
                    logger.warn("Failed to retrain model after loading users: {}", e.getMessage());
                }
            }
        } catch (Exception e) {
            logger.error("Failed to load enrolled users", e);
        }
    }
    
    /**
     * Enroll a user with their face data
     * @param user User object to enroll
     * @param frame Frame containing the user's face
     * @return true if enrollment successful, false otherwise
     */
    /**
     * Enhanced user enrollment with better error handling and validation
     */
    public boolean enrollUser(User user, Mat frame) {
        try {
            if (user == null) {
                logger.error("Cannot enroll: user object is null");
                return false;
            }
            
            if (frame == null || frame.empty()) {
                logger.error("Cannot enroll user {}: frame is null or empty", user.getName());
                return false;
            }
            
            logger.info("Attempting to enroll user: {} (ID: {})", user.getName(), user.getUserId());
            logger.debug("Frame details: {}x{} pixels, {} channels", 
                frame.cols(), frame.rows(), frame.channels());
            
            // Detect faces in the frame
            List<Rect> faces = detectFaces(frame);
            if (faces.isEmpty()) {
                logger.warn("No faces detected for enrollment of user: {}", user.getName());
                return false;
            }
            
            if (faces.size() > 1) {
                logger.warn("Multiple faces detected ({}), using the largest one for user: {}", 
                    faces.size(), user.getName());
            }
            
            // Use the largest detected face
            Rect largestFace = faces.get(0);
            for (Rect face : faces) {
                if (face.area() > largestFace.area()) {
                    largestFace = face;
                }
            }
            
            logger.info("Using face region: {}x{} at ({}, {}) for user: {}", 
                largestFace.width(), largestFace.height(), 
                largestFace.x(), largestFace.y(), user.getName());
            
            // Extract and process face
            Mat faceROI = new Mat(frame, largestFace);
            if (faceROI.empty()) {
                logger.error("Failed to extract face region for user: {}", user.getName());
                return false;
            }
            
            // Convert to grayscale
            Mat grayFace = new Mat();
            if (faceROI.channels() == 3) {
                cvtColor(faceROI, grayFace, COLOR_BGR2GRAY);
            } else {
                grayFace = faceROI.clone();
            }
            
            // Apply histogram equalization for better training data
            Mat equalizedFace = new Mat();
            equalizeHist(grayFace, equalizedFace);
            
            // Resize to standard size
            Mat resizedFace = new Mat();
            resize(equalizedFace, resizedFace, new Size(100, 100));
            
            // Convert Mat to byte array for storage
            byte[] faceData = matToByteArray(resizedFace);
            user.setFaceData(faceData);
            
            logger.debug("Face data size: {} bytes for user: {}", faceData.length, user.getName());
            
            // Save to database with proper error handling
            try {
                boolean saveResult = dbManager.saveUser(user);
                if (!saveResult) {
                    logger.error("Database save failed for user: {}", user.getName());
                    return false;
                }
                
                logger.info("Successfully saved user to database: {}", user.getName());
                
            } catch (Exception dbError) {
                logger.error("Database error while saving user {}: {}", user.getName(), dbError.getMessage(), dbError);
                return false;
            }
            
            // Add to local cache
            enrolledUsers.put(user.getId(), user);
            logger.info("Added user to local cache: {} (Cache size: {})", user.getName(), enrolledUsers.size());
            
            // Retrain the model with all enrolled users
            try {
                retrainModel();
                logger.info("Successfully retrained model after enrolling user: {}", user.getName());
            } catch (Exception trainError) {
                logger.error("Failed to retrain model after enrolling user {}: {}", user.getName(), trainError.getMessage());
                // Don't fail the enrollment just because retraining failed
            }
            
            // Clean up temporary matrices
            faceROI.release();
            grayFace.release();
            equalizedFace.release();
            resizedFace.release();
            
            logger.info("Successfully enrolled user: {} (ID: {})", user.getName(), user.getUserId());
            return true;
            
        } catch (Exception e) {
            logger.error("Error during enrollment of user {}: {}", 
                user != null ? user.getName() : "unknown", e.getMessage(), e);
            return false;
        }
    }
    
    /**
     * Retrain the LBPH model with all enrolled users
     */
    private void retrainModel() {
        try {
            if (enrolledUsers.isEmpty()) {
                logger.warn("No enrolled users to train model with");
                return;
            }
            
            List<Mat> faceImages = new ArrayList<>();
            List<Integer> labels = new ArrayList<>();
            
            for (Map.Entry<Integer, User> entry : enrolledUsers.entrySet()) {
                User user = entry.getValue();
                byte[] faceData = user.getFaceData();
                
                if (faceData != null) {
                    Mat faceMat = byteArrayToMat(faceData);
                    faceImages.add(faceMat);
                    labels.add(user.getId());
                }
            }
            
            if (!faceImages.isEmpty()) {
                // Convert lists to OpenCV format
                MatVector faceImageVector = new MatVector(faceImages.toArray(new Mat[0]));
                Mat labelsMat = new Mat(labels.size(), 1, CV_32SC1);
                IntIndexer labelIndexer = labelsMat.createIndexer();
                
                for (int i = 0; i < labels.size(); i++) {
                    labelIndexer.put(i, 0, labels.get(i));
                }
                
                // Train the model
                faceRecognizer.train(faceImageVector, labelsMat);
                logger.info("Successfully retrained model with {} users", faceImages.size());
                
                // Clean up
                labelIndexer.release();
                labelsMat.release();
                for (Mat mat : faceImages) {
                    mat.release();
                }
                // Persist the trained model so it can be loaded on next startup
                try {
                    // Ensure data directory exists
                    java.io.File dataDir = new java.io.File("data");
                    if (!dataDir.exists()) dataDir.mkdirs();
                    saveModel(MODEL_PATH);
                    logger.info("Saved trained recognizer model to {}", MODEL_PATH);
                } catch (Exception e) {
                    logger.warn("Failed to save trained model: {}", e.getMessage());
                }
            }
            
        } catch (Exception e) {
            logger.error("Error retraining model", e);
        }
    }
    
    /**
     * Convert Mat to byte array
     */
    private byte[] matToByteArray(Mat mat) {
        int totalBytes = (int) (mat.total() * mat.elemSize());
        byte[] array = new byte[totalBytes];
        mat.data().get(array);
        return array;
    }
    
    /**
     * Convert byte array to Mat
     */
    private Mat byteArrayToMat(byte[] array) {
        Mat mat = new Mat(100, 100, CV_8UC1);
        mat.data().put(array);
        return mat;
    }
    
    /**
     * Cleanup resources
     */
    public void cleanup() {
        try {
            logger.info("Cleaning up FaceRecognitionEngine resources...");
            
            // Release webcam
            if (videoCapture != null && videoCapture.isOpened()) {
                videoCapture.release();
                logger.info("Webcam released successfully");
            }
            
            // Release mock frame
            if (mockFrame != null) {
                mockFrame.release();
                mockFrame = null;
                logger.debug("Mock frame released");
            }
            
            // Clear enrolled users cache
            enrolledUsers.clear();
            
            // Set initialized flag to false
            isInitialized = false;
            
            logger.info("FaceRecognitionEngine cleanup completed");
            
        } catch (Exception e) {
            logger.error("Error during FaceRecognitionEngine cleanup", e);
        }
    }
    
    /**
     * Inner class to hold recognition results
     */
    public static class RecognitionResult {
        private final int label;
        private final double confidence;
        
        public RecognitionResult(int label, double confidence) {
            this.label = label;
            this.confidence = confidence;
        }
        
        public int getLabel() { return label; }
        public double getConfidence() { return confidence; }
        
        public boolean isValidMatch(double threshold) {
            return confidence < threshold; // Lower confidence means better match in LBPH
        }
    }

    /**
     * Recognize a preprocessed face image (grayscale, resized to 100x100) and return label+confidence.
     * This does not perform detection — intended for use when caller already extracted the face ROI.
     */
    public RecognitionResult recognizePreprocessedFace(Mat faceImage) {
        if (!isInitialized) {
            logger.warn("Cannot perform preprocessed recognition: engine not initialized");
            return new RecognitionResult(-1, Double.MAX_VALUE);
        }
        if (faceImage == null || faceImage.empty()) {
            logger.warn("Cannot perform preprocessed recognition: input image null/empty");
            return new RecognitionResult(-1, Double.MAX_VALUE);
        }

        try {
            int[] label = new int[1];
            double[] confidence = new double[1];
            faceRecognizer.predict(faceImage, label, confidence);
            return new RecognitionResult(label[0], confidence[0]);
        } catch (Exception e) {
            logger.error("Error during preprocessed recognition: {}", e.getMessage(), e);
            return new RecognitionResult(-1, Double.MAX_VALUE);
        }
    }

    /**
     * Return enrolled User object for a given recognizer label (may be null).
     */
    public User getEnrolledUserByLabel(int label) {
        return enrolledUsers.get(label);
    }
}
