package ui;

import org.bytedeco.opencv.opencv_core.*;
import org.bytedeco.opencv.opencv_videoio.VideoCapture;
import org.bytedeco.opencv.global.opencv_imgcodecs;
import org.bytedeco.opencv.global.opencv_imgproc;

import java.io.File;

public class WebcamCapturer {

    public static void captureAndSave(String name, int count, File outputFolder) {
        VideoCapture camera = new VideoCapture(0);
        if (!camera.isOpened()) {
            System.out.println("Nu s-a putut deschide camera!");
            return;
        }

        Mat frame = new Mat();
        int saved = 0;

        System.out.println("Capturare imagini pentru: " + name);
        while (saved < count) {
            camera.read(frame);
            if (!frame.empty()) {
                // Redimensionăm la 128x128
                Mat resized = new Mat();
                opencv_imgproc.resize(frame, resized, new Size(128, 128));

                // Salvăm imaginea
                String filename = new File(outputFolder, name + "_" + saved + ".jpg").getAbsolutePath();
                opencv_imgcodecs.imwrite(filename, resized);
                
                saved++;

                try {
                    Thread.sleep(100); // mic delay pentru a captura imagini diferite
                } catch (InterruptedException e) {
                    break;
                }
            }
        }

        camera.release();
        System.out.println("Captură completă.");
    }
}
