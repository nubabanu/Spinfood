package View;

import Controller.Main;
import Model.*;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.io.File;
import java.util.ArrayList;
import java.util.List;

public class Participantliste extends JFrame {
    private SpinfoodEvent event;
    private JTable pairTable;
    private JTable participantTable;
    private JComboBox<Integer> foodPreferenceComboBox;
    private JComboBox<Integer> ageDifferenceComboBox;
    private JComboBox<Integer> genderDiversityComboBox;

    public GUI(SpinfoodEvent event) {
        this.event = event; // Event-Instanz übernehmen

        setTitle("SpinFood Event");
        setSize(1000, 700);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        // Menüleiste erstellen
        JMenuBar menuBar = new JMenuBar();
        setJMenuBar(menuBar);

        JMenu menuFile = new JMenu("File");
        menuBar.add(menuFile);

        JMenuItem menuItemLoadParticipants = new JMenuItem("Load Participants");
        menuFile.add(menuItemLoadParticipants);

        JMenuItem menuItemLoadLocation = new JMenuItem("Load Location");
        menuFile.add(menuItemLoadLocation);

        JMenuItem menuItemExit = new JMenuItem("Exit");
        menuFile.add(menuItemExit);

        menuItemExit.addActionListener(e -> System.exit(0));

        // Hauptpanel erstellen
        JPanel mainPanel = new JPanel(new BorderLayout());
        setContentPane(mainPanel);

        // Button-Panel erstellen und Buttons hinzufügen
        JPanel buttonPanel = new JPanel();
        mainPanel.add(buttonPanel, BorderLayout.NORTH);

        JButton btnVisualizePairs = new JButton("Visualize Pairs");
        buttonPanel.add(btnVisualizePairs);

        JButton btnShowParticipants = new JButton("Show Participants");
        buttonPanel.add(btnShowParticipants);

        JButton btnCreatePairs = new JButton("Create Pairs");
        buttonPanel.add(btnCreatePairs);

        JButton btnShowParticipantsWithoutPartner = new JButton("Participants Without Partner");
        buttonPanel.add(btnShowParticipantsWithoutPartner);

        JButton btnComparePairs = new JButton("Compare Pairs"); // Button für den Paarvergleich
        buttonPanel.add(btnComparePairs);

        // ComboBox für Kriterien erstellen
        Integer[] priorityOptions = {1, 2, 3};
        foodPreferenceComboBox = new JComboBox<>(priorityOptions);
        ageDifferenceComboBox = new JComboBox<>(priorityOptions);
        genderDiversityComboBox = new JComboBox<>(priorityOptions);

        buttonPanel.add(new JLabel("Food Preference:"));
        buttonPanel.add(foodPreferenceComboBox);
        buttonPanel.add(new JLabel("Age Difference:"));
        buttonPanel.add(ageDifferenceComboBox);
        buttonPanel.add(new JLabel("Gender Diversity:"));
        buttonPanel.add(genderDiversityComboBox);

        // Tabbed Pane erstellen
        JTabbedPane tabbedPane = new JTabbedPane();
        mainPanel.add(tabbedPane, BorderLayout.CENTER);

        // Tab für Paare erstellen
        pairTable = new JTable();
        JScrollPane pairScrollPane = new JScrollPane(pairTable);
        tabbedPane.add("Pairs", pairScrollPane);

        // Tab für Teilnehmer erstellen
        participantTable = new JTable();
        JScrollPane participantScrollPane = new JScrollPane(participantTable);
        tabbedPane.add("Participants", participantScrollPane);

        // Action Listener für Menüpunkte hinzufügen
        menuItemLoadParticipants.addActionListener(e -> loadParticipants());
        menuItemLoadLocation.addActionListener(e -> loadLocation());

        // Action Listener für Buttons hinzufügen
        btnVisualizePairs.addActionListener(e -> visualizePairs());
        btnShowParticipants.addActionListener(e -> showParticipants());
        btnCreatePairs.addActionListener(e -> createPairs());
        btnShowParticipantsWithoutPartner.addActionListener(e -> showParticipantsWithoutPartner());

        // Action Listener für den Vergleich von Paaren hinzufügen
        btnComparePairs.addActionListener(e -> {
            if (event == null || event.getPairs().isEmpty()) {
                JOptionPane.showMessageDialog(this, "Please create pairs first.");
                return;
            }

            // Beispiel: Vergleichen Sie die vorhandenen Paare mit einer neuen Liste von Paaren
            List<Pair> newPairsList = generateNewPairs(); // Ersetzen Sie dies durch Ihre tatsächliche Logik zur Erstellung neuer Paare
            comparePairLists(event.getPairs(), newPairsList);
        });
    }

    // Methode zum Laden von Teilnehmern aus einer CSV-Datei
    private void loadParticipants() {
        JFileChooser fileChooser = new JFileChooser();
        int result = fileChooser.showOpenDialog(this);
        if (result == JFileChooser.APPROVE_OPTION) {
            File file = fileChooser.getSelectedFile();
            List<List<String>> inputList = Main.readCsv(file.getAbsolutePath());
            event.createInitialParticipantsAndPairs(inputList);
            JOptionPane.showMessageDialog(this, "Participants loaded successfully!");
        }
    }

