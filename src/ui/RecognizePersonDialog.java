package ui;

import svm.*;
import features.HOGExtractor;

import javax.swing.*;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.*;
import java.util.*;
import javax.imageio.ImageIO;

import org.bytedeco.opencv.opencv_core.*;
import org.bytedeco.opencv.opencv_videoio.VideoCapture;
import org.bytedeco.opencv.global.opencv_imgproc;

public class RecognizePersonDialog extends JDialog {
    private Map<String, SVMClassifier> models = new HashMap<>();
    private JLabel imageLabel;
    private JLabel resultLabel;
    private volatile boolean running = true;

    public RecognizePersonDialog(JFrame parent, File modelFolder, SVMClassifier headDetector) {
        super(parent, "Recunoaștere Persoană", true);
        setLayout(new BorderLayout());
        setSize(700, 550);
        setLocationRelativeTo(parent);

        Color bg = new Color(240, 230, 250);
        Color purple = new Color(102, 0, 153);

        JPanel mainPanel = new JPanel(new BorderLayout());
        mainPanel.setBackground(bg);
        mainPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        imageLabel = new JLabel();
        imageLabel.setHorizontalAlignment(SwingConstants.CENTER);
        imageLabel.setPreferredSize(new Dimension(640, 400));
        imageLabel.setBorder(BorderFactory.createLineBorder(purple, 2));
        mainPanel.add(imageLabel, BorderLayout.CENTER);

        resultLabel = new JLabel("Se caută persoana...", SwingConstants.CENTER);
        resultLabel.setFont(new Font("Segoe UI", Font.BOLD, 18));
        resultLabel.setForeground(purple);
        resultLabel.setBorder(BorderFactory.createEmptyBorder(10, 0, 10, 0));
        mainPanel.add(resultLabel, BorderLayout.SOUTH);

        add(mainPanel, BorderLayout.CENTER);

        loadModels(modelFolder);

        new Thread(() -> runRecognition(headDetector)).start();

        addWindowListener(new java.awt.event.WindowAdapter() {
            public void windowClosing(java.awt.event.WindowEvent e) {
                running = false;
            }
        });
    }

    private void loadModels(File folder) {
        try {
            File[] files = folder.listFiles((dir, name) -> name.endsWith("_svm.model"));
            if (files == null || files.length == 0) return;

            for (File f : files) {
                ObjectInputStream ois = new ObjectInputStream(new FileInputStream(f));
                PersonSVMModel model = (PersonSVMModel) ois.readObject();
                models.put(model.personName, model.model);
                ois.close();
            }
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, " Eroare la încărcarea modelelor de persoane.");
            dispose();
        }
    }

    private void runRecognition(SVMClassifier headDetector) {
        VideoCapture camera = new VideoCapture(0);
        if (!camera.isOpened()) {
            JOptionPane.showMessageDialog(this, " Camera nu poate fi deschisă.");
            dispose();
            return;
        }

        Mat frame = new Mat();

        while (running) {
            camera.read(frame);
            if (!frame.empty()) {
                BufferedImage img = matToBufferedImage(frame);
                Rectangle headRect = SVMDetector.detectHead(img, headDetector);

                String resultText = "Fără persoană detectată";
                String nameDetected = null;

                if (headRect != null) {
                    BufferedImage head = img.getSubimage(headRect.x, headRect.y, headRect.width, headRect.height);
                    double[] hog = HOGExtractor.extract(head);
                    float[] feat = new float[hog.length];
                    for (int i = 0; i < hog.length; i++) feat[i] = (float) hog[i];

                    float bestScore = Float.NEGATIVE_INFINITY;
                    for (var entry : models.entrySet()) {
                        float score = entry.getValue().score(feat);
                        if (score > bestScore) {
                            bestScore = score;
                            nameDetected = entry.getKey();
                        }
                    }

                    resultText = "Detectat: " + nameDetected + " (score: " + String.format("%.2f", bestScore) + ")";

                    // Desenează chenar verde
                    Graphics2D g = img.createGraphics();
                    g.setColor(Color.GREEN);
                    g.setStroke(new BasicStroke(3));
                    g.drawRect(headRect.x, headRect.y, headRect.width+60, headRect.height+60);
                    g.setFont(new Font("Segoe UI", Font.BOLD, 16));
                    g.drawString(nameDetected, headRect.x, Math.max(15, headRect.y - 5));
                    g.dispose();
                }

                resultLabel.setText(resultText);
                imageLabel.setIcon(new ImageIcon(img.getScaledInstance(640, 400, Image.SCALE_SMOOTH)));
            }
        }

        camera.release();
        dispose();
    }

    private BufferedImage matToBufferedImage(Mat mat) {
        Mat converted = new Mat();
        opencv_imgproc.cvtColor(mat, converted, opencv_imgproc.COLOR_BGR2RGB);
        int width = converted.cols();
        int height = converted.rows();
        int channels = converted.channels();
        byte[] source = new byte[width * height * channels];
        converted.data().get(source);
        BufferedImage image = new BufferedImage(width, height, BufferedImage.TYPE_3BYTE_BGR);
        image.getRaster().setDataElements(0, 0, width, height, source);
        return image;
    }
}
