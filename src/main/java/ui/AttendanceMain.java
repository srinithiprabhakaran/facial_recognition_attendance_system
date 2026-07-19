package ui;

import storage.DatabaseManager;

import javax.swing.*;

public class AttendanceMain {
    public static void main(String[] args) {
        // Initialize DB tables
        DatabaseManager.getInstance().initializeDatabase();

        // Launch Swing UI
        SwingUtilities.invokeLater(() -> {
            AttendanceApp app = new AttendanceApp();
            app.setVisible(true);
        });
    }
}
