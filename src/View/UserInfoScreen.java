package View;

import javax.swing.*;
import javax.swing.border.LineBorder;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.ResourceBundle;

public class UserInfoScreen extends JFrame {
    private ResourceBundle messages;
    private JTextField nameText, ageText, storyText, longitudeText, latitudeText, partnerText, partnerAgeText, partnerSexText;
    private JComboBox<String> foodPrefCombo, sexCombo, kitchenCombo;
    private JCheckBox coupleCheckBox;

    public UserInfoScreen(ResourceBundle messages) {
        this.messages = messages;

        // Setze den Fenstertitel
        setTitle(messages.getString("form.title"));
        setSize(800, 800);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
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
        JLabel infoLabel = new JLabel(messages.getString("info.label"));
        infoLabel.setForeground(Color.BLUE);
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.gridwidth = 2;
        panel.add(infoLabel, gbc);
        gbc.gridwidth = 1;

        // Erstelle Labels und Eingabefelder
        JLabel nameLabel = new JLabel(messages.getString("name.label"));
        gbc.gridx = 0;
        gbc.gridy = 1;
        panel.add(nameLabel, gbc);

        nameText = new JTextField(20);
        gbc.gridx = 1;
        gbc.gridy = 1;
        panel.add(nameText, gbc);

        JLabel foodPrefLabel = new JLabel(messages.getString("foodPref.label"));
        gbc.gridx = 0;
        gbc.gridy = 2;
        panel.add(foodPrefLabel, gbc);

        String[] foodOptions = {messages.getString("foodPref.none"), messages.getString("foodPref.meat"), messages.getString("foodPref.veggie"), messages.getString("foodPref.vegan")};
        foodPrefCombo = new JComboBox<>(foodOptions);
        gbc.gridx = 1;
        gbc.gridy = 2;
        panel.add(foodPrefCombo, gbc);

        JLabel ageLabel = new JLabel(messages.getString("age.label"));
        gbc.gridx = 0;
        gbc.gridy = 3;
        panel.add(ageLabel, gbc);

        ageText = new JTextField(20);
        gbc.gridx = 1;
        gbc.gridy = 3;
        panel.add(ageText, gbc);

        JLabel sexLabel = new JLabel(messages.getString("sex.label"));
        gbc.gridx = 0;
        gbc.gridy = 4;
        panel.add(sexLabel, gbc);

        String[] sexOptions = {messages.getString("sex.female"), messages.getString("sex.male"), messages.getString("sex.other")};
        sexCombo = new JComboBox<>(sexOptions);
        gbc.gridx = 1;
        gbc.gridy = 4;
        panel.add(sexCombo, gbc);

        JLabel kitchenLabel = new JLabel(messages.getString("kitchen.label"));
        gbc.gridx = 0;
        gbc.gridy = 5;
        panel.add(kitchenLabel, gbc);

        String[] kitchenOptions = {messages.getString("kitchen.no"), messages.getString("kitchen.yes"), messages.getString("kitchen.maybe")};
        kitchenCombo = new JComboBox<>(kitchenOptions);
        gbc.gridx = 1;
        gbc.gridy = 5;
        panel.add(kitchenCombo, gbc);

        JLabel storyLabel = new JLabel(messages.getString("story.label"));
        gbc.gridx = 0;
        gbc.gridy = 6;
        panel.add(storyLabel, gbc);

        storyText = new JTextField(20);
        gbc.gridx = 1;
        gbc.gridy = 6;
        panel.add(storyText, gbc);

        JLabel longitudeLabel = new JLabel(messages.getString("longitude.label"));
        gbc.gridx = 0;
        gbc.gridy = 7;
        panel.add(longitudeLabel, gbc);

        longitudeText = new JTextField(20);
        gbc.gridx = 1;
        gbc.gridy = 7;
        panel.add(longitudeText, gbc);

        JLabel latitudeLabel = new JLabel(messages.getString("latitude.label"));
        gbc.gridx = 0;
        gbc.gridy = 8;
        panel.add(latitudeLabel, gbc);

        latitudeText = new JTextField(20);
        gbc.gridx = 1;
        gbc.gridy = 8;
        panel.add(latitudeText, gbc);

        // Erstelle "Paaranmeldung" Checkbox
        JLabel coupleLabel = new JLabel(messages.getString("couple.label"));
        gbc.gridx = 0;
        gbc.gridy = 9;
        panel.add(coupleLabel, gbc);

        coupleCheckBox = new JCheckBox();
        gbc.gridx = 1;
        gbc.gridy = 9;
        panel.add(coupleCheckBox, gbc);

        // Setze Checkbox Aktion, um Partnerfelder zu aktivieren/deaktivieren
        coupleCheckBox.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                boolean selected = coupleCheckBox.isSelected();
                partnerText.setEnabled(selected);
                partnerAgeText.setEnabled(selected);
                partnerSexText.setEnabled(selected);
            }
        });

        JLabel partnerLabel = new JLabel(messages.getString("partnerName.label"));
        gbc.gridx = 0;
        gbc.gridy = 10;
        panel.add(partnerLabel, gbc);

        partnerText = new JTextField(20);
        partnerText.setEnabled(false);
        gbc.gridx = 1;
        gbc.gridy = 10;
        panel.add(partnerText, gbc);

        JLabel partnerAgeLabel = new JLabel(messages.getString("partnerAge.label"));
        gbc.gridx = 0;
        gbc.gridy = 11;
        panel.add(partnerAgeLabel, gbc);

        partnerAgeText = new JTextField(20);
        partnerAgeText.setEnabled(false);
        gbc.gridx = 1;
        gbc.gridy = 11;
        panel.add(partnerAgeText, gbc);

        JLabel partnerSexLabel = new JLabel(messages.getString("partnerSex.label"));
        gbc.gridx = 0;
        gbc.gridy = 12;
        panel.add(partnerSexLabel, gbc);

        partnerSexText = new JTextField(20);
        partnerSexText.setEnabled(false);
        gbc.gridx = 1;
        gbc.gridy = 12;
        panel.add(partnerSexText, gbc);

        // Erstelle Button-Panel
        JPanel buttonPanel = new JPanel();
        gbc.gridx = 0;
        gbc.gridy = 13;
        gbc.gridwidth = 2;
        gbc.anchor = GridBagConstraints.CENTER;
        panel.add(buttonPanel, gbc);

        // Erstelle "Weiter" Button
        JButton continueButton = new JButton(messages.getString("continue.button"));
        JButton cancelButton = new JButton(messages.getString("cancel.button"));

        // Setze gleiche Größe für beide Buttons
        Dimension buttonSize = new Dimension(100, 30);
        continueButton.setPreferredSize(buttonSize);
        cancelButton.setPreferredSize(buttonSize);

        buttonPanel.add(continueButton);
        buttonPanel.add(cancelButton);

        // Setze Button-Aktionen
        continueButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                if (validateInputs()) {
                    // Informationen gespeichert, jetzt zeige das Bestätigungsfenster
                    showConfirmationDialog();
                } else {
                    JOptionPane.showMessageDialog(null, messages.getString("fill.all.fields"));
                }
            }
        });

        cancelButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                // Fenster schließen
                dispose();
            }
        });
    }

    private void showConfirmationDialog() {
        // Zeige das Bestätigungsfenster
        int option = JOptionPane.showOptionDialog(this, messages.getString("saved.message"),
                messages.getString("confirmation.title"), JOptionPane.YES_NO_OPTION, JOptionPane.INFORMATION_MESSAGE,
                null, new Object[]{messages.getString("ok.button"), messages.getString("continue.button")}, null);

        // Wenn der Benutzer auf "Weiter" klickt, zeige das neue Fenster für die Auswahl der Kriterien und schließe das aktuelle Fenster
        if (option == 1) {
            new MatchCriteriaScreen(messages);
            dispose();
        }
    }

    // Validierungsfunktion, um sicherzustellen, dass entweder die ersten 8 Felder oder alle Felder ausgefüllt sind
    private boolean validateInputs() {
        boolean firstEightFilled = !nameText.getText().trim().isEmpty() &&
                !ageText.getText().trim().isEmpty() &&
                sexCombo.getSelectedIndex() != -1 &&
                foodPrefCombo.getSelectedIndex() != -1 &&
                kitchenCombo.getSelectedIndex() != -1 &&
                !storyText.getText().trim().isEmpty() &&
                !longitudeText.getText().trim().isEmpty() &&
                !latitudeText.getText().trim().isEmpty();

        boolean allFieldsFilled = firstEightFilled &&
                !partnerText.getText().trim().isEmpty() &&
                !partnerAgeText.getText().trim().isEmpty() &&
                !partnerSexText.getText().trim().isEmpty();

        if (!firstEightFilled || (coupleCheckBox.isSelected() && !allFieldsFilled)) {
            highlightEmptyFields();
            return false;
        }

        clearHighlighting();
        return true;
    }

    // Hervorheben der leeren Felder
    private void highlightEmptyFields() {
        highlightField(nameText);
        highlightField(ageText);
        highlightField(storyText);
        highlightField(longitudeText);
        highlightField(latitudeText);
        highlightComboBox(sexCombo);
        highlightComboBox(foodPrefCombo);
        highlightComboBox(kitchenCombo);

        if (coupleCheckBox.isSelected()) {
            highlightField(partnerText);
            highlightField(partnerAgeText);
            highlightField(partnerSexText);
        }
    }

    // Entfernen der Hervorhebung von Feldern
    private void clearHighlighting() {
        clearHighlight(nameText);
        clearHighlight(ageText);
        clearHighlight(storyText);
        clearHighlight(longitudeText);
        clearHighlight(latitudeText);
        clearHighlight(sexCombo);
        clearHighlight(foodPrefCombo);
        clearHighlight(kitchenCombo);

        clearHighlight(partnerText);
        clearHighlight(partnerAgeText);
        clearHighlight(partnerSexText);
    }

    // Hervorheben eines Textfeldes
    private void highlightField(JTextField field) {
        if (field.getText().trim().isEmpty() && field.isEnabled()) {
            field.setBorder(new LineBorder(Color.RED, 2));
        } else {
            field.setBorder(UIManager.getBorder("TextField.border"));
        }
    }

    // Hervorheben einer ComboBox
    private void highlightComboBox(JComboBox<?> comboBox) {
        if (comboBox.getSelectedIndex() == -1) {
            comboBox.setBorder(new LineBorder(Color.RED, 2));
        } else {
            comboBox.setBorder(UIManager.getBorder("ComboBox.border"));
        }
    }

    // Entfernen der Hervorhebung von Textfeldern
    private void clearHighlight(JTextField field) {
        field.setBorder(UIManager.getBorder("TextField.border"));
    }

    // Entfernen der Hervorhebung von ComboBoxen
    private void clearHighlight(JComboBox<?> comboBox) {
        comboBox.setBorder(UIManager.getBorder("ComboBox.border"));
    }

}