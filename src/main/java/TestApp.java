import javafx.application.Application;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import storage.DatabaseManager;

/**
 * Simple test application to verify basic functionality
 */
public class TestApp extends Application {
    
    @Override
    public void start(Stage primaryStage) {
        try {
            // Test database connectivity
            DatabaseManager dbManager = DatabaseManager.getInstance();
            int userCount = dbManager.getUserCount();
            
            // Create simple UI
            Label statusLabel = new Label("FacialRecognizationAttendanceSystem - Demo Mode");
            Label dbLabel = new Label("Database: Connected ✓");
            Label userLabel = new Label("Users in system: " + userCount);
            Label opencvLabel = new Label("OpenCV: Not Available (Install Visual C++ Redistributable)");
            Button testButton = new Button("Test Database");
            
            testButton.setOnAction(e -> {
                try {
                    int count = dbManager.getUserCount();
                    userLabel.setText("Users in system: " + count);
                } catch (Exception ex) {
                    userLabel.setText("Database error: " + ex.getMessage());
                }
            });
            
            VBox root = new VBox(10);
            root.getChildren().addAll(statusLabel, dbLabel, userLabel, opencvLabel, testButton);
            root.setStyle("-fx-padding: 20; -fx-alignment: center;");
            
            Scene scene = new Scene(root, 400, 300);
            primaryStage.setTitle("FacialRecognizationAttendanceSystem - Demo");
            primaryStage.setScene(scene);
            primaryStage.show();
            
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
    
    public static void main(String[] args) {
        launch(args);
    }
}
