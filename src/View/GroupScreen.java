package View;

import Model.Group;
import Model.Pair;
import Model.SpinfoodEvent;

import javax.swing.*;
import java.awt.*;
import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.util.List;


/**
 * The GroupScreen class represents the screen where users can view and adjust groups of participants
 * in the Spinfood Event application.
 */
public class GroupScreen {
    private JFrame frame;
    private String language = "Deutsch";
    private SpinfoodEvent event1;
    private SpinfoodEvent tempNewEvent;
    private List<List<String>> inputParticipantsList;

    /**
     * Constructs a GroupScreen with the specified parameters.
     *
     * @param frame the JFrame used to display the screen
     * @param language the language selected by the user
     * @param event1 the current SpinfoodEvent containing the groups
     * @param inputParticipantsList the list of input participants
     */
    public GroupScreen(JFrame frame, String language, SpinfoodEvent event1, List<List<String>> inputParticipantsList) {
        this.frame = frame;
        this.language = language;
        this.event1 = event1;
        this.inputParticipantsList = inputParticipantsList;
    }

    /**
     * Sets the temporary new event for comparison.
     *
     * @param tempNewEvent the new SpinfoodEvent for comparison
     */
    public void setTempNewEvent(SpinfoodEvent tempNewEvent) {
        this.tempNewEvent = tempNewEvent;
    }

    /**
     * Displays the grouping results screen where users can view the groups created.
     */
    protected void showGroupingResultsScreen() {
        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));

        JLabel successfulLabel = new JLabel(language.equals("Deutsch") ? "Gruppenbildung erfolgreich durchgeführt!" : "Building groups was successful!", SwingConstants.CENTER);
        successfulLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        successfulLabel.setBorder(BorderFactory.createEmptyBorder(10, 0, 10, 0));

        panel.add(Box.createVerticalGlue());
        panel.add(successfulLabel);

        helpShowGroupingResultsScreen(event1, panel);

        JPanel buttonsPanel = new JPanel(new FlowLayout(FlowLayout.CENTER));

        JButton changeImportanceButton = new JButton(language.equals("Deutsch") ? "Wichtigkeit ändern / Nochmal probieren" : "Change Importance / Try Again");
        JButton adjustManuallyButton = new JButton(language.equals("Deutsch") ? "Manuell anpassen" : "Adjust Manually");
        JButton exportButton = new JButton(language.equals("Deutsch") ? "Gruppenliste exportieren" : "Export Groups List");

        changeImportanceButton.addActionListener(e -> {
            CriteriaScreen criteriaScreen = new CriteriaScreen(frame, language, event1, inputParticipantsList, true, false);
            criteriaScreen.showCriteriaScreen();
        });
        adjustManuallyButton.addActionListener(e -> showGroupManualAdjustmentScreen());
        exportButton.addActionListener(e -> {
            ExportScreen exportScreen = new ExportScreen(frame, language, event1);
            exportScreen.exportFile();
        });

        buttonsPanel.add(changeImportanceButton);
        buttonsPanel.add(adjustManuallyButton);
        buttonsPanel.add(exportButton);

        panel.add(Box.createRigidArea(new Dimension(0, 20)));
        panel.add(buttonsPanel);
        panel.add(Box.createVerticalGlue());

        frame.getContentPane().removeAll();
        frame.getContentPane().add(panel);
        frame.revalidate();
        frame.repaint();
    }


    /**
     * Helper method to display the grouping results.
     *
     * @param event the SpinfoodEvent containing the groups
     * @param panel the JPanel to which the components are added
     */
    private void helpShowGroupingResultsScreen(SpinfoodEvent event, JPanel panel) {
        JTextArea metricsArea = new JTextArea();
        metricsArea.setEditable(false);
        metricsArea.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
        PrintStream originalPrintStream = System.out;
        PrintStream newPrintStream = new PrintStream(outputStream);
        System.setOut(newPrintStream);
        event.showMetricsOfGroups();
        event.numberTheGroups();
        System.setOut(originalPrintStream);
        String metricsOutput = outputStream.toString();
        metricsArea.setText(metricsOutput);

        JScrollPane tableScrollPane = getGroupsListScrollPane(event);
        JScrollPane successorsScrollPane = getPairsSuccessorsScrollPane(event);

        panel.add(metricsArea);
        panel.add(tableScrollPane);
        panel.add(successorsScrollPane);
    }

    /**
     * Creates a JScrollPane containing the groups list.
     *
     * @param event the SpinfoodEvent containing the groups
     * @return a JScrollPane containing the groups list
     */
    private JScrollPane getGroupsListScrollPane(SpinfoodEvent event) {
        String[] columnNames;
        if (language.equals("Deutsch")) {
            columnNames = new String[]{"Gang", "Gruppe Nr.", "Pärchen 1", "P1 Food Pref", "Pärchen 2", "P2 Food Pref", "Pärchen 3", "P3 Food Pref", "Wer kocht?"};
        } else {
            columnNames = new String[]{"Course", "Group No.", "Pair 1", "P1 Food Pref", "Pair 2", "P2 Food Pref", "Pair 3", "P3 Food Pref", "Who cooks?"};
        }
        Object[][] rowData = new Object[event.getGroups().size()][9];
        int rowIndex = 0;
        for (Group group : event.getGroups()) {
            rowData[rowIndex][0] = group.getCourse();
            rowData[rowIndex][1] = group.getNumber();
            rowData[rowIndex][2] = group.getGroupPairs().get(0).getNumber();
            rowData[rowIndex][3] = group.getGroupPairs().get(0).getFoodPreference();
            rowData[rowIndex][4] = group.getGroupPairs().get(1).getNumber();
            rowData[rowIndex][5] = group.getGroupPairs().get(1).getFoodPreference();
            rowData[rowIndex][6] = group.getGroupPairs().get(2).getNumber();
            rowData[rowIndex][7] = group.getGroupPairs().get(2).getFoodPreference();
            rowData[rowIndex][8] = group.getKitchenOwner().getNumber();
            rowIndex++;
        }

        JTable groupsTable = new JTable(rowData, columnNames);
        groupsTable.setFillsViewportHeight(true);
        JScrollPane tableScrollPane = new JScrollPane(groupsTable);
        tableScrollPane.setBorder(BorderFactory.createTitledBorder(language.equals("Deutsch") ? "Gruppenliste" : "Groups List"));
        return tableScrollPane;
    }

    /**
     * Creates a JScrollPane containing the pairs' successors list.
     *
     * @param event the SpinfoodEvent containing the successors
     * @return a JScrollPane containing the pairs' successors list
     */
    private JScrollPane getPairsSuccessorsScrollPane(SpinfoodEvent event) {
        int rowIndex;

        String[] columnNames2;
        if (language.equals("Deutsch")) {
            columnNames2 = new String[]{"Pärchen Nr.", "Teilnehmer 1", "Teilnehmer 2", "Essenspräferenz", "Längengrad der Küche", "Breitengrad der Küche"};
        } else {
            columnNames2 = new String[]{"Pair No.", "Participant 1", "Participant 2", "Food Preference", "Kitchen Longitude", "Kitchen Latitude"};
        }
        List<Pair> successors = event.getSuccessorPairs();
        Object[][] rowData2 = new Object[successors.size()][7];
        rowIndex = 0;
        for (Pair pair : successors) {
            rowData2[rowIndex][0] = pair.getNumber();
            rowData2[rowIndex][1] = pair.getParticipant1().getName();
            rowData2[rowIndex][2] = pair.getParticipant2().getName();
            rowData2[rowIndex][3] = pair.getFoodPreference();
            rowData2[rowIndex][4] = pair.getKitchen().getLocation().getLongitude();
            rowData2[rowIndex][5] = pair.getKitchen().getLocation().getLatitude();
            rowIndex++;
        }
        JTable successorsTable = new JTable(rowData2, columnNames2);
        successorsTable.setFillsViewportHeight(true);
        JScrollPane successorsScrollPane = new JScrollPane(successorsTable);
        successorsScrollPane.setBorder(BorderFactory.createTitledBorder(language.equals("Deutsch") ? "Nachrückende" : "Successors"));
        return successorsScrollPane;
    }

    /**
     * Displays the screen comparing the original and new grouping results.
     */
    protected void showDoubleGroupingResultsScreen() {
        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));

        JLabel comparisonLabel = new JLabel(language.equals("Deutsch") ? "Vergleich der Gruppenlisten" : "Compare Grouping Results", SwingConstants.CENTER);
        comparisonLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        comparisonLabel.setBorder(BorderFactory.createEmptyBorder(20, 0, 20, 0));

        // Create a panel for the two lists side-by-side
        JPanel listsPanel = new JPanel();
        listsPanel.setLayout(new GridLayout(1, 2, 20, 0));

        // Original List
        JPanel originalListPanel = new JPanel();
        originalListPanel.setLayout(new BoxLayout(originalListPanel, BoxLayout.Y_AXIS));

        JLabel originalListLabel = new JLabel(language.equals("Deutsch") ? "Originale Gruppen" : "Original Groups List", SwingConstants.CENTER);
        originalListLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        originalListLabel.setBorder(BorderFactory.createEmptyBorder(10, 0, 10, 0));
        originalListPanel.add(originalListLabel);

        helpShowGroupingResultsScreen(event1, originalListPanel);

        // New List
        JPanel newListPanel = new JPanel();
        newListPanel.setLayout(new BoxLayout(newListPanel, BoxLayout.Y_AXIS));

        JLabel newListLabel = new JLabel(language.equals("Deutsch") ? "Neue Gruppenliste" : "New Groups List", SwingConstants.CENTER);
        newListLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        newListLabel.setBorder(BorderFactory.createEmptyBorder(10, 0, 10, 0));
        newListPanel.add(newListLabel);

        helpShowGroupingResultsScreen(tempNewEvent, newListPanel);

        listsPanel.add(originalListPanel);
        listsPanel.add(newListPanel);

        panel.add(comparisonLabel);
        panel.add(listsPanel);

        JLabel chooseListLabel = new JLabel(language.equals("Deutsch") ? "Bitte wählen Sie eine der Listen aus:" : "Please choose one of the lists:");

        JPanel buttonsPanel = new JPanel(new FlowLayout(FlowLayout.CENTER));
        buttonsPanel.add(chooseListLabel);
        JButton takeOldListButton = new JButton(language.equals("Deutsch") ? "Originaleliste" : "Original List");
        JButton takeNewListButton = new JButton(language.equals("Deutsch") ? "Neue Liste" : "New List");
        takeOldListButton.addActionListener(e -> showGroupingResultsScreen());
        takeNewListButton.addActionListener(e -> {
            this.event1 = tempNewEvent;
            showGroupingResultsScreen();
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

    /**
     * Displays a message indicating that the manual adjustment screen for groups is not yet implemented.
     */
    private void showGroupManualAdjustmentScreen() {
        JOptionPane.showMessageDialog(frame, "Manual adjustment screen for groups is not yet implemented.");
    }

}
