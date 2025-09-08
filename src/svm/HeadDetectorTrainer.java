package svm;

import data.ImageData;
import features.HOGExtractor;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.File;
import java.util.ArrayList;
import java.util.List;

public class HeadDetectorTrainer {

    public static SVMClassifier trainFromFolder(File positiveFolder, File negativeFolder) {
        List<float[]> featureList = new ArrayList<>();
        List<Integer> labelList = new ArrayList<>();

        loadImagesFromFolder(positiveFolder, 1, featureList, labelList);
        loadImagesFromFolder(negativeFolder, 0, featureList, labelList);

        float[][] features = featureList.toArray(new float[0][]);
        int[] labels = labelList.stream().mapToInt(i -> i).toArray();

        SVMClassifier svm = new SVMClassifier();
        svm.train(features, labels, 0.001f, 10);
        return svm;
    }

    private static void loadImagesFromFolder(File folder, int label,
                                             List<float[]> featureList, List<Integer> labelList) {
        File[] files = folder.listFiles((dir, name) -> name.endsWith(".jpg") || name.endsWith(".png"));
        if (files == null) return;

        for (File f : files) {
            try {
                BufferedImage img = ImageIO.read(f);
                if (img.getWidth() != 128 || img.getHeight() != 128) {
                    System.out.println("Ignor imaginea cu dimensiune gresita: " + f.getName());
                    continue;
                }
                double[] hog = HOGExtractor.extract(img);
                float[] fHog = new float[hog.length];
                for (int i = 0; i < hog.length; i++) fHog[i] = (float) hog[i];
                featureList.add(fHog);
                labelList.add(label);
            } catch (Exception e) {
                System.err.println("Eroare la citirea imaginii: " + f.getName());
            }
        }
    }
}
