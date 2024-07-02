package View;

import Controller.Main;
import Model.Location;
import Model.Pair;
import Model.Participant;
import Model.SpinfoodEvent;

import javax.swing.*;
import java.awt.*;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.PrintStream;
import java.util.*;
import java.util.List;

/**
 * The graphical user interface for the event.
 */

public class GUI {
    private JFrame frame;
    private JPanel panel;
    private String language = "Deutsch";
    private SpinfoodEvent event1;
    private List<List<String>> inputParticipantsList;

    public void createAndShowGUI() {
        frame = new JFrame("Spinfood Event");
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        showLanguageSelectionScreen();

        frame.setSize(1200, 800);
        frame.setLocationRelativeTo(null);
        frame.setVisible(true);
    }

    private void showLanguageSelectionScreen() {
        panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));

        JLabel welcomeLabel = new JLabel("" +
                "<html>Willkommen ins Spinfood Event!<br>" +
                "Welcome to the Spinfood Event!<br><br><br>" +
                "Wählen Sie eine Sprache aus:<br>" +
                "Choose a language:</html>", SwingConstants.CENTER);
        welcomeLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        String[] languages = {"Deutsch", "English"};
        JComboBox<String> languageComboBox = new JComboBox<>(languages);
        languageComboBox.setSelectedIndex(0);  // default Deutsch
        languageComboBox.setAlignmentX(Component.CENTER_ALIGNMENT);
        languageComboBox.addActionListener(e -> language = (String) languageComboBox.getSelectedItem());
        Dimension comboBoxSize = new Dimension(100, languageComboBox.getPreferredSize().height);
        languageComboBox.setMaximumSize(comboBoxSize);

        JButton startButton = new JButton("Start");
        startButton.setAlignmentX(Component.CENTER_ALIGNMENT);
        startButton.addActionListener(e -> showFileSelectionScreen());

        panel.add(Box.createVerticalGlue());
        panel.add(welcomeLabel);
        panel.add(Box.createRigidArea(new Dimension(0, 20)));
        panel.add(languageComboBox);
        panel.add(Box.createRigidArea(new Dimension(0, 20)));
        panel.add(startButton);
        panel.add(Box.createVerticalGlue());

        frame.getContentPane().removeAll();
        frame.getContentPane().add(panel);
        frame.revalidate();
        frame.repaint();
    }

    private void showFileSelectionScreen() {
        panel = new JPanel();
        panel.setLayout(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(10, 10, 10, 10);

        JLabel participantLabel = new JLabel(language.equals("Deutsch") ? "Dateipfad der Teilnehmerliste:" : "File path of the list of participants:");
        JTextField participantField = new JTextField(20);
        JButton participantButton = new JButton("Browse");
        participantButton.addActionListener(e -> chooseFile(participantField));

        JLabel partyLocationLabel = new JLabel(language.equals("Deutsch") ? "Dateipfad der Party-Location:" : "File path of the party location:");
        JTextField partyLocationField = new JTextField(20);
        JButton partyLocationButton = new JButton("Browse");
        partyLocationButton.addActionListener(e -> chooseFile(partyLocationField));

        JButton readFilesButton = new JButton(language.equals("Deutsch") ? "Datei einlesen" : "Read files");
        readFilesButton.addActionListener(e -> readFiles(participantField.getText(), partyLocationField.getText()));

        gbc.gridx = 0;
        gbc.gridy = 0;
        panel.add(participantLabel, gbc);
        gbc.gridx = 1;
        panel.add(participantField, gbc);
        gbc.gridx = 2;
        panel.add(participantButton, gbc);

        gbc.gridx = 0;
        gbc.gridy = 1;
        panel.add(partyLocationLabel, gbc);
        gbc.gridx = 1;
        panel.add(partyLocationField, gbc);
        gbc.gridx = 2;
        panel.add(partyLocationButton, gbc);

        gbc.gridx = 1;
        gbc.gridy = 2;
        panel.add(readFilesButton, gbc);

        frame.getContentPane().removeAll();
        frame.getContentPane().add(panel);
        frame.revalidate();
        frame.repaint();
    }

    private void chooseFile(JTextField textField) {
        JFileChooser fileChooser = new JFileChooser();
        int result = fileChooser.showOpenDialog(frame);
        if (result == JFileChooser.APPROVE_OPTION) {
            File selectedFile = fileChooser.getSelectedFile();
            textField.setText(selectedFile.getAbsolutePath());
        }
    }

    private void readFiles(String filepathInputList, String filepathPartyLocation) {
        try {
            inputParticipantsList = Main.readCsv(filepathInputList);
            List<String> partyLocationList = Main.readCsv(filepathPartyLocation).get(0);

            Location partyLocation = new Location(
                    Double.parseDouble(partyLocationList.get(0)),
                    Double.parseDouble(partyLocationList.get(1))
            );
            event1 = new SpinfoodEvent(partyLocation);
            event1.createInitialParticipantsAndPairs(inputParticipantsList);

            showSuccessfulStartScreen(event1);
        } catch (Exception e) {
            String message = language.equals("Deutsch") ? "Dateien können nicht erfolgreich gelesen werden!" : "Files cannot be read successfully!";
            JOptionPane.showMessageDialog(frame, message, "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void showSuccessfulStartScreen(SpinfoodEvent event1) {
        panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));

        JLabel successfulLabel = new JLabel(language.equals("Deutsch") ? "Dateien erfolgreich eingelesen!" : "Files read successfully!", SwingConstants.CENTER);
        successfulLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        successfulLabel.setBorder(BorderFactory.createEmptyBorder(10, 0, 10, 0));

        String participantsText = language.equals("Deutsch") ? "Anzahl der Teilnehmende: " : "Number of participants: ";
        String pairsText = language.equals("Deutsch") ? "Anzahl der angemeldeten Pärchen: " : "Number of pairs upon registration: ";
        String kitchensText = language.equals("Deutsch") ? "Anzahl der Küche: " : "Number of kitchens: ";

        JLabel participantsLabel = new JLabel(participantsText + event1.getParticipants().size(), SwingConstants.CENTER);
        JLabel pairsLabel = new JLabel(pairsText + event1.getPairs().size(), SwingConstants.CENTER);
        JLabel kitchensLabel = new JLabel(kitchensText + event1.getKitchens().size(), SwingConstants.CENTER);

        participantsLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        pairsLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        kitchensLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        JButton startPairingButton = new JButton(language.equals("Deutsch") ? "Pairbildung fortfahren" : "Continue with pairing");
        startPairingButton.setAlignmentX(Component.CENTER_ALIGNMENT);
        startPairingButton.addActionListener(e -> showPairingScreen(false));

        panel.add(Box.createVerticalGlue());
        panel.add(successfulLabel);
        panel.add(Box.createRigidArea(new Dimension(0, 20)));
        panel.add(participantsLabel);
        panel.add(pairsLabel);
        panel.add(kitchensLabel);
        panel.add(Box.createRigidArea(new Dimension(0, 20)));
        panel.add(startPairingButton);
        panel.add(Box.createVerticalGlue());

        frame.getContentPane().removeAll();
        frame.getContentPane().add(panel);
        frame.revalidate();
        frame.repaint();
    }

    private void showPairingScreen(boolean change) {
        JPanel pairingPanel = new JPanel();
        pairingPanel.setLayout(new BoxLayout(pairingPanel, BoxLayout.Y_AXIS));

        JLabel pairingLabel = new JLabel(language.equals("Deutsch") ? "Paarbildung" : "Matching Pairs", SwingConstants.CENTER);
        pairingLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        pairingLabel.setBorder(BorderFactory.createEmptyBorder(20, 0, 20, 0));
        JLabel changeImportanceLabel = new JLabel(language.equals("Deutsch") ? "Wichtigkeit der Kriterien ändern" : "Change Importance of Criteria", SwingConstants.CENTER);
        changeImportanceLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        changeImportanceLabel.setBorder(BorderFactory.createEmptyBorder(20, 0, 20, 0));

        String headerMessage = language.equals("Deutsch")
                ? "Bitte wählen Sie die Wichtigkeit der folgenden Kriterien aus (1 - wichtigste; 5 - am wenigsten wichtig):"
                : "Please choose the importance of the following criteria (1 - most important; 5 - least important):";
        JLabel criteriaMessageLabel = new JLabel(headerMessage, SwingConstants.CENTER);
        criteriaMessageLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        criteriaMessageLabel.setBorder(BorderFactory.createEmptyBorder(10, 0, 10, 0));

        String[] criteriaOptions = {"1", "2", "3", "4", "5"};

        JComboBox<String> foodPreferenceComboBox = new JComboBox<>(criteriaOptions);
        JComboBox<String> ageDifferenceComboBox = new JComboBox<>(criteriaOptions);
        JComboBox<String> genderDiversityComboBox = new JComboBox<>(criteriaOptions);
        JComboBox<String> pathDistanceComboBox = new JComboBox<>(criteriaOptions);
        JComboBox<String> elementsComboBox = new JComboBox<>(criteriaOptions);

        String[] criteriaLabels = {
                language.equals("Deutsch") ? "Ähnliche Essenspräferenzen" : "Similar Food Preference",
                language.equals("Deutsch") ? "Ähnliches Alter" : "Similar Age",
                language.equals("Deutsch") ? "Vielfältige Geschlechter" : "Diverse Gender",
                language.equals("Deutsch") ? "Minimale Pfadlänge" : "Minimal Path Distance",
                language.equals("Deutsch") ? "Anzahl der Elemente" : "Number of Elements"
        };

        JPanel criteriaPanel = new JPanel();
        criteriaPanel.setLayout(new GridLayout(5, 2, 10, 10));
        criteriaPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        criteriaPanel.add(new JLabel(criteriaLabels[0]));
        criteriaPanel.add(foodPreferenceComboBox);
        criteriaPanel.add(new JLabel(criteriaLabels[1]));
        criteriaPanel.add(ageDifferenceComboBox);
        criteriaPanel.add(new JLabel(criteriaLabels[2]));
        criteriaPanel.add(genderDiversityComboBox);
        criteriaPanel.add(new JLabel(criteriaLabels[3]));
        criteriaPanel.add(pathDistanceComboBox);
        criteriaPanel.add(new JLabel(criteriaLabels[4]));
        criteriaPanel.add(elementsComboBox);

        JButton startPairingButton;
        if (!change)
            startPairingButton = new JButton(language.equals("Deutsch") ? "Paarbildung anfangen" : "Start pairing");
        else startPairingButton = new JButton(language.equals("Deutsch") ? "Änderungen Anwenden" : "Apply Changes");
        startPairingButton.setAlignmentX(Component.CENTER_ALIGNMENT);
        startPairingButton.addActionListener(e -> {
            boolean valid = checkCriteriaSelection(
                    foodPreferenceComboBox,
                    ageDifferenceComboBox,
                    genderDiversityComboBox,
                    pathDistanceComboBox,
                    elementsComboBox
            );

            if (valid) {
                int foodPreference = Integer.parseInt((String) foodPreferenceComboBox.getSelectedItem());
                int ageDifference = Integer.parseInt((String) ageDifferenceComboBox.getSelectedItem());
                int genderDiversity = Integer.parseInt((String) genderDiversityComboBox.getSelectedItem());

                int[] criteriaImportance = {foodPreference, ageDifference, genderDiversity};
                int[] adjustedCriteria = adjustCriteriaForPairs(criteriaImportance);

                if (!change) {
                    event1.createPairs(adjustedCriteria[0], adjustedCriteria[1], adjustedCriteria[2]);
                    System.out.println("Original Criteria "+ adjustedCriteria[0]+" "+ adjustedCriteria[1]+ " "+adjustedCriteria[2]);
                    showPairingResultsScreen();
                } else {
                    SpinfoodEvent newEvent = new SpinfoodEvent(event1.getAfterDinnerPartyLocation());
                    newEvent.createInitialParticipantsAndPairs(inputParticipantsList);
                    System.out.println("New Criteria "+ adjustedCriteria[0]+" "+ adjustedCriteria[1]+ " "+adjustedCriteria[2]);
                    newEvent.createPairs(adjustedCriteria[0], adjustedCriteria[1], adjustedCriteria[2]);
                    showDoublePairingResultsScreen(newEvent);
                }
            } else {
                String message = language.equals("Deutsch") ? "Bitte wählen Sie jede Bewertung von 1 bis 5 genau einmal aus!" : "Please make sure to choose each ranking from 1 to 5 exactly once!";
                JOptionPane.showMessageDialog(frame, message, "Warnung", JOptionPane.WARNING_MESSAGE);
            }
        });

        pairingPanel.add(Box.createVerticalGlue());
        if (!change)
            pairingPanel.add(pairingLabel);
        else
            pairingPanel.add(changeImportanceLabel);
        pairingPanel.add(criteriaMessageLabel);
        pairingPanel.add(criteriaPanel);
        pairingPanel.add(Box.createRigidArea(new Dimension(0, 20)));
        pairingPanel.add(startPairingButton);
        pairingPanel.add(Box.createVerticalGlue());

        frame.getContentPane().removeAll();
        frame.getContentPane().add(pairingPanel);
        frame.revalidate();
        frame.repaint();
    }

    private boolean checkCriteriaSelection(
            JComboBox<String> foodPreferenceComboBox,
            JComboBox<String> ageDifferenceComboBox,
            JComboBox<String> genderDiversityComboBox,
            JComboBox<String> pathDistanceComboBox,
            JComboBox<String> elementsComboBox
    ) {
        Set<String> selectedCriteria = new HashSet<>();
        selectedCriteria.add((String) foodPreferenceComboBox.getSelectedItem());
        selectedCriteria.add((String) ageDifferenceComboBox.getSelectedItem());
        selectedCriteria.add((String) genderDiversityComboBox.getSelectedItem());
        selectedCriteria.add((String) pathDistanceComboBox.getSelectedItem());
        selectedCriteria.add((String) elementsComboBox.getSelectedItem());

        return selectedCriteria.size() == 5 && selectedCriteria.containsAll(Set.of("1", "2", "3", "4", "5"));
    }

    private int[] adjustCriteriaForPairs(int[] criteria) {
        if (criteria == null || criteria.length == 0) {
            return new int[0];
        }
        int[] sortedCriteria = criteria.clone();
        Arrays.sort(sortedCriteria);
        Map<Integer, Integer> valueToRank = new HashMap<>();
        int rank = 1;
        for (int i = 0; i < sortedCriteria.length; i++) {
            if (!valueToRank.containsKey(sortedCriteria[i])) {
                valueToRank.put(sortedCriteria[i], rank);
                rank++;
            }
        }
        int[] result = new int[criteria.length];
        for (int i = 0; i < criteria.length; i++) {
            result[i] = valueToRank.get(criteria[i]);
        }
        return result;
    }

    private void showPairingResultsScreen() {
        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));

        JLabel successfulLabel = new JLabel(language.equals("Deutsch") ? "Paarbildung erfolgreich durchgeführt!" : "Building pairs was successful!", SwingConstants.CENTER);
        successfulLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        successfulLabel.setBorder(BorderFactory.createEmptyBorder(10, 0, 10, 0));

        panel.add(Box.createVerticalGlue());
        panel.add(successfulLabel);

        helpShowPairingResultsScreen(event1, panel);

        JPanel buttonsPanel = new JPanel(new FlowLayout(FlowLayout.CENTER));

        JButton changeImportanceButton = new JButton(language.equals("Deutsch") ? "Wichtigkeit ändern" : "Change Importance");
        JButton adjustManuallyButton = new JButton(language.equals("Deutsch") ? "Manuell anpassen" : "Adjust Manually");
        JButton continueButton = new JButton(language.equals("Deutsch") ? "Weiter zur Gruppenerstellung" : "Continue with Building Groups");

        changeImportanceButton.addActionListener(e -> showPairingScreen(true));
        adjustManuallyButton.addActionListener(e -> showManualAdjustmentScreen());
        continueButton.addActionListener(e -> showGroupingScreen());

        buttonsPanel.add(changeImportanceButton);
        buttonsPanel.add(adjustManuallyButton);
        buttonsPanel.add(continueButton);


        panel.add(Box.createRigidArea(new Dimension(0, 20)));
        panel.add(buttonsPanel);
        panel.add(Box.createVerticalGlue());

        frame.getContentPane().removeAll();
        frame.getContentPane().add(panel);
        frame.revalidate();
        frame.repaint();
    }

    private void helpShowPairingResultsScreen(SpinfoodEvent event, JPanel panel) {
        JTextArea metricsArea = new JTextArea();
        metricsArea.setEditable(false);
        metricsArea.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
        PrintStream originalPrintStream = System.out;
        PrintStream newPrintStream = new PrintStream(outputStream);
        System.setOut(newPrintStream);
        event.showMetricsOfPairs();
        event.numberThePairs();
        System.setOut(originalPrintStream);
        String metricsOutput = outputStream.toString();
        metricsArea.setText(metricsOutput);

        String[] columnNames;
        if (language.equals("Deutsch")) {
            columnNames = new String[]{"Pärchen Nr.", "Teilnehmer 1", "Teilnehmer 2", "Essenspräferenz", "Eingetragen als Pärchen"};
        } else {
            columnNames = new String[]{"Pair No.", "Participant 1", "Participant 2", "Food Preference", "Registered As Pair"};
        }
        Object[][] rowData = new Object[event.getPairs().size()][5];
        int rowIndex = 0;
        for (Pair pair : event.getPairs()) {
            rowData[rowIndex][0] = pair.getNumber();
            rowData[rowIndex][1] = pair.getParticipant1().getName();
            rowData[rowIndex][2] = pair.getParticipant2().getName();
            rowData[rowIndex][3] = pair.getFoodPreference();
            rowData[rowIndex][4] = pair.isRegisteredAsPair();
            rowIndex++;
        }

        JTable pairsTable = new JTable(rowData, columnNames);
        pairsTable.setFillsViewportHeight(true);
        JScrollPane tableScrollPane = new JScrollPane(pairsTable);
        tableScrollPane.setBorder(BorderFactory.createTitledBorder(language.equals("Deutsch") ? "Pärchenliste" : "Pairs List"));

        String[] columnNames2;
        if (language.equals("Deutsch")) {
            columnNames2 = new String[]{"Name", "Essenspräferenz", "Alter", "Geschlecht", "Verfügbare Küche"};
        } else {
            columnNames2 = new String[]{"Name", "Food Preference", "Age", "Gender", "Available Kitchen"};
        }
        List<Participant> successors = event.getSuccessorParticipants();
        Object[][] rowData2 = new Object[successors.size()][5];
        rowIndex = 0;
        for (Participant participant : successors) {
            rowData2[rowIndex][0] = participant.getName();
            rowData2[rowIndex][1] = participant.getFoodPreference();
            rowData2[rowIndex][2] = participant.getAge();
            rowData2[rowIndex][3] = participant.getGender();
            if (participant.getKitchen() == null)
                rowData2[rowIndex][4] = "NO";
            else rowData2[rowIndex][4] = participant.getKitchen().getExists();
            rowIndex++;
        }
        JTable successorsTable = new JTable(rowData2, columnNames2);
        successorsTable.setFillsViewportHeight(true);
        JScrollPane successorsScrollPane = new JScrollPane(successorsTable);
        successorsScrollPane.setBorder(BorderFactory.createTitledBorder(language.equals("Deutsch") ? "Nachrückende" : "Successors"));

        panel.add(metricsArea);
        panel.add(tableScrollPane);
        panel.add(successorsScrollPane);
    }

    private void showDoublePairingResultsScreen(SpinfoodEvent newEvent) {
        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));

        JLabel comparisonLabel = new JLabel(language.equals("Deutsch") ? "Vergleich der Pärchenlisten" : "Compare Pairing Results", SwingConstants.CENTER);
        comparisonLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        comparisonLabel.setBorder(BorderFactory.createEmptyBorder(20, 0, 20, 0));

        // Create a panel for the two lists side-by-side
        JPanel listsPanel = new JPanel();
        listsPanel.setLayout(new GridLayout(1, 2, 20, 0));

        // Original List
        JPanel originalListPanel = new JPanel();
        originalListPanel.setLayout(new BoxLayout(originalListPanel, BoxLayout.Y_AXIS));

        JLabel originalListLabel = new JLabel(language.equals("Deutsch") ? "Originale Pärchenliste" : "Original Pairing List", SwingConstants.CENTER);
        originalListLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        originalListLabel.setBorder(BorderFactory.createEmptyBorder(10, 0, 10, 0));
        originalListPanel.add(originalListLabel);

        helpShowPairingResultsScreen(event1, originalListPanel);

        // New List
        JPanel newListPanel = new JPanel();
        newListPanel.setLayout(new BoxLayout(newListPanel, BoxLayout.Y_AXIS));

        JLabel newListLabel = new JLabel(language.equals("Deutsch") ? "Neue Pärchenliste" : "New Pairing List", SwingConstants.CENTER);
        newListLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        newListLabel.setBorder(BorderFactory.createEmptyBorder(10, 0, 10, 0));
        newListPanel.add(newListLabel);

        helpShowPairingResultsScreen(newEvent, newListPanel);

        listsPanel.add(originalListPanel);
        listsPanel.add(newListPanel);

        panel.add(comparisonLabel);
        panel.add(listsPanel);

        JLabel chooseListLabel = new JLabel(language.equals("Deutsch") ? "Bitte wählen Sie eine der Listen aus:" : "Please choose one of the lists:");

        JPanel buttonsPanel = new JPanel(new FlowLayout(FlowLayout.CENTER));
        JButton takeOldListButton = new JButton(language.equals("Deutsch") ? "Originaleliste" : "Original List");
        JButton takeNewListButton = new JButton(language.equals("Deutsch") ? "Neue Liste" : "New List");
        takeOldListButton.addActionListener(e -> showPairingResultsScreen());
        takeNewListButton.addActionListener(e -> {
            this.event1 = newEvent;
            showPairingResultsScreen();
        });
        buttonsPanel.add(takeOldListButton);
        buttonsPanel.add(takeNewListButton);

        panel.add(Box.createRigidArea(new Dimension(0, 20)));
        panel.add(chooseListLabel);
        panel.add(buttonsPanel);

        frame.getContentPane().removeAll();
        frame.getContentPane().add(panel);
        frame.revalidate();
        frame.repaint();
    }


    private void showManualAdjustmentScreen() {
        // Implement the screen where users can manually adjust the pairs.
        // Placeholder for future manual adjustments
        JOptionPane.showMessageDialog(frame, "Manual adjustment screen is not yet implemented.");
    }

    private void showGroupingScreen() {
        // Implement the screen for building groups
    }



}