package View;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.ResourceBundle;
import java.util.HashSet;
import java.util.Set;

public class MatchCriteriaScreen extends JFrame {
    private ResourceBundle messages;
    private Dimension buttonSize = new Dimension(100, 30);
    private JComboBox<Integer>[] priorityComboBoxes;

    public MatchCriteriaScreen(ResourceBundle messages) {
        this.messages = messages;

        // Setze den Fenstertitel
        setTitle(messages.getString("criteria.title"));
        setSize(800, 800);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);  // Fenster zentrieren

        // Verwende GridBagLayout als Layout-Manager
        JPanel panel = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);  // Setze Abstände zwischen den Komponenten

        add(panel);
        placeComponents(panel, gbc);

        // Zeige das Fenster
        setVisible(true);
    }

    private void placeComponents(JPanel panel, GridBagConstraints gbc) {
        gbc.anchor = GridBagConstraints.WEST;
        gbc.fill = GridBagConstraints.HORIZONTAL;

        // Erstelle Hinweislabel
        JLabel criteriaLabel = new JLabel(messages.getString("criteria.question"));
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.gridwidth = 2;
        panel.add(criteriaLabel, gbc);
        gbc.gridwidth = 1;

        JLabel priorityHintLabel = new JLabel(messages.getString("priority.hint"));
        gbc.gridx = 0;
        gbc.gridy = 1;
        gbc.gridwidth = 2;
        panel.add(priorityHintLabel, gbc);
        gbc.gridwidth = 1;

        // Erstelle Labels und ComboBoxen für die Kriterien
        String[] criteria = {
                messages.getString("criteria.foodPref"),
                messages.getString("criteria.ageDiff"),
                messages.getString("criteria.genderDiv"),
                messages.getString("criteria.distance"),
                messages.getString("criteria.pairing")
        };

        priorityComboBoxes = new JComboBox[criteria.length];

        for (int i = 0; i < criteria.length; i++) {
            JLabel label = new JLabel(criteria[i]);
            gbc.gridx = 0;
            gbc.gridy = i + 2;
            panel.add(label, gbc);

            Integer[] priorities = {1, 2, 3, 4, 5};
            priorityComboBoxes[i] = new JComboBox<>(priorities);
            gbc.gridx = 1;
            gbc.gridy = i + 2;
            panel.add(priorityComboBoxes[i], gbc);
        }

        // Erstelle Button-Panel
        JPanel buttonPanel = new JPanel();
        JButton continueButton = new JButton(messages.getString("continue.button"));
        JButton cancelButton = new JButton(messages.getString("cancel.button"));

        // Setze gleiche Größe für beide Buttons
        continueButton.setPreferredSize(buttonSize);
        cancelButton.setPreferredSize(buttonSize);

        buttonPanel.add(continueButton);
        buttonPanel.add(cancelButton);

        gbc.gridx = 0;
        gbc.gridy = criteria.length + 2;
        gbc.gridwidth = 2;
        gbc.anchor = GridBagConstraints.CENTER;
        panel.add(buttonPanel, gbc);

        // Setze Button-Aktionen
        continueButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                if (validateSelection()) {
                    showConfirmationDialog();
                } else {
                    JOptionPane.showMessageDialog(null, messages.getString("criteria.select.error"));
                }
            }
        });

        cancelButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                dispose();
            }
        });
    }

    private boolean validateSelection() {
        Set<Integer> selectedPriorities = new HashSet<>();
        for (JComboBox<Integer> comboBox : priorityComboBoxes) {
            int value = (int) comboBox.getSelectedItem();
            if (selectedPriorities.contains(value)) {
                return false; // Duplikat gefunden
            }
            selectedPriorities.add(value);
        }
        return true;
    }

    private void showConfirmationDialog() {
        JDialog confirmationDialog = new JDialog(this, messages.getString("confirmation.title"), true);
        confirmationDialog.setSize(800, 200);
        confirmationDialog.setLocationRelativeTo(this);

        JPanel panel = new JPanel(new BorderLayout());
        JLabel messageLabel = new JLabel(messages.getString("criteria.selected"), SwingConstants.CENTER);
        panel.add(messageLabel, BorderLayout.CENTER);

        JPanel buttonPanel = new JPanel();
        JButton okButton = new JButton(messages.getString("ok.button"));
        JButton continueButton = new JButton(messages.getString("continue.button"));

        buttonPanel.add(okButton);
        buttonPanel.add(continueButton);
        panel.add(buttonPanel, BorderLayout.SOUTH);

        confirmationDialog.add(panel);

        okButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                confirmationDialog.dispose();
            }
        });

        continueButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {

                String participantFilePath = "/Users/ziyan/Desktop/sp24_gruppe2_alie_laic_sicim/Daten/teilnehmerliste.csv";
                String locationFilePath = "/Users/ziyan/Desktop/sp24_gruppe2_alie_laic_sicim/Daten/teilnehmerliste.csv";
                new PairListScreen(messages, participantFilePath, locationFilePath);
                confirmationDialog.dispose();
                dispose();
            }
        });

        confirmationDialog.setVisible(true);
    }
}
