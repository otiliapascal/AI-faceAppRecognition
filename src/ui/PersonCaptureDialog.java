package ui;

import javax.swing.*;
import java.awt.*;
import java.io.File;

public class PersonCaptureDialog extends JDialog {
    private JTextField nameField;
    private JTextField countField;
    private boolean confirmed = false;

    public String personName;
    public int imageCount;

    public PersonCaptureDialog(JFrame parent) {
        super(parent, "Adaugă persoană", true);
        setLayout(new GridLayout(3, 2, 10, 10));
        setSize(300, 150);
        setLocationRelativeTo(parent);

        add(new JLabel("Nume:"));
        nameField = new JTextField();
        add(nameField);

        add(new JLabel("Număr imagini:"));
        countField = new JTextField("50");
        add(countField);

        JButton okButton = new JButton("OK");
        JButton cancelButton = new JButton("Anulează");

        okButton.addActionListener(e -> {
            personName = nameField.getText().trim();
            try {
                imageCount = Integer.parseInt(countField.getText().trim());
                if (!personName.isEmpty() && imageCount > 0) {
                    confirmed = true;
                    setVisible(false);
                } else {
                    JOptionPane.showMessageDialog(this, "Completează corect toate câmpurile.");
                }
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(this, "Numărul de imagini trebuie să fie valid.");
            }
        });

        cancelButton.addActionListener(e -> setVisible(false));

        add(okButton);
        add(cancelButton);
    }

    public boolean isConfirmed() {
        return confirmed;
    }
}
