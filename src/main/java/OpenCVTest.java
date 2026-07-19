import org.opencv.core.Core;

public class OpenCVTest {
    public OpenCVTest() {
        super();
    }

    public static void main(String[] args) {
        System.loadLibrary(Core.NATIVE_LIBRARY_NAME);
        System.out.println("OpenCV version: " + Core.VERSION);
    }
}
