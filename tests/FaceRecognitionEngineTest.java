package core;

import org.junit.Test;
import org.junit.Before;
import static org.junit.Assert.*;

/**
 * Unit tests for FaceRecognitionEngine
 */
public class FaceRecognitionEngineTest {
    
    private FaceRecognitionEngine engine;
    
    @Before
    public void setUp() {
        try {
            engine = new FaceRecognitionEngine();
        } catch (Exception e) {
            // Engine initialization might fail in test environment without OpenCV
            // This is expected and we'll handle it in tests
        }
    }
    
    @Test
    public void testEngineInitialization() {
        // Test that we can create an engine instance
        assertNotNull("Engine should be created", engine);
        
        // Note: isInitialized() might be false in test environment
        // due to missing OpenCV libraries, which is acceptable
    }
    
    @Test
    public void testRecognitionResultCreation() {
        // Test the inner RecognitionResult class
        FaceRecognitionEngine.RecognitionResult result = 
            new FaceRecognitionEngine.RecognitionResult(1, 50.0);
        
        assertEquals("Label should be 1", 1, result.getLabel());
        assertEquals("Confidence should be 50.0", 50.0, result.getConfidence(), 0.01);
        
        // Test threshold validation
        assertTrue("Should be valid match with low confidence", result.isValidMatch(100.0));
        assertFalse("Should not be valid match with high confidence", result.isValidMatch(25.0));
    }
}
