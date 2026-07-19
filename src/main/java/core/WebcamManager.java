package core;

import com.github.sarxos.webcam.Webcam;
import com.github.sarxos.webcam.WebcamResolution;
import javafx.application.Platform;
import javafx.embed.swing.SwingFXUtils;
import javafx.scene.image.Image;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.bytedeco.opencv.opencv_core.Mat;
import org.bytedeco.javacv.Java2DFrameConverter;
import org.bytedeco.javacv.OpenCVFrameConverter;

import java.awt.image.BufferedImage;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;

/**
 * Webcam capture manager for facial recognition
 * Handles webcam initialization, frame capture, and streaming
 */
public class WebcamManager {
    
    private static final Logger logger = LogManager.getLogger(WebcamManager.class);
    
    private Webcam webcam;
    private boolean isCapturing = false;
    private ScheduledExecutorService captureExecutor;
    private FrameCallback frameCallback;
    
    // OpenCV converters
    private final Java2DFrameConverter java2DConverter = new Java2DFrameConverter();
    private final OpenCVFrameConverter.ToMat matConverter = new OpenCVFrameConverter.ToMat();
    
    public interface FrameCallback {
        void onFrameReceived(Image fxImage, Mat cvMat);
    }
    
    public WebcamManager() {
        initializeWebcam();
    }
    
    /**
     * Initialize the default webcam
     */
    private void initializeWebcam() {
        try {
            webcam = Webcam.getDefault();
            if (webcam != null) {
                webcam.setViewSize(WebcamResolution.VGA.getSize());
                logger.info("Webcam initialized: {}", webcam.getName());
            } else {
                logger.error("No webcam found");
                throw new RuntimeException("No webcam available");
            }
        } catch (Exception e) {
            logger.error("Failed to initialize webcam", e);
            throw new RuntimeException("Webcam initialization failed", e);
        }
    }
    
    /**
     * Start capturing frames from webcam
     * @param callback Callback to receive captured frames
     */
    public void startCapture(FrameCallback callback) {
        if (isCapturing) {
            logger.warn("Capture already in progress");
            return;
        }
        
        this.frameCallback = callback;
        
        try {
            if (!webcam.isOpen()) {
                webcam.open();
                logger.info("Webcam opened successfully");
            }
            
            isCapturing = true;
            captureExecutor = Executors.newSingleThreadScheduledExecutor();
            
            // Capture frames at 30 FPS
            captureExecutor.scheduleAtFixedRate(this::captureFrame, 0, 33, TimeUnit.MILLISECONDS);
            logger.info("Frame capture started");
            
        } catch (Exception e) {
            logger.error("Failed to start capture", e);
            isCapturing = false;
        }
    }
    
    /**
     * Stop capturing frames
     */
    public void stopCapture() {
        if (!isCapturing) {
            return;
        }
        
        try {
            isCapturing = false;
            
            if (captureExecutor != null) {
                captureExecutor.shutdown();
                if (!captureExecutor.awaitTermination(1, TimeUnit.SECONDS)) {
                    captureExecutor.shutdownNow();
                }
            }
            
            if (webcam != null && webcam.isOpen()) {
                webcam.close();
                logger.info("Webcam closed");
            }
            
            logger.info("Frame capture stopped");
            
        } catch (Exception e) {
            logger.error("Error stopping capture", e);
        }
    }
    
    /**
     * Capture a single frame
     */
    private void captureFrame() {
        try {
            if (!isCapturing || webcam == null || !webcam.isOpen()) {
                return;
            }
            
            BufferedImage bufferedImage = webcam.getImage();
            if (bufferedImage != null && frameCallback != null) {
                // Convert to JavaFX Image
                Image fxImage = SwingFXUtils.toFXImage(bufferedImage, null);
                
                // Convert to OpenCV Mat
                Mat cvMat = matConverter.convert(java2DConverter.convert(bufferedImage));
                
                // Call callback on JavaFX Application Thread
                Platform.runLater(() -> frameCallback.onFrameReceived(fxImage, cvMat));
            }
            
        } catch (Exception e) {
            logger.error("Error capturing frame", e);
        }
    }
    
    /**
     * Take a snapshot and return as BufferedImage
     * @return Captured image or null if failed
     */
    public BufferedImage takeSnapshot() {
        try {
            if (webcam != null && webcam.isOpen()) {
                return webcam.getImage();
            } else {
                logger.warn("Webcam not available for snapshot");
                return null;
            }
        } catch (Exception e) {
            logger.error("Error taking snapshot", e);
            return null;
        }
    }
    
    /**
     * Take a snapshot and return as OpenCV Mat
     * @return Captured image as Mat or null if failed
     */
    public Mat takeSnapshotAsMat() {
        BufferedImage image = takeSnapshot();
        if (image != null) {
            return matConverter.convert(java2DConverter.convert(image));
        }
        return null;
    }
    
    /**
     * Check if webcam is available
     * @return true if webcam is available
     */
    public boolean isWebcamAvailable() {
        return webcam != null;
    }
    
    /**
     * Check if currently capturing
     * @return true if capturing
     */
    public boolean isCapturing() {
        return isCapturing;
    }
    
    /**
     * Get webcam name
     * @return Webcam name or "Unknown" if not available
     */
    public String getWebcamName() {
        return webcam != null ? webcam.getName() : "Unknown";
    }
    
    /**
     * Cleanup resources
     */
    public void cleanup() {
        stopCapture();
        if (webcam != null && webcam.isOpen()) {
            webcam.close();
        }
        logger.info("Webcam manager cleaned up");
    }
}