    // Methode zum Laden der Event-Location aus einer CSV-Datei
    private void loadLocation() {
        JFileChooser fileChooser = new JFileChooser();
        int result = fileChooser.showOpenDialog(this);
        if (result == JFileChooser.APPROVE_OPTION) {
            File file = fileChooser.getSelectedFile();
            List<String> partyLocationList = Main.readCsv(file.getAbsolutePath()).get(0);
            Location partyLocation = new Location(
                    Double.parseDouble(partyLocationList.get(0)),
                    Double.parseDouble(partyLocationList.get(1))
            );
            event = new SpinfoodEvent(partyLocation);
            JOptionPane.showMessageDialog(this, "Location loaded successfully!");
        }
    }

    // Methode zum Visualisieren der Paare
    private void visualizePairs() {
        if (event == null || event.getParticipants().isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please load participants and location first.");
            return;
        }

        // Get selected priorities
        int foodPreference = (int) foodPreferenceComboBox.getSelectedItem();
        int ageDifference = (int) ageDifferenceComboBox.getSelectedItem();
        int genderDiversity = (int) genderDiversityComboBox.getSelectedItem();

        // Create pairs based on selected criteria priorities
        event.createPairs(foodPreference, ageDifference, genderDiversity);

        // Update table model for pairs
        updatePairTableModel();
    }

    // Methode zum Anzeigen der Teilnehmer
    private void showParticipants() {
        if (event == null || event.getParticipants().isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please load participants first.");
            return;
        }

        List<Participant> participants = event.getParticipants();
        String[] columnNames = {"Participant ID", "Name", "Age", "Gender", "Food Preference"};

        DefaultTableModel tableModel = new DefaultTableModel(columnNames, 0);

        // Add participants data to table model
        for (Participant participant : participants) {
            tableModel.addRow(new Object[]{
                    participant.getId(),
                    participant.getName(),
                    participant.getAge(),
                    participant.getGender(),
                    participant.getFoodPreference()
            });
        }

        participantTable.setModel(tableModel); // Set table model to participant table
    }

    // Methode zum Erstellen der Paare
    private void createPairs() {
        if (event == null || event.getParticipants().isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please load participants and location first.");
            return;
        }

        visualizePairs(); // Reuse visualizePairs() for creating pairs
    }

    // Methode zum Anzeigen der Teilnehmer ohne Partner
    private void showParticipantsWithoutPartner() {
        if (event == null || event.getParticipants().isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please load participants first.");
            return;
        }

        List<Participant> participantsWithoutPartner = PairAlgorithm.findParticipantsWithoutPartner(event.getParticipants(), event.getPairs());

        String[] columnNames = {"Participant ID", "Name", "Age", "Gender", "Food Preference"};

        DefaultTableModel tableModel = new DefaultTableModel(columnNames, 0);

        // Add participants without partner data to table model
        for (Participant participant : participantsWithoutPartner) {
            tableModel.addRow(new Object[]{
                    participant.getId(),
                    participant.getName(),
                    participant.getAge(),
                    participant.getGender(),
                    participant.getFoodPreference()
            });
        }

        participantTable.setModel(tableModel); // Set table model to participant table
    }

    // Method to update pair table model
    private void updatePairTableModel() {
        List<Pair> pairs = event.getPairs();
        String[] columnNames = {"Pair ID", "Participant 1", "Participant 2", "Food Preference Deviation", "Age Difference", "Gender Diversity"};

        DefaultTableModel tableModel = new DefaultTableModel(columnNames, 0);

        // Add pairs data to table model
        for (Pair pair : pairs) {
            tableModel.addRow(new Object[]{
                    pair.getNumber(),
                    pair.getParticipant1().getName(),
                    pair.getParticipant2().getName(),
                    pair.getAverageFoodPreferenceValue(),
                    pair.getAgeDifference(),
                    // pair.getGenderDiversity()  // Uncomment if applicable
            });
        }

        pairTable.setModel(tableModel); // Set table model to pair table
    }

    // Method to compare two lists of pairs visually
    private void comparePairLists(List<Pair> pairsList1, List<Pair> pairsList2) {
        PairListCompair comparisonGUI = new PairListCompair(pairsList1, pairsList2);
        comparisonGUI.setVisible(true);
    }

    // Beispiel-Methode: Ersetzen Sie dies durch Ihre tatsächliche Logik zur Erstellung neuer Paare
    // Beispiel-Methode: Ersetzen Sie dies durch Ihre tatsächliche Logik zur Erstellung neuer Paare
    private List<Pair> generateNewPairs() {
        // Beispiel: Erstelle hier eine neue Liste von Paaren basierend auf Ihren Algorithmen
        List<Pair> newPairs = new ArrayList<>();

        // Fügen Sie hier Ihre Logik hinzu, um neue Paare zu erstellen
        // Zum Beispiel:
        for (Participant participant : event.getParticipants()) {
            // Hier können Sie Ihren Paarungsalgorithmus anwenden
            // Beispiel: Zufällige Paarbildung
            Participant partner = findRandomPartner(participant, event.getPairs());
            if (partner != null) {
                Pair pair = new Pair(participant, partner,null,true);
                newPairs.add(pair);
            }
        }

        return newPairs;
    }

    // Beispiel-Methode: Ersetzen Sie dies durch Ihren tatsächlichen Paarungsalgorithmus
    private Participant findRandomPartner(Participant participant, List<Pair> existingPairs) {
        // Beispiel: Finde einen zufälligen Partner, der noch keinen Partner hat
        for (Participant other : event.getParticipants()) {
            if (other != participant && !hasPartner(other, existingPairs)) {
                return other;
            }
        }
        return null;
    }
    private boolean hasPartner(Participant participant, List<Pair> pairs) {
        for (Pair pair : pairs) {
            if (pair.getParticipant1() == participant || pair.getParticipant2() == participant) {
                return true;
            }
        }
        return false;
    }

}
