package ui;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.io.File;
import java.util.ArrayList;
import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;

public class ImageManagerDialog extends JDialog {
    private JPanel imagePanel;
    private File folder;
    private java.util.List<File> imageFiles = new ArrayList<>();
    private java.util.List<JCheckBox> checkboxes = new ArrayList<>();

    public ImageManagerDialog(JFrame parent, File folder) {
        super(parent, "Gestionare Imagini - " + folder.getName(), true);
        this.folder = folder;
        setSize(800, 600);
        setLocationRelativeTo(parent);

        imagePanel = new JPanel(new GridLayout(0, 4, 10, 10));
        JScrollPane scroll = new JScrollPane(imagePanel);

        JButton deleteButton = new JButton("Șterge imaginile selectate");
        deleteButton.addActionListener(e -> deleteSelectedImages());

        add(scroll, BorderLayout.CENTER);
        add(deleteButton, BorderLayout.SOUTH);

        loadImages();
    }

    private void loadImages() {
        File[] files = folder.listFiles((dir, name) -> name.endsWith(".jpg") || name.endsWith(".png"));
        if (files == null || files.length == 0) {
            JOptionPane.showMessageDialog(this, "Nu există imagini în acest folder.");
            dispose();
            return;
        }

        for (File file : files) {
            try {
                BufferedImage img = ImageIO.read(file);
                if (img != null) {
                    Image scaled = img.getScaledInstance(150, 150, Image.SCALE_SMOOTH);
                    JLabel picLabel = new JLabel(new ImageIcon(scaled));
                    JCheckBox box = new JCheckBox();

                    JPanel panel = new JPanel(new BorderLayout());
                    panel.add(picLabel, BorderLayout.CENTER);
                    panel.add(box, BorderLayout.SOUTH);

                    imagePanel.add(panel);
                    imageFiles.add(file);
                    checkboxes.add(box);
                }
            } catch (Exception e) {
                System.out.println("❌ Eroare la citirea imaginii: " + file.getName());
            }
        }
        revalidate();
    }

    private void deleteSelectedImages() {
        int count = 0;
        for (int i = 0; i < checkboxes.size(); i++) {
            if (checkboxes.get(i).isSelected()) {
                File f = imageFiles.get(i);
                if (f.delete()) count++;
            }
        }
        JOptionPane.showMessageDialog(this, count + " imagini șterse.");
        dispose();
    }
}
