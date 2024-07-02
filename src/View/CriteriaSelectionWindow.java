package View;

import Controller.Main;
import Model.Location;
import Model.Pair;
import Model.Participant;
import Model.SpinfoodEvent;
import Model.PairAlgorithm;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableColumn;
import java.awt.*;
import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.util.List;
import java.util.HashSet;
import java.util.ResourceBundle;
import java.util.Set;

/**
 * Das Fenster zur Auswahl der Kriterien und zur Anzeige der Pärchenliste, Nachrückende und Kennzahlen.
 */
public class CriteriaSelectionWindow extends JFrame {

    private String partyLocationFilePath;
    private String participantFilePath;
    private JTable pairTable1;
    private JTable pairTable2;
    private JTable successorTable1;
    private JTable successorTable2;
    private JTextArea metricsTextArea1;
    private JTextArea metricsTextArea2;
    private ResourceBundle messages;
    private DefaultTableModel resultTableModel1;
    private DefaultTableModel resultTableModel2;
    private DefaultTableModel successorTableModel1;
    private DefaultTableModel successorTableModel2;

    /**
     * Konstruktor zur Initialisierung des Fensters zur Auswahl der Kriterien.
     *
     * @param messages              Die ResourceBundle-Nachrichten.
     * @param participantFilePath   Der Pfad zur Teilnehmerdatei.
     * @param partyLocationFilePath Der Pfad zur Party-Location-Datei.
     */
    public CriteriaSelectionWindow(ResourceBundle messages, String participantFilePath, String partyLocationFilePath) {
        this.messages = messages;
        this.participantFilePath = participantFilePath;
        this.partyLocationFilePath = partyLocationFilePath;
        setTitle(messages.getString("criteriaWindowTitle"));
        setSize(1600, 1000); // Fenstergröße anpassen
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);

        setLayout(new BorderLayout());

        JLabel instructionLabel = new JLabel(messages.getString("criteriaInstruction"), SwingConstants.CENTER);
        add(instructionLabel, BorderLayout.NORTH);

        JPanel leftPanel = createCriteriaPanel(1);
        JPanel rightPanel = createCriteriaPanel(2);

        JPanel contentPanel = new JPanel(new GridLayout(1, 2, 10, 10)); // Abstand zwischen den Tabellen festlegen
        contentPanel.add(leftPanel);
        contentPanel.add(rightPanel);

        add(contentPanel, BorderLayout.CENTER);

        setVisible(true);
    }

    /**
     * Erstellt ein Panel zur Auswahl der Kriterien und Anzeige der Ergebnisse.
     *
     * @param tableNumber Die Nummer der Tabelle (1 oder 2).
     * @return Das erstellte JPanel.
     */
    private JPanel createCriteriaPanel(int tableNumber) {
        JPanel panel = new JPanel(new BorderLayout(10, 10)); // Innenabstand festlegen

        String[] columns = {messages.getString("criteria"), messages.getString("importance")};
        String[][] data = {
                {messages.getString("foodPreference"), ""},
                {messages.getString("ageDifference"), ""},
                {messages.getString("genderDiversity"), ""},
                {messages.getString("pathLength"), ""},
                {messages.getString("numberOfElements"), ""}
        };

        DefaultTableModel criteriaModel = new DefaultTableModel(data, columns) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return column == 1;
            }
        };

        JTable criteriaTable = new JTable(criteriaModel);
        criteriaTable.setRowHeight(30);
        criteriaTable.setPreferredScrollableViewportSize(new Dimension(400, 150)); // Standardgröße der Tabelle festlegen
        criteriaTable.setFillsViewportHeight(true);

        JComboBox<String> comboBox = new JComboBox<>(new String[]{"1", "2", "3", "4", "5"});
        TableColumn importanceColumn = criteriaTable.getColumnModel().getColumn(1);
        importanceColumn.setCellEditor(new DefaultCellEditor(comboBox));

        panel.add(new JScrollPane(criteriaTable), BorderLayout.NORTH);

        // Paarungsergebnistabelle erstellen und hinzufügen
        String[] resultColumns = {
                messages.getString("pairNumber"),
                messages.getString("participant1"),
                messages.getString("participant2"),
                messages.getString("foodPreference"),
                messages.getString("participant2IsKitchenOwner")
        };

        DefaultTableModel resultTableModel = new DefaultTableModel(resultColumns, 0);
        JTable resultTable = new JTable(resultTableModel);
        resultTable.setRowHeight(30);
        resultTable.setPreferredScrollableViewportSize(new Dimension(400, 300)); // Standardgröße der Tabelle festlegen
        resultTable.setFillsViewportHeight(true);

        JPanel resultPanel = new JPanel(new BorderLayout());
        JLabel resultLabel = new JLabel(messages.getString("pairingResultTitle"), SwingConstants.CENTER);
        resultPanel.add(resultLabel, BorderLayout.NORTH);
        resultPanel.add(new JScrollPane(resultTable), BorderLayout.CENTER);

        // Tabelle für nicht gepaarte Teilnehmer erstellen und hinzufügen
        String[] successorColumns = {
                messages.getString("name"),
                messages.getString("foodPreference"),
                messages.getString("age"),
                messages.getString("gender")
        };

        DefaultTableModel successorTableModel = new DefaultTableModel(successorColumns, 0);
        JTable successorTable = new JTable(successorTableModel);
        successorTable.setRowHeight(30);
        successorTable.setPreferredScrollableViewportSize(new Dimension(400, 150)); // Standardgröße der Tabelle festlegen
        successorTable.setFillsViewportHeight(true);

        JPanel successorPanel = new JPanel(new BorderLayout());
        JLabel successorLabel = new JLabel(messages.getString("successorParticipants"), SwingConstants.CENTER);
        successorPanel.add(successorLabel, BorderLayout.NORTH);
        successorPanel.add(new JScrollPane(successorTable), BorderLayout.CENTER);

        // Panel für Paarungsmetriken JTextArea erstellen und hinzufügen
        JTextArea metricsTextArea = new JTextArea();
        metricsTextArea.setRows(10); // Zeilenanzahl für das Textfeld festlegen
        metricsTextArea.setEditable(false);
        JScrollPane metricsScrollPane = new JScrollPane(metricsTextArea);

        JPanel combinedPanel = new JPanel(new BorderLayout(10, 10));
        combinedPanel.add(resultPanel, BorderLayout.NORTH);
        combinedPanel.add(successorPanel, BorderLayout.CENTER);
        combinedPanel.add(metricsScrollPane, BorderLayout.SOUTH);

        panel.add(combinedPanel, BorderLayout.CENTER);

        if (tableNumber == 1) {
            pairTable1 = criteriaTable;
            resultTableModel1 = resultTableModel;
            successorTable1 = successorTable;
            successorTableModel1 = successorTableModel;
            metricsTextArea1 = metricsTextArea;
        } else {
            pairTable2 = criteriaTable;
            resultTableModel2 = resultTableModel;
            successorTable2 = successorTable;
            successorTableModel2 = successorTableModel;
            metricsTextArea2 = metricsTextArea;
        }

        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT)); // Ausrichtung der Schaltflächen festlegen
        JButton startButton = new JButton(messages.getString("startButton"));
        JButton cancelButton = new JButton(messages.getString("cancelButton"));
        JButton nextButton = new JButton(messages.getString("nextToGroupFormationButton"));
        buttonPanel.add(startButton);
        buttonPanel.add(cancelButton);
        buttonPanel.add(nextButton);
        panel.add(buttonPanel, BorderLayout.SOUTH);

        startButton.addActionListener(e -> handlePair(criteriaTable, resultTableModel, successorTableModel, metricsTextArea, messages.getString("errorMessage")));
        cancelButton.addActionListener(e -> dispose());
        nextButton.addActionListener(e -> handleNextToGroupFormation());

        return panel;
    }

    /**
     * Handhabt die Paarung basierend auf den ausgewählten Kriterien.
     *
     * @param criteriaTable       Die Tabelle mit den Auswahlkriterien.
     * @param resultTableModel    Das TableModel für die Ergebnis-Tabelle.
     * @param successorTableModel  Das TableModel für die Tabelle der nicht gepaarten Teilnehmer.
     * @param metricsTextArea     Das JTextArea für die Anzeige der Metriken.
     * @param errorMessage        Die Fehlermeldung bei doppelten Werten.
     */
    private void handlePair(JTable criteriaTable, DefaultTableModel resultTableModel, DefaultTableModel successorTableModel, JTextArea metricsTextArea, String errorMessage) {
        Set<String> selectedValues = new HashSet<>();
        for (int row = 0; row < criteriaTable.getRowCount(); row++) {
            Object value = criteriaTable.getValueAt(row, 1);
            if (value != null && !selectedValues.add(value.toString())) {
                // Fehlermeldung anzeigen, wenn doppelte Werte vorhanden sind
                JOptionPane.showMessageDialog(this, errorMessage, "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }
        }

        int foodPreference = Integer.parseInt((String) criteriaTable.getValueAt(0, 1));
        int ageDifference = Integer.parseInt((String) criteriaTable.getValueAt(1, 1));
        int genderDiversity = Integer.parseInt((String) criteriaTable.getValueAt(2, 1));
        int pathLength = Integer.parseInt((String) criteriaTable.getValueAt(3, 1));
        int numberOfElements = Integer.parseInt((String) criteriaTable.getValueAt(4, 1));

        // Aufrufen des Paarungsalgorithmus und Anzeigen der Ergebnisse
        SpinfoodEvent event = new SpinfoodEvent(new Location(0.0, 0.0)); // Instanziierung der Location, bei Bedarf anpassen
        List<List<String>> participants = Main.readCsv(participantFilePath);
        event.createInitialParticipantsAndPairs(participants);
        event.createPairs(foodPreference, ageDifference, genderDiversity);

        List<Pair> pairs = event.getPairs();
        List<Participant> successorParticipants = PairAlgorithm.findParticipantsWithoutPartner(event.getParticipants(), pairs);

        updateResultTable(resultTableModel, pairs);
        updateSuccessorTable(successorTableModel, successorParticipants);
        updateMetricsTextArea(metricsTextArea, event);
    }

    /**
     * Aktualisiert die Ergebnis-Tabelle mit den Paarungsdaten.
     *
     * @param resultTableModel Das TableModel für die Ergebnis-Tabelle.
     * @param pairs            Die Liste der Paare.
     */
    private void updateResultTable(DefaultTableModel resultTableModel, List<Pair> pairs) {
        resultTableModel.setRowCount(0); // Inhalt der Tabelle löschen

        int pairNumber = 1;
        for (Pair pair : pairs) {
            String participant1 = pair.getParticipant1().getName();
            String participant2 = pair.getParticipant2().getName();
            String foodPreference = pair.getFoodPreference().toString();  // FoodPreference in String umwandeln
            String participant2IsKitchenOwner = String.valueOf(pair.getPariticipant2IsKitchenOwner());
            resultTableModel.addRow(new Object[]{pairNumber++, participant1, participant2, foodPreference, participant2IsKitchenOwner});
        }
    }

    /**
     * Aktualisiert die Tabelle der nicht gepaarten Teilnehmer.
     *
     * @param successorTableModel Das TableModel für die Tabelle der nicht gepaarten Teilnehmer.
     * @param successorParticipants Die Liste der nicht gepaarten Teilnehmer.
     */
    private void updateSuccessorTable(DefaultTableModel successorTableModel, List<Participant> successorParticipants) {
        successorTableModel.setRowCount(0); // Inhalt der Tabelle löschen

        for (Participant participant : successorParticipants) {
            String kitchen = participant.getKitchen() != null ? participant.getKitchen().toString() : "";
            successorTableModel.addRow(new Object[]{
                    participant.getName(),
                    participant.getFoodPreference().toString(),
                    participant.getAge(),
                    participant.getGender().toString(),
                    kitchen
            });
        }
    }

    /**
     * Aktualisiert das JTextArea mit den Metriken der Paarungen.
     *
     * @param metricsTextArea Das JTextArea zur Anzeige der Metriken.
     * @param event           Das SpinfoodEvent-Objekt.
     */
    private void updateMetricsTextArea(JTextArea metricsTextArea, SpinfoodEvent event) {
        // Verwenden von ByteArrayOutputStream zum Erfassen der Ausgabe von showMetricsOfPairs
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        PrintStream ps = new PrintStream(baos);
        PrintStream old = System.out;
        System.setOut(ps);

        // Aufrufen der Methode showMetricsOfPairs
        event.showMetricsOfPairs();

        // Wiederherstellen von System.out
        System.out.flush();
        System.setOut(old);

        // Setzen der erfassten Ausgabe in das JTextArea
        metricsTextArea.setText(baos.toString());
    }

    /**
     * Handhabt die Weiterleitung zur Gruppenbildung.
     */
    private void handleNextToGroupFormation() {
        // Hinzufügen des Codes zur Handhabung der Gruppenbildungslogik
        // Es kann ein neues Fenster erstellt oder andere Aktionen ausgeführt werden
        JOptionPane.showMessageDialog(this, "Weiter zur Gruppenbildung...", "Info", JOptionPane.INFORMATION_MESSAGE);
    }
}
