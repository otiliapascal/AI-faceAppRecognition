package ui;

import org.bytedeco.opencv.opencv_core.*;
import org.bytedeco.opencv.opencv_videoio.VideoCapture;
import org.bytedeco.opencv.global.opencv_imgproc;

import javax.swing.*;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.awt.image.DataBufferByte;
import svm.SVMClassifier;
import svm.SVMService;

public class CaptureAndClassifyDialog extends JDialog {
    private JPanel videoPanel;
    private boolean capturing = true;
    private Mat currentFrame;

    public CaptureAndClassifyDialog(JFrame parent, SVMClassifier model, String label) {
        super(parent, "Capturează și clasifică", true);
        setLayout(new BorderLayout());
        setSize(500, 500);
        setLocationRelativeTo(parent);

        videoPanel = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                if (currentFrame != null && !currentFrame.empty()) {
                    BufferedImage img = matToBufferedImage(currentFrame);
                    if (img != null) g.drawImage(img, 0, 0, getWidth(), getHeight(), null);
                }
            }
        };
        add(videoPanel, BorderLayout.CENTER);

        JButton captureBtn = new JButton("Capturează");
        add(captureBtn, BorderLayout.SOUTH);

        VideoCapture camera = new VideoCapture(0);
        if (!camera.isOpened()) {
            JOptionPane.showMessageDialog(this, "Camera nu s-a putut deschide.");
            dispose();
            return;
        }

        // Pornim thread-ul video
        new Thread(() -> {
            Mat frame = new Mat();
            while (capturing) {
                camera.read(frame);
                if (!frame.empty()) {
                    currentFrame = frame.clone();
                    repaint();
                }
                try { Thread.sleep(30); } catch (InterruptedException ignored) {}
            }
            camera.release();
        }).start();

        captureBtn.addActionListener(e -> {
            capturing = false;
            if (currentFrame != null && !currentFrame.empty()) {
                Mat resized = new Mat();
                opencv_imgproc.resize(currentFrame, resized, new Size(128, 128));
                BufferedImage buffered = matToBufferedImage(resized);
                int prediction = SVMService.classify(model, buffered);
                String result = prediction == 1 ? "Imaginea este din clasa: " + label : "Imaginea NU este din clasa: " + label;
                JOptionPane.showMessageDialog(this, result);
            }
            dispose();
        });
    }

    private BufferedImage matToBufferedImage(Mat mat) {
        if (mat == null || mat.empty()) return null;
        int type = BufferedImage.TYPE_3BYTE_BGR;
        BufferedImage img = new BufferedImage(mat.cols(), mat.rows(), type);
        mat.data().get(((DataBufferByte) img.getRaster().getDataBuffer()).getData());
        return img;
    }
}
