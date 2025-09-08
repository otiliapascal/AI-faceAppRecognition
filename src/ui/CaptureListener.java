package ui;

import java.awt.image.BufferedImage;

public interface CaptureListener {
    void onImageCaptured(BufferedImage image, int index);
}
