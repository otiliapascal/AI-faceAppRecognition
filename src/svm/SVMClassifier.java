package svm;

import java.io.Serializable;
import java.util.Arrays;

public class SVMClassifier implements Serializable {
    private float[] weights;
    private float bias;

    public void train(float[][] features, int[] labels, float learningRate, int epochs) {
        int dim = features[0].length;
        weights = new float[dim];
        bias = 0;

        for (int epoch = 0; epoch < epochs; epoch++) {
            for (int i = 0; i < features.length; i++) {
                int y = labels[i] == 1 ? 1 : -1;
                float[] x = features[i];
                float decision = dot(weights, x) + bias;
                if (y * decision <= 0) {
                    for (int j = 0; j < dim; j++) {
                        weights[j] += learningRate * y * x[j];
                    }
                    bias += learningRate * y;
                }
            }
        }
    }

    public int predict(float[] x) {
        float result = dot(weights, x) + bias;
        return result >= 0 ? 1 : 0;
    }

    public float score(float[] x) {
        return dot(weights, x) + bias;
    }

    public float[] getWeights() {
        return weights;
    }

    public float getBias() {
        return bias;
    }

    private float dot(float[] a, float[] b) {
        float result = 0;
        for (int i = 0; i < a.length; i++) {
            result += a[i] * b[i];
        }
        return result;
    }
}
