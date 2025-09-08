package svm;

import java.awt.image.BufferedImage;
import features.HOGExtractor;

public class SVMService {

    public static int classify(SVMClassifier model, BufferedImage img) {
        double[] hog = HOGExtractor.extract(img);
        float[] input = new float[hog.length];
        for (int i = 0; i < hog.length; i++) {
            input[i] = (float) hog[i];
        }
        return model.predict(input);
    }
}
