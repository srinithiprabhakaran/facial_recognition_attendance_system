package ui;

import core.FaceRecognitionEngine;
import org.bytedeco.opencv.opencv_core.Mat;
import org.bytedeco.opencv.opencv_core.Rect;
import java.awt.image.BufferedImage;
import javax.imageio.ImageIO;
import java.awt.Graphics2D;
import java.awt.BasicStroke;
import storage.DatabaseManager;
import storage.User;

import javax.swing.*;
import java.awt.*;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;

/**
 * Simple Swing-based Attendance App using existing FaceRecognitionEngine
 * Provides two actions: Register and Mark Attendance
 */
public class AttendanceApp extends JFrame {

    private final FaceRecognitionEngine engine;
    private final DatabaseManager db;
    private final JLabel statusLabel;
    private final JLabel previewLabel;
    private volatile boolean previewRunning = false;
    private Thread previewThread;
    private final JLabel recognizedLabel;
    private final JLabel attendanceStatusLabel;
    private final JLabel recognitionStatusLabel;

    public AttendanceApp() {
        super("Face Recognition Attendance");

        engine = new FaceRecognitionEngine();
        db = DatabaseManager.getInstance();

        // Try to initialize webcam (may fallback to mock frame)
        try {
            engine.initialize();
        } catch (Exception e) {
            // initialize may throw if no webcam; engine will fallback to mock frames
        }

        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setSize(760, 420);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout(8, 8));

        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 20, 20));

        JButton registerBtn = new JButton("Register");
        JButton markBtn = new JButton("Mark Attendance");
        JButton adminBtn = new JButton("Admin");

        buttonPanel.add(registerBtn);
        buttonPanel.add(markBtn);
        buttonPanel.add(adminBtn);

        statusLabel = new JLabel("Ready", SwingConstants.CENTER);

        // Left: controls, Right: preview
        JPanel leftPanel = new JPanel(new BorderLayout());
        leftPanel.add(buttonPanel, BorderLayout.NORTH);
        leftPanel.add(statusLabel, BorderLayout.SOUTH);

        previewLabel = new JLabel();
        previewLabel.setPreferredSize(new Dimension(320, 240));
        previewLabel.setHorizontalAlignment(SwingConstants.CENTER);
        previewLabel.setBorder(BorderFactory.createTitledBorder("Face Preview"));

        // Recognition status under preview
        recognitionStatusLabel = new JLabel("Ready", SwingConstants.CENTER);
        recognitionStatusLabel.setPreferredSize(new Dimension(320, 24));

        // Left side status labels
        recognizedLabel = new JLabel("Face recognized: -");
        attendanceStatusLabel = new JLabel("Attendance: -");

        JPanel rightPanel = new JPanel(new BorderLayout());
        rightPanel.add(previewLabel, BorderLayout.CENTER);
        rightPanel.add(recognitionStatusLabel, BorderLayout.SOUTH);

        // Add left and right panels
        JPanel leftWrapper = new JPanel(new BorderLayout());
        leftWrapper.add(leftPanel, BorderLayout.NORTH);
        JPanel leftStatus = new JPanel(new GridLayout(2, 1));
        leftStatus.add(recognizedLabel);
        leftStatus.add(attendanceStatusLabel);
        leftWrapper.add(leftStatus, BorderLayout.SOUTH);

        add(leftWrapper, BorderLayout.WEST);
        add(rightPanel, BorderLayout.EAST);

        registerBtn.addActionListener(e -> onRegister());
        markBtn.addActionListener(e -> onMarkAttendance());
        adminBtn.addActionListener(e -> {
            try {
                AdminPanel panel = new AdminPanel();
                panel.setVisible(true);
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Failed to open Admin panel: " + ex.getMessage());
            }
        });

        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                cleanup();
            }
        });

        // start live preview
        startLivePreview();
    }

    private void onRegister() {
        try {
            String name = JOptionPane.showInputDialog(this, "Enter name:");
            if (name == null || name.trim().isEmpty()) return;
            String roll = JOptionPane.showInputDialog(this, "Enter roll number:");
            if (roll == null || roll.trim().isEmpty()) return;

            statusLabel.setText("Capturing face for registration...");
            Mat frame = engine.captureFrame();
            // show preview of detected face
            showFacePreview(frame);
            User user = new User();
            user.setName(name.trim());
            user.setUserId(roll.trim());

            boolean ok = engine.enrollUser(user, frame);
            if (ok) {
                JOptionPane.showMessageDialog(this, "Registration successful for " + name);
                statusLabel.setText("Registered: " + name);
                recognizedLabel.setText("Face recognized: " + name);
                attendanceStatusLabel.setText("Attendance: -");
            } else {
                JOptionPane.showMessageDialog(this, "Registration failed. Ensure face is visible and try again.");
                statusLabel.setText("Registration failed");
            }

        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Error during registration: " + ex.getMessage());
            statusLabel.setText("Error during registration");
        }
    }

    private void onMarkAttendance() {
        try {
            String name = JOptionPane.showInputDialog(this, "Enter name:");
            if (name == null || name.trim().isEmpty()) return;
            String roll = JOptionPane.showInputDialog(this, "Enter roll number:");
            if (roll == null || roll.trim().isEmpty()) return;

            // Stop continuous preview while performing single-shot recognition
            stopLivePreview();

            statusLabel.setText("Capturing face for recognition...");
            Mat frame = engine.captureFrame();
            if (frame == null || frame.empty()) {
                JOptionPane.showMessageDialog(this, "Failed to capture frame from camera.");
                statusLabel.setText("Capture failed");
                return;
            }

            // Detect faces and extract the largest one to use for recognition and display
            java.util.List<Rect> faces = engine.detectFaces(frame);
            if (faces.isEmpty()) {
                // show the full-frame scaled so user can see what was captured
                BufferedImage fullImg = ImageUtils.matToBufferedImage(frame);
                if (fullImg != null) {
                    Image scaled = ImageUtils.getScaledImage(fullImg, previewLabel.getPreferredSize().width, previewLabel.getPreferredSize().height);
                    SwingUtilities.invokeLater(() -> previewLabel.setIcon(new ImageIcon(scaled)));
                }
                JOptionPane.showMessageDialog(this, "No face detected. Please ensure your face is visible and try again.");
                statusLabel.setText("No face detected");
                frame.release();
                return;
            }

            // pick the largest face
            Rect largest = faces.get(0);
            for (Rect r : faces) {
                if (r.area() > largest.area()) largest = r;
            }

            Mat faceMat = engine.extractFace(frame, largest);

            // display the recognized/captured face only (not real-time preview)
            BufferedImage faceImg = ImageUtils.matToBufferedImage(faceMat);
            if (faceImg != null) {
                Image scaledFace = ImageUtils.getScaledImage(faceImg, previewLabel.getPreferredSize().width, previewLabel.getPreferredSize().height);
                SwingUtilities.invokeLater(() -> previewLabel.setIcon(new ImageIcon(scaledFace)));
            } else {
                SwingUtilities.invokeLater(() -> previewLabel.setIcon(null));
            }

            // perform recognition using the cropped face image (preprocessed)
            core.FaceRecognitionEngine.RecognitionResult rr = engine.recognizePreprocessedFace(faceMat);
            int label = rr.getLabel();
            double confidence = rr.getConfidence();

            if (label < 0) {
                JOptionPane.showMessageDialog(this, "Face not recognized. Attendance not marked.");
                statusLabel.setText("Recognition failed");
                if (faceMat != null) faceMat.release();
                frame.release();
                return;
            }

            // Lookup user for label
            User recognized = engine.getEnrolledUserByLabel(label);
            String confText = String.format("Confidence: %.2f", confidence);
            SwingUtilities.invokeLater(() -> recognitionStatusLabel.setText(confText));

            if (recognized == null) {
                JOptionPane.showMessageDialog(this, "Face recognized but user record missing. Attendance not marked.");
                statusLabel.setText("Recognition failed (no user)");
                if (faceMat != null) faceMat.release();
                frame.release();
                return;
            }

            // New rule: if confidence > 70 => auto-mark attendance; otherwise queue for admin
            boolean accepted = false;
            if (confidence > 70.0) {
                accepted = true;
            } else {
                // Save as pending attendance for admin review
                byte[] faceBytes = null;
                try {
                    if (faceImg != null) {
                        java.io.ByteArrayOutputStream baos = new java.io.ByteArrayOutputStream();
                        ImageIO.write(faceImg, "PNG", baos);
                        faceBytes = baos.toByteArray();
                        baos.close();
                    }
                } catch (Exception ioe) {
                    // ignore image save failure
                }

                boolean added = db.addPendingAttendance(recognized.getUserId(), recognized.getName(), confidence, faceBytes);
                if (added) {
                    JOptionPane.showMessageDialog(this, "Attendance queued for admin approval (confidence=" + String.format("%.2f", confidence) + ").");
                    statusLabel.setText("Attendance pending admin approval");
                } else {
                    JOptionPane.showMessageDialog(this, "Failed to queue pending attendance.");
                    statusLabel.setText("Pending attendance failed");
                }

                if (faceMat != null) faceMat.release();
                frame.release();
                return;
            }

            boolean nameMatches = recognized.getName() != null && recognized.getName().trim().equalsIgnoreCase(name.trim());
            boolean idMatches = recognized.getUserId() != null && recognized.getUserId().trim().equals(roll.trim());

            if (nameMatches && idMatches) {
                boolean marked = db.markAttendance(recognized.getUserId(), recognized.getName());
                if (marked) {
                    JOptionPane.showMessageDialog(this, "Attendance marked for " + recognized.getName());
                    statusLabel.setText("Attendance marked: " + recognized.getName());
                    attendanceStatusLabel.setText("Attendance: marked for " + recognized.getName());
                } else {
                    JOptionPane.showMessageDialog(this, "Failed to mark attendance in database.");
                    statusLabel.setText("Attendance DB failed");
                }
            } else {
                JOptionPane.showMessageDialog(this, "Recognized user does not match provided details. Attendance not marked.");
                statusLabel.setText("User mismatch: recognized=" + recognized.getName() + " (" + recognized.getUserId() + ")");
                attendanceStatusLabel.setText("Attendance: -");
            }
            // release mats
            if (faceMat != null) faceMat.release();
            frame.release();

            // Note: we intentionally do not restart the continuous preview here to honor the "single-shot" behavior.
        
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Error during attendance marking: " + ex.getMessage());
            statusLabel.setText("Error during attendance");
        }
    }

    private void cleanup() {
        stopLivePreview();
        try {
            engine.cleanup();
        } catch (Exception ignored) {}
        try {
            db.closeConnection();
        } catch (Exception ignored) {}
    }

    private void startLivePreview() {
        if (previewRunning) return;
        previewRunning = true;
        previewThread = new Thread(() -> {
            int frameCount = 0;
            final int RECOGNITION_INTERVAL = 6; // every N frames (~6*80ms = ~480ms)
            final double CONFIDENCE_THRESHOLD = 70.0; // same threshold as engine
            while (previewRunning) {
                try {
                    Mat frame = engine.captureFrame();
                    if (frame == null || frame.empty()) {
                        Thread.sleep(100);
                        continue;
                    }

                    java.util.List<Rect> faces = engine.detectFaces(frame);

                    BufferedImage img = ImageUtils.matToBufferedImage(frame);
                    if (img != null) {
                        // draw bounding box scaled to preview size
                        BufferedImage copy = new BufferedImage(img.getWidth(), img.getHeight(), img.getType());
                        Graphics2D g = copy.createGraphics();
                        g.drawImage(img, 0, 0, null);
                        g.setColor(java.awt.Color.RED);
                        g.setStroke(new BasicStroke(3));
                        for (Rect r : faces) {
                            g.drawRect(r.x(), r.y(), r.width(), r.height());
                        }
                        g.dispose();

                        // scale to label size
                        int w = previewLabel.getWidth() > 0 ? previewLabel.getWidth() : previewLabel.getPreferredSize().width;
                        int h = previewLabel.getHeight() > 0 ? previewLabel.getHeight() : previewLabel.getPreferredSize().height;
                        Image scaled = ImageUtils.getScaledImage(copy, w, h);
                        SwingUtilities.invokeLater(() -> previewLabel.setIcon(new ImageIcon(scaled)));
                    }

                    // run recognition every RECOGNITION_INTERVAL frames
                    frameCount++;
                    if (frameCount >= RECOGNITION_INTERVAL) {
                        frameCount = 0;
                        try {
                            // perform recognition on the full frame (engine will detect internally)
                            storage.User recognized = engine.recognizeAndGetUser(frame);
                            if (recognized != null) {
                                String name = recognized.getName() != null ? recognized.getName() : "-";
                                String info = String.format("Recognized: %s", name);
                                SwingUtilities.invokeLater(() -> {
                                    recognitionStatusLabel.setText(info);
                                    recognizedLabel.setText("Face recognized: " + name);
                                });
                            } else {
                                SwingUtilities.invokeLater(() -> recognitionStatusLabel.setText("No match"));
                            }
                        } catch (Throwable t) {
                            // if recognition helper fails, log but continue
                        }
                    }
                    // release frame after recognition
                    frame.release();

                    Thread.sleep(80); // ~12 FPS
                } catch (InterruptedException ie) {
                    Thread.currentThread().interrupt();
                    break;
                } catch (Exception ex) {
                    // ignore and continue
                }
            }
        }, "Preview-Thread");
        previewThread.setDaemon(true);
        previewThread.start();
    }

    private void stopLivePreview() {
        previewRunning = false;
        if (previewThread != null) {
            try {
                previewThread.interrupt();
                previewThread.join(200);
            } catch (InterruptedException ignored) {}
            previewThread = null;
        }
    }

    /**
     * Display the detected face on the previewLabel (right side).
     * If multiple faces are found, the largest is shown. If none found, a scaled full-frame preview is shown.
     */
    private void showFacePreview(Mat frame) {
        try {
            if (frame == null || frame.empty()) {
                previewLabel.setIcon(null);
                return;
            }

            java.util.List<Rect> faces = engine.detectFaces(frame);
            Mat faceMat = null;
            if (!faces.isEmpty()) {
                Rect largest = faces.get(0);
                for (Rect r : faces) {
                    if (r.area() > largest.area()) largest = r;
                }
                faceMat = engine.extractFace(frame, largest);
            }

            Mat toShow = (faceMat != null) ? faceMat : frame;

            java.awt.image.BufferedImage img = ui.ImageUtils.matToBufferedImage(toShow);
            if (img != null) {
                Image scaled = ui.ImageUtils.getScaledImage(img, previewLabel.getPreferredSize().width, previewLabel.getPreferredSize().height);
                previewLabel.setIcon(new ImageIcon(scaled));
            } else {
                previewLabel.setIcon(null);
            }

            // release mats
            if (faceMat != null) faceMat.release();

        } catch (Exception e) {
            previewLabel.setIcon(null);
        }
    }

}
