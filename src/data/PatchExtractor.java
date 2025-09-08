package data;

import java.awt.image.BufferedImage;
import java.util.ArrayList;
import java.util.List;

public class PatchExtractor {
    public static List<BufferedImage> slidingWindow(BufferedImage image, int size, int step) {
        List<BufferedImage> patches = new ArrayList<>();
        int width = image.getWidth();
        int height = image.getHeight();

        for (int y = 0; y <= height - size; y += step) {
            for (int x = 0; x <= width - size; x += step) {
                BufferedImage sub = image.getSubimage(x, y, size, size);
                patches.add(sub);
            }
        }
        return patches;
    }
}
