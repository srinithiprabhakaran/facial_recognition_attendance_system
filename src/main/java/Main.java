import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import storage.DatabaseManager;
import ui.MainController;

     /**
 * Main class for FacialRecognizationAttendanceSystem application
 * Handles application initialization and launches the JavaFX UI
 */
public class Main extends Application {
    
    private static final Logger logger = LogManager.getLogger(Main.class);
    private MainController mainController;
    
    @Override
    public void start(Stage primaryStage) {
        try {
            // Initialize database
            DatabaseManager.getInstance().initializeDatabase();
            logger.info("Application starting...");
            
            // Load FXML
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/fxml/main.fxml"));
            Parent root = loader.load();
            
            // Get the controller reference for cleanup
            mainController = loader.getController();
            
            // Set up the scene with proper size
            Scene scene = new Scene(root, 1200, 750);
            scene.getStylesheets().add(getClass().getResource("/css/style.css").toExternalForm());
            
            // Configure stage
            primaryStage.setTitle("FacialRecognizationAttendanceSystem - MKCE Campus Security");
            primaryStage.setScene(scene);
            primaryStage.setResizable(true);  // Allow resizing
            primaryStage.setMinWidth(1000);   // Set minimum width
            primaryStage.setMinHeight(650);   // Set minimum height
            primaryStage.setMaximized(false); // Ensure it doesn't start maximized
            primaryStage.centerOnScreen();    // Center the window on screen
            
            // Add cleanup on window close
            primaryStage.setOnCloseRequest(event -> {
                logger.info("Window close requested - cleaning up resources...");
                if (mainController != null) {
                    mainController.cleanup();
                }
            });
            
            primaryStage.show();
            
            logger.info("Application started successfully");
            
        } catch (Exception e) {
            logger.error("Failed to start application", e);
            e.printStackTrace();
        }
    }
    
    @Override
    public void stop() throws Exception {
        logger.info("Application stop() method called - performing final cleanup...");
        
        // Additional cleanup if controller is available
        if (mainController != null) {
            mainController.cleanup();
        }
        
        // Close database connections
        DatabaseManager.getInstance().closeConnection();
        
        logger.info("Application stopped and cleaned up successfully");
        super.stop();
    }
    
    public static void main(String[] args) {
        launch(args);
    }
}
