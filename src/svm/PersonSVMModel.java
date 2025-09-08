package svm;

import java.io.Serializable;

public class PersonSVMModel implements Serializable {
    public String personName;
    public SVMClassifier model;
    public float[][] featureVectors;
    public int[] labels;

    public PersonSVMModel(String name, SVMClassifier model, float[][] features, int[] labels) {
        this.personName = name;
        this.model = model;
        this.featureVectors = features;
        this.labels = labels;
    }
}
