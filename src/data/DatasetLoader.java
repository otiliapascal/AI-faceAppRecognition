package data;

import java.awt.image.BufferedImage;
import java.io.File;
import java.util.*;
import javax.imageio.ImageIO;

public class DatasetLoader {
    public static class DatasetSplit {
        public List<ImageData> train;
        public List<ImageData> test;
    }

    public static DatasetSplit loadDataset(File rootFolder, double trainRatio) {
        DatasetSplit split = new DatasetSplit();
        split.train = new ArrayList<>();
        split.test = new ArrayList<>();

        File[] classDirs = rootFolder.listFiles(File::isDirectory);
        if (classDirs == null) return split;

        for (File classDir : classDirs) {
            String label = classDir.getName();
            File[] images = classDir.listFiles((dir, name) -> name.endsWith(".jpg") || name.endsWith(".png"));

            if (images == null || images.length == 0) continue;

            List<ImageData> all = new ArrayList<>();
            for (File imgFile : images) {
                try {
                    BufferedImage img = ImageIO.read(imgFile);
                    if (img != null) {
                        all.add(new ImageData(img, label, imgFile.getAbsolutePath()));
                    }
                } catch (Exception e) {
                    System.err.println("Eroare la citire: " + imgFile.getName());
                }
            }

            Collections.shuffle(all);
            int trainCount = (int) (all.size() * trainRatio);
            split.train.addAll(all.subList(0, trainCount));
            split.test.addAll(all.subList(trainCount, all.size()));
        }

        return split;
    }
}
