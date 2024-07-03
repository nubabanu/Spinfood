package View;

import Model.Pair;
import Model.Participant;
import Model.SpinfoodEvent;

import javax.swing.*;
import java.awt.*;
import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.util.List;

public class PairScreen {
    private JFrame frame;
    private String language;
    private SpinfoodEvent event1;
    private SpinfoodEvent tempNewEvent;
    private List<List<String>> inputParticipantsList;

    public PairScreen(JFrame frame, String language, SpinfoodEvent event1, List<List<String>> inputParticipantsList) {
        this.frame = frame;
        this.language = language;
        this.event1 = event1;
        this.inputParticipantsList = inputParticipantsList;
    }

    public void setTempNewEvent(SpinfoodEvent tempNewEvent) {
        this.tempNewEvent = tempNewEvent;
    }

    protected void showPairingResultsScreen() {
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

        CriteriaScreen criteriaScreen = new CriteriaScreen(this.frame, this.language, this.event1, this.inputParticipantsList);
        changeImportanceButton.addActionListener(e -> {
            criteriaScreen.setChange(true);
            criteriaScreen.setPairMatching(true);
            criteriaScreen.showCriteriaScreen();
        });
        adjustManuallyButton.addActionListener(e -> showPairManualAdjustmentScreen());
        continueButton.addActionListener(e -> {
            criteriaScreen.setChange(false);
            criteriaScreen.setPairMatching(false);
            criteriaScreen.showCriteriaScreen();
        });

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

    protected void showDoublePairingResultsScreen() {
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

        helpShowPairingResultsScreen(tempNewEvent, newListPanel);

        listsPanel.add(originalListPanel);
        listsPanel.add(newListPanel);

        panel.add(comparisonLabel);
        panel.add(listsPanel);

        JLabel chooseListLabel = new JLabel(language.equals("Deutsch") ? "Bitte wählen Sie eine der Listen aus:" : "Please choose one of the lists:");

        JPanel buttonsPanel = new JPanel(new FlowLayout(FlowLayout.CENTER));
        buttonsPanel.add(chooseListLabel);
        JButton takeOldListButton = new JButton(language.equals("Deutsch") ? "Originaleliste" : "Original List");
        JButton takeNewListButton = new JButton(language.equals("Deutsch") ? "Neue Liste" : "New List");
        takeOldListButton.addActionListener(e -> showPairingResultsScreen());
        takeNewListButton.addActionListener(e -> {
            this.event1 = tempNewEvent;
            showPairingResultsScreen();
        });
        buttonsPanel.add(takeOldListButton);
        buttonsPanel.add(takeNewListButton);

        panel.add(Box.createRigidArea(new Dimension(0, 20)));
        panel.add(buttonsPanel);

        frame.getContentPane().removeAll();
        frame.getContentPane().add(panel);
        frame.revalidate();
        frame.repaint();
    }

    private void showPairManualAdjustmentScreen() {
        // Implement the screen where users can manually adjust the pairs.
        // Placeholder for future manual adjustments
        JOptionPane.showMessageDialog(frame, "Manual adjustment screen for pairs is not yet implemented.");
    }
}
