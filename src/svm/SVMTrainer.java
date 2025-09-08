package svm;

import data.ImageData;
import features.HOGExtractor;

import java.util.List;

public class SVMTrainer {

    public static SVMClassifier trainModel(List<ImageData> trainData, String targetLabel) {
        int sampleCount = trainData.size();
        float[][] features = new float[sampleCount][];
        int[] labels = new int[sampleCount];

        for (int i = 0; i < sampleCount; i++) {
            ImageData data = trainData.get(i);
            double[] hog = HOGExtractor.extract(data.image);

            float[] fHog = new float[hog.length];
            for (int j = 0; j < hog.length; j++) fHog[j] = (float) hog[j];

            features[i] = fHog;
            labels[i] = data.label.equals(targetLabel) ? 1 : -1;
        }

        SVMClassifier svm = new SVMClassifier();
        svm.train(features, labels, 0.05f, 20);
        return svm;
    }
}
