package ui;

import javax.swing.*;
import java.awt.*;
import java.io.File;

import svm.ModelIO;
import svm.PersonModelTrainer;
import svm.HeadDetectorTrainer;
import svm.SVMClassifier;

public class MainWindow extends JFrame {
    private JLabel resultLabel;

    public MainWindow() {
        setTitle(" Face Recognition App");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(900, 600);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());

        Color accentPurple = new Color(102, 0, 153);
        Color softLavender = new Color(240, 230, 250);
        Font mainFont = new Font("Segoe UI", Font.PLAIN, 16);

        getContentPane().setBackground(softLavender);

        // Rezultat
        resultLabel = new JLabel("Bine ai venit!", SwingConstants.CENTER);
        resultLabel.setFont(new Font("Segoe UI", Font.BOLD, 20));
        resultLabel.setOpaque(true);
        resultLabel.setBackground(softLavender);
        resultLabel.setForeground(accentPurple);
        resultLabel.setBorder(BorderFactory.createEmptyBorder(15, 10, 15, 10));
        add(resultLabel, BorderLayout.NORTH);

        // Panou central cu butoane
        JPanel centerPanel = new JPanel();
        centerPanel.setBackground(softLavender);
        centerPanel.setLayout(new BoxLayout(centerPanel, BoxLayout.Y_AXIS));
        centerPanel.setBorder(BorderFactory.createEmptyBorder(30, 100, 30, 100));

        JButton trainHeadBtn = createStyledButton(" Antrenează detector cap");
        JButton trainPersonsBtn = createStyledButton(" Antrenează persoane");
        JButton addPersonBtn = createStyledButton(" Adaugă persoană");
        JButton selectImagesBtn = createStyledButton(" Selectează imagini");
        JButton recognizeBtn = createStyledButton(" Recunoaște persoană");

        centerPanel.add(trainHeadBtn);
        centerPanel.add(Box.createVerticalStrut(15));
        centerPanel.add(trainPersonsBtn);
        centerPanel.add(Box.createVerticalStrut(30));
        centerPanel.add(addPersonBtn);
        centerPanel.add(Box.createVerticalStrut(15));
        centerPanel.add(selectImagesBtn);
        centerPanel.add(Box.createVerticalStrut(30));
        centerPanel.add(recognizeBtn);

        add(centerPanel, BorderLayout.CENTER);

        // Meniu sus
        JMenuBar menuBar = new JMenuBar();
        menuBar.setBackground(softLavender);

        JMenu trainMenu = new JMenu("Antrenează");
        JMenu imagesMenu = new JMenu("Adaugă imagini");
        JMenu startMenu = new JMenu("Start");

        JMenuItem trainHead = new JMenuItem("Antrenează detector cap");
        JMenuItem trainPersons = new JMenuItem("Antrenează persoane");
        JMenuItem addPerson = new JMenuItem("Adaugă persoană");
        JMenuItem selectImages = new JMenuItem("Selectează imagini");
        JMenuItem recognize = new JMenuItem("Recunoaște persoană");

        trainMenu.add(trainHead);
        trainMenu.add(trainPersons);
        imagesMenu.add(addPerson);
        imagesMenu.add(selectImages);
        startMenu.add(recognize);

        menuBar.add(trainMenu);
        menuBar.add(imagesMenu);
        menuBar.add(startMenu);
        setJMenuBar(menuBar);

        // Acțiuni
        trainHead.addActionListener(e -> trainHeadDetector());
        trainPersons.addActionListener(e -> trainPersons());
        addPerson.addActionListener(e -> addPersonDialog());
        selectImages.addActionListener(e -> openImageManager());
        recognize.addActionListener(e -> recognizePersonDialog());

        // Legăm și butoanele mari
        trainHeadBtn.addActionListener(trainHead.getActionListeners()[0]);
        trainPersonsBtn.addActionListener(trainPersons.getActionListeners()[0]);
        addPersonBtn.addActionListener(addPerson.getActionListeners()[0]);
        selectImagesBtn.addActionListener(selectImages.getActionListeners()[0]);
        recognizeBtn.addActionListener(recognize.getActionListeners()[0]);

        setVisible(true);
    }

    private JButton createStyledButton(String text) {
        JButton button = new JButton(text);
        button.setAlignmentX(Component.CENTER_ALIGNMENT);
        button.setBackground(new Color(153, 102, 204));
        button.setForeground(Color.WHITE);
        button.setFocusPainted(false);
        button.setFont(new Font("Segoe UI", Font.BOLD, 15));
        button.setPreferredSize(new Dimension(300, 40));
        button.setMaximumSize(new Dimension(400, 40));
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
        return button;
    }

    private void trainHeadDetector() {
        JFileChooser chooser = new JFileChooser();
        chooser.setFileSelectionMode(JFileChooser.DIRECTORIES_ONLY);
        chooser.setDialogTitle("Selectează 'src/modelData/'");

        if (chooser.showOpenDialog(this) == JFileChooser.APPROVE_OPTION) {
            File root = chooser.getSelectedFile();
            File positive = new File(root, "positive");
            File negative = new File(root, "negative");

            if (!positive.exists() || !negative.exists()) {
                JOptionPane.showMessageDialog(this, "Folderele 'positive' și 'negative' lipsesc.");
                return;
            }

            SVMClassifier detector = HeadDetectorTrainer.trainFromFolder(positive, negative);
            ModelIO.saveModel(detector, new File("models/detector_cap.model"));
            JOptionPane.showMessageDialog(this, "Modelul detector cap a fost antrenat și salvat.");
        }
    }

    private void trainPersons() {
        JFileChooser chooser = new JFileChooser();
        chooser.setFileSelectionMode(JFileChooser.DIRECTORIES_ONLY);
        chooser.setDialogTitle("Selectează'faces_dataset/'");

        if (chooser.showOpenDialog(this) == JFileChooser.APPROVE_OPTION) {
            File facesDataset = chooser.getSelectedFile();
            File outputModels = new File("models/person_models/");
            PersonModelTrainer.trainAllFromFolder(facesDataset, outputModels);
            JOptionPane.showMessageDialog(this, "Toate modelele au fost antrenate și salvate.");
        }
    }

    private void addPersonDialog() {
        PersonCaptureDialog dialog = new PersonCaptureDialog(this);
        dialog.setVisible(true);

        if (dialog.isConfirmed()) {
            String name = dialog.personName;
            int count = dialog.imageCount;

            File datasetDir = new File("faces_dataset/" + name);
            datasetDir.mkdirs();

            WebcamCapturer.captureAndSave(name, count, datasetDir);
            JOptionPane.showMessageDialog(this, "Captură completă pentru: " + name);
        }
    }

    private void openImageManager() {
        JFileChooser chooser = new JFileChooser("faces_dataset/");
        chooser.setFileSelectionMode(JFileChooser.DIRECTORIES_ONLY);
        chooser.setDialogTitle("Selectează folderul cu imaginile unei persoane");

        if (chooser.showOpenDialog(this) == JFileChooser.APPROVE_OPTION) {
            File selectedFolder = chooser.getSelectedFile();
            new ImageManagerDialog(this, selectedFolder).setVisible(true);
        }
    }

    private void recognizePersonDialog() {
        File modelFolder = new File("models/person_models/");
        File detectorFile = new File("models/detector_cap.model");

        if (!detectorFile.exists()) {
            JOptionPane.showMessageDialog(this, "Modelul detector_cap.model nu există.");
            return;
        }

        SVMClassifier detector = ModelIO.loadModel(detectorFile);
        if (detector == null) {
            JOptionPane.showMessageDialog(this, "Eroare la încărcarea detectorului de cap.");
            return;
        }

        new RecognizePersonDialog(this, modelFolder, detector).setVisible(true);
    }
}
