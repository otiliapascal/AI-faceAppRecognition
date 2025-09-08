package svm;

import data.PatchExtractor;
import features.HOGExtractor;

import java.awt.*;
import java.awt.image.BufferedImage;
import java.util.List;

public class SVMDetector {

    public static Rectangle detectHead(BufferedImage image, SVMClassifier model) {
        int patchSize = 128;
        int step = 16;

        List<BufferedImage> patches = PatchExtractor.slidingWindow(image, patchSize, step);
        Rectangle bestRect = null;
        float bestScore = Float.NEGATIVE_INFINITY;

        int idx = 0;
        for (int y = 0; y <= image.getHeight() - patchSize; y += step) {
            for (int x = 0; x <= image.getWidth() - patchSize; x += step) {
                if (idx >= patches.size()) continue;
                BufferedImage patch = patches.get(idx++);

                double[] hog = HOGExtractor.extract(patch);
                float[] feat = new float[hog.length];
                for (int i = 0; i < hog.length; i++) feat[i] = (float) hog[i];

                float score = model.score(feat);
                if (score > bestScore) {
                    bestScore = score;
                    bestRect = new Rectangle(x, y, patchSize, patchSize);
                }
            }
        }

        System.out.println("Detectare cap -  scor: " + bestScore);
        return bestRect;
    }
}
