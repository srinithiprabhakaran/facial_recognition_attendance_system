package ui;

import org.bytedeco.opencv.opencv_core.Mat;

import java.awt.*;
import java.awt.image.BufferedImage;

public class ImageUtils {

    public static BufferedImage matToBufferedImage(Mat mat) {
        if (mat == null || mat.empty()) return null;

        int width = mat.cols();
        int height = mat.rows();
        int channels = mat.channels();

        BufferedImage image;
        try {
            byte[] data = new byte[width * height * channels];
            mat.data().get(data);

            if (channels == 1) {
                image = new BufferedImage(width, height, BufferedImage.TYPE_BYTE_GRAY);
                image.getRaster().setDataElements(0, 0, width, height, data);
                return image;
            }

            // OpenCV uses BGR ordering, convert to RGB ordering for BufferedImage
            for (int i = 0; i < data.length; i += 3) {
                byte b = data[i];
                data[i] = data[i + 2];
                data[i + 2] = b;
            }

            image = new BufferedImage(width, height, BufferedImage.TYPE_3BYTE_BGR);
            image.getRaster().setDataElements(0, 0, width, height, data);
            return image;

        } catch (Exception e) {
            return null;
        }
    }

    public static Image getScaledImage(BufferedImage src, int w, int h) {
        if (src == null) return null;
        return src.getScaledInstance(w, h, Image.SCALE_SMOOTH);
    }
}
