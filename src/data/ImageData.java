package data;

import java.awt.image.BufferedImage;

public class ImageData {
    public BufferedImage image;
    public String label;
    public String path;

    public ImageData(BufferedImage image, String label, String path) {
        this.image = image;
        this.label = label;
        this.path = path;
    }
}
