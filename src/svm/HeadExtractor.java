package svm;

import data.PatchExtractor;
import features.HOGExtractor;

import java.awt.*;
import java.awt.image.BufferedImage;
import java.util.List;

public class HeadExtractor {

    public static BufferedImage extractLargestHead(BufferedImage image, SVMClassifier detector) {
        int patchSize = 128;
        int step = 8;

        Rectangle bestRect = null;
        float bestScore = Float.NEGATIVE_INFINITY;

        List<BufferedImage> patches = PatchExtractor.slidingWindow(image, patchSize, step);
        int idx = 0;

        for (int y = 0; y <= image.getHeight() - patchSize; y += step) {
            for (int x = 0; x <= image.getWidth() - patchSize; x += step) {
                BufferedImage patch = patches.get(idx++);
                double[] hog = HOGExtractor.extract(patch);
                float[] feat = new float[hog.length];
                for (int i = 0; i < hog.length; i++) feat[i] = (float) hog[i];

                float score = detector.score(feat);
                if (score > bestScore) {
                    bestScore = score;
                    bestRect = new Rectangle(x, y, patchSize, patchSize);
                }
            }
        }

        if (bestRect != null) {
            BufferedImage head = image.getSubimage(bestRect.x, bestRect.y, bestRect.width, bestRect.height);
            Image scaled = head.getScaledInstance(128, 128, Image.SCALE_SMOOTH);
            BufferedImage result = new BufferedImage(128, 128, BufferedImage.TYPE_INT_RGB);
            Graphics2D g2d = result.createGraphics();
            g2d.drawImage(scaled, 0, 0, null);
            g2d.dispose();
            return result;
        }

        return null;
    }
}
