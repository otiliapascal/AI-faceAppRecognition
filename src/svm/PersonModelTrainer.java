package svm;

import features.HOGExtractor;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.*;
import java.util.*;

public class PersonModelTrainer {

    public static void trainAllFromFolder(File datasetFolder, File outputFolder) {
        File[] personFolders = datasetFolder.listFiles(File::isDirectory);
        if (personFolders == null || personFolders.length == 0) {
            System.out.println("⚠️ Niciun folder de persoane găsit.");
            return;
        }

        outputFolder.mkdirs();

        Map<String, List<float[]>> featuresMap = new HashMap<>();
        int expectedLength = -1;

        // Încarcă toate imaginile și vectorii HOG
        for (File personFolder : personFolders) {
            List<float[]> featureList = new ArrayList<>();
            File[] images = personFolder.listFiles((dir, name) -> name.toLowerCase().endsWith(".jpg") || name.toLowerCase().endsWith(".png"));
            if (images == null) continue;

            for (File imgFile : images) {
                try {
                    BufferedImage img = ImageIO.read(imgFile);
                    if (img == null || img.getWidth() != 128 || img.getHeight() != 128) continue;

                    double[] hog = HOGExtractor.extract(img);
                    if (expectedLength == -1) expectedLength = hog.length;
                    if (hog.length != expectedLength) continue;

                    float[] fHog = new float[hog.length];
                    for (int i = 0; i < hog.length; i++) fHog[i] = (float) hog[i];
                    featureList.add(fHog);
                } catch (IOException e) {
                    System.out.println("❌ Eroare la citirea: " + imgFile.getName());
                }
            }

            if (!featureList.isEmpty()) {
                featuresMap.put(personFolder.getName(), featureList);
            }
        }

        if (featuresMap.size() < 2) {
            System.out.println("❌ Ai nevoie de cel puțin două persoane pentru antrenare.");
            return;
        }

        // Antrenează câte un SVM pentru fiecare persoană
        for (String targetName : featuresMap.keySet()) {
            List<float[]> allFeatures = new ArrayList<>();
            List<Integer> labels = new ArrayList<>();

            for (String name : featuresMap.keySet()) {
                List<float[]> feats = featuresMap.get(name);
                for (float[] f : feats) {
                    allFeatures.add(f);
                    labels.add(name.equals(targetName) ? 1 : -1);
                }
            }

            float[][] x = allFeatures.toArray(new float[0][]);
            int[] y = labels.stream().mapToInt(i -> i).toArray();

            System.out.println("🧠 Antrenare model pentru " + targetName + " cu " + x.length + " imagini...");

            SVMClassifier classifier = new SVMClassifier();
            classifier.train(x, y, 0.01f, 50);

            PersonSVMModel model = new PersonSVMModel(targetName, classifier, x, y);

            File output = new File(outputFolder, targetName + "_svm.model");
            try (ObjectOutputStream oos = new ObjectOutputStream(new FileOutputStream(output))) {
                oos.writeObject(model);
                System.out.println("✔ Model salvat: " + output.getName());
            } catch (IOException e) {
                System.out.println("❌ Eroare la salvare: " + targetName);
                e.printStackTrace();
            }
        }
    }
}
