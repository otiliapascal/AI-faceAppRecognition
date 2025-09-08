package features;

import java.awt.image.BufferedImage;
import java.awt.Color;
import java.util.ArrayList;

public class HOGExtractor {

    public static double[] extract(BufferedImage img) {
        int cellSize = 8;
        int bins = 9;

        int width = img.getWidth();
        int height = img.getHeight();

        double[][] gray = new double[height][width];
        for (int y = 0; y < height; y++) {
            for (int x = 0; x < width; x++) {
                Color c = new Color(img.getRGB(x, y));
                gray[y][x] = 0.299 * c.getRed() + 0.587 * c.getGreen() + 0.114 * c.getBlue();
            }
        }

        double[][] gradX = new double[height][width];
        double[][] gradY = new double[height][width];
        for (int y = 1; y < height - 1; y++) {
            for (int x = 1; x < width - 1; x++) {
                gradX[y][x] = gray[y][x + 1] - gray[y][x - 1];
                gradY[y][x] = gray[y - 1][x] - gray[y + 1][x];
            }
        }

        double[][] magnitude = new double[height][width];
        double[][] orientation = new double[height][width];
        for (int y = 0; y < height; y++) {
            for (int x = 0; x < width; x++) {
                magnitude[y][x] = Math.hypot(gradX[y][x], gradY[y][x]);
                orientation[y][x] = Math.toDegrees(Math.atan2(gradY[y][x], gradX[y][x]));
                if (orientation[y][x] < 0) orientation[y][x] += 180;
            }
        }

        int cellX = width / cellSize;
        int cellY = height / cellSize;
        double[][][] histograms = new double[cellY][cellX][bins];

        for (int y = 0; y < cellY; y++) {
            for (int x = 0; x < cellX; x++) {
                for (int i = 0; i < cellSize; i++) {
                    for (int j = 0; j < cellSize; j++) {
                        int px = x * cellSize + j;
                        int py = y * cellSize + i;
                        if (px >= width || py >= height) continue;

                        double angle = orientation[py][px];
                        double mag = magnitude[py][px];
                        int bin = (int)(angle / (180.0 / bins));
                        bin = Math.min(bin, bins - 1);
                        histograms[y][x][bin] += mag;
                    }
                }
            }
        }

        ArrayList<Double> descriptor = new ArrayList<>();
        for (int y = 0; y < cellY - 1; y++) {
            for (int x = 0; x < cellX - 1; x++) {
                double[] block = new double[bins * 4];
                int idx = 0;
                for (int dy = 0; dy < 2; dy++) {
                    for (int dx = 0; dx < 2; dx++) {
                        for (int b = 0; b < bins; b++) {
                            block[idx++] = histograms[y + dy][x + dx][b];
                        }
                    }
                }

                double norm = 0;
                for (double val : block) norm += val * val;
                norm = Math.sqrt(norm) + 1e-6;
                for (double val : block) descriptor.add(val / norm);
            }
        }

        double[] result = new double[descriptor.size()];
        for (int i = 0; i < result.length; i++) result[i] = descriptor.get(i);
        return result;
    }
}
