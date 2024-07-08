package View;

import Model.Group;
import Model.Pair;
import Model.SpinfoodEvent;
import Model.GroupAlgorithm;
import Model.*;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import javax.swing.undo.AbstractUndoableEdit;
import javax.swing.undo.UndoManager;
import java.awt.*;
import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import static Model.SpinfoodEvent.findDistance;
import static Model.GroupAlgorithm.*;
import static Model.GroupAlgorithm.findGroupFoodPreference;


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
    private UndoManager undoManager;
    private JTable successorsTable;


    /**
     * Constructs a GroupScreen with the specified parameters.
     *
     * @param frame                 the JFrame used to display the screen
     * @param language              the language selected by the user
     * @param event1                the current SpinfoodEvent containing the groups
     * @param inputParticipantsList the list of input participants
     */
    public GroupScreen(JFrame frame, String language, SpinfoodEvent event1, List<List<String>> inputParticipantsList) {
        this.frame = frame;
        this.language = language;
        this.event1 = event1;
        this.inputParticipantsList = inputParticipantsList;
        this.undoManager = new UndoManager();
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
     * Displays the screen for manually adjusting the groups.
     */
    protected void showGroupManualAdjustmentScreen() {
        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));

        JLabel titleLabel = new JLabel(language.equals("Deutsch") ? "Manuelle Anpassung der Gruppenliste" : "Manual Adjustment of Groups List", SwingConstants.CENTER);
        titleLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        titleLabel.setBorder(BorderFactory.createEmptyBorder(10, 0, 10, 0));
        panel.add(titleLabel);

        JLabel instructionLabel = new JLabel(language.equals("Deutsch") ?
                "<html>Zum Entfernen: Bitte wählen Sie eine Gruppe und \"Gruppe entfernen\" drücken.<br>" +
                        "Zum Erstellen: Bitte wählen Sie 3 Pärchen und \"Gruppe bilden\" drücken.<br>" +
                        "Zum Rückgängigmachen(Undo): Bitte drücken Sie \"Rückgängig\".<br>" +
                        "Zum Wiederholen(Redo): Bitte drücken Sie \"Wiederholen\".</html>" :
                "<html>To remove: Please choose a group and click \"Remove group\".<br>" +
                        "To create: Please choose 3 successors and click \"Create group\".<br>" +
                        "To undo: Please click \"Undo\".<br>" +
                        "To redo: Please click \"Redo\".</html>", SwingConstants.CENTER);
        instructionLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        instructionLabel.setBorder(BorderFactory.createEmptyBorder(10, 0, 10, 0));
        panel.add(instructionLabel);

        JLabel numberOfGroupsLabel = new JLabel(language.equals("Deutsch") ? "Anzahl der Gruppen : " + event1.getGroups().size() : "Number of Groups: " + event1.getGroups().size(), SwingConstants.CENTER);
        numberOfGroupsLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        numberOfGroupsLabel.setBorder(BorderFactory.createEmptyBorder(10, 0, 10, 0));
        panel.add(numberOfGroupsLabel);

        JScrollPane tableScrollPane = getGroupsListScrollPane(event1);
        JScrollPane successorsScrollPane = getPairsSuccessorsScrollPane(event1);
        panel.add(tableScrollPane);
        panel.add(successorsScrollPane);

        JTable groupsListTable = (JTable) tableScrollPane.getViewport().getView();
        groupsListTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        groupsListTable.setRowSelectionAllowed(true);
        JTable successorsTable = (JTable) successorsScrollPane.getViewport().getView();
        successorsTable.setSelectionMode(ListSelectionModel.MULTIPLE_INTERVAL_SELECTION);
        successorsTable.setRowSelectionAllowed(true);

        JButton undoButton = new JButton(language.equals("Deutsch") ? "Rückgängig" : "Undo");
        JButton redoButton = new JButton(language.equals("Deutsch") ? "Wiederholen" : "Redo");

        undoButton.addActionListener(e -> {
            if (undoManager.canUndo()) {
                undoManager.undo();
                showGroupManualAdjustmentScreen();
            } else {
                JOptionPane.showMessageDialog(frame,
                        language.equals("Deutsch") ? "Keine weiteren Schritte zum Rückgängigmachen!" : "No more steps to undo!",
                        language.equals("Deutsch") ? "Rückgängig" : "Undo",
                        JOptionPane.INFORMATION_MESSAGE
                );
            }
        });

        redoButton.addActionListener(e -> {
            if (undoManager.canRedo()) {
                undoManager.redo();
                showGroupManualAdjustmentScreen();
            } else {
                JOptionPane.showMessageDialog(frame,
                        language.equals("Deutsch") ? "Keine weiteren Schritte zum Wiederholen!" : "No more steps to redo!",
                        language.equals("Deutsch") ? "Wiederholen" : "Redo",
                        JOptionPane.INFORMATION_MESSAGE
                );
            }
        });

        JButton removeButton = new JButton(language.equals("Deutsch") ? "Gruppe entfernen" : "Remove Group");
        removeButton.addActionListener(e -> removeGroup(groupsListTable));
        JButton addButton = new JButton(language.equals("Deutsch") ? "Gruppe bilden" : "Create Group");
        addButton.addActionListener(e -> addGroup(successorsTable));

        JPanel controlPanel = new JPanel();
        controlPanel.setLayout(new FlowLayout(FlowLayout.CENTER));
        controlPanel.add(removeButton);
        controlPanel.add(addButton);
        controlPanel.add(undoButton);
        controlPanel.add(redoButton);

        panel.add(controlPanel);
        panel.add(Box.createRigidArea(new Dimension(0, 20)));
        JButton finishButton = new JButton(language.equals("Deutsch") ? "Fertig" : "Finish");
        finishButton.addActionListener(e -> showGroupingResultsScreen());
        panel.add(finishButton);

        frame.getContentPane().removeAll();
        frame.getContentPane().add(panel);
        frame.revalidate();
        frame.repaint();
    }

    /**
     * Removes a group from the list based on the selection in the table.
     *
     * @param groupsListTable the JTable containing the list of groups
     */
    private void removeGroup(JTable groupsListTable) {
        int selectedRow = groupsListTable.getSelectedRow();
        if (selectedRow != -1) {
            Group groupToRemove = event1.getGroups().get(selectedRow);

            // Add each pair in the removed group to the successors list
            List<Pair> removedPairs = new ArrayList<>(groupToRemove.getGroupPairs());
            for (Pair pair : removedPairs) {
                event1.getSuccessorPairs().add(pair);
            }

            // Remove the group from the groups list
            event1.getGroups().remove(groupToRemove);

            undoManager.addEdit(new AbstractUndoableEdit() {
                private final Group removedGroup = groupToRemove;
                private final List<Pair> pairsToRemove = new ArrayList<>(removedGroup.getGroupPairs());

                @Override
                public void undo() {
                    super.undo();
                    event1.getGroups().add(removedGroup);
                    event1.getSuccessorPairs().removeAll(pairsToRemove);
                    showGroupManualAdjustmentScreen();
                }

                @Override
                public void redo() {
                    super.redo();
                    event1.getGroups().remove(removedGroup);
                    event1.getSuccessorPairs().addAll(pairsToRemove);
                    showGroupManualAdjustmentScreen();
                }

                @Override
                public String getPresentationName() {
                    return language.equals("Deutsch") ? "Gruppe entfernen" : "Remove Group";
                }
            });

            showGroupManualAdjustmentScreen();
        } else {
            JOptionPane.showMessageDialog(frame,
                    language.equals("Deutsch") ? "Bitte wählen Sie eine Gruppe zum Entfernen aus!" : "Please select a group to remove!",
                    language.equals("Deutsch") ? "Fehler" : "Error",
                    JOptionPane.ERROR_MESSAGE
            );
        }
    }

    /**
     * Adds a group to the list based on the selection in the pairs table.
     *
     * @param successorsTable the JTable containing the list of pairs
     */
    private void addGroup(JTable successorsTable) {
        int[] selectedRows = successorsTable.getSelectedRows();

        if (selectedRows.length != 3) {
            JOptionPane.showMessageDialog(frame,
                    language.equals("Deutsch") ? "Bitte wählen Sie genau 3 Pärchen aus!" : "Please select exactly 3 pairs!",
                    language.equals("Deutsch") ? "Fehler" : "Error",
                    JOptionPane.ERROR_MESSAGE
            );
            return;
        }

        Pair pair1 = event1.getSuccessorPairs().get(selectedRows[0]);
        Pair pair2 = event1.getSuccessorPairs().get(selectedRows[1]);
        Pair pair3 = event1.getSuccessorPairs().get(selectedRows[2]);

        // Create a new group
        List<Pair> groupPairs = Arrays.asList(pair1, pair2, pair3);
        Group newGroup = new Group(groupPairs, GroupAlgorithm.findGroupFoodPreference(pair1, pair2, pair3), null, null);
        newGroup.setGroupPairs(groupPairs);

        // Check if the group's food preferences are compatible
        if (!isGroupFoodPreferenceCompatible(newGroup)) {
            JOptionPane.showMessageDialog(frame,
                    language.equals("Deutsch") ? "Essenpräferenzen der Gruppe sind nicht kompatibel!" : "Group food preferences are not compatible!",
                    language.equals("Deutsch") ? "Fehler" : "Error",
                    JOptionPane.ERROR_MESSAGE
            );
            return;
        }

        // Check for gender diversity
        if (!isGenderDiverse(newGroup)) {
            JOptionPane.showMessageDialog(frame,
                    language.equals("Deutsch") ? "Die Gruppe erfüllt nicht die Geschlechterdiversität!" : "The group does not meet gender diversity requirements!",
                    language.equals("Deutsch") ? "Fehler" : "Error",
                    JOptionPane.ERROR_MESSAGE
            );
            return;
        }

        // Check kitchen utilization
        if (!isKitchenUtilizationAcceptable(newGroup)) {
            JOptionPane.showMessageDialog(frame,
                    language.equals("Deutsch") ? "Eine Küche darf höchstens von 3 Pärchen genutzt werden!" : "A kitchen can be used by at most 3 pairs!",
                    language.equals("Deutsch") ? "Fehler" : "Error",
                    JOptionPane.ERROR_MESSAGE
            );
            return;
        }

        // Check path length
        if (!isPathLengthAcceptable(newGroup)) {
            JOptionPane.showMessageDialog(frame,
                    language.equals("Deutsch") ? "Die Weglänge ist zu groß!" : "The path length is too long!",
                    language.equals("Deutsch") ? "Fehler" : "Error",
                    JOptionPane.ERROR_MESSAGE
            );
            return;
        }

        // Ensure that each pair dines with different pairs in all three courses
        if (!arePairsDiningWithDifferentPairs(newGroup)) {
            JOptionPane.showMessageDialog(frame,
                    language.equals("Deutsch") ? "Jedes Pärchen muss in allen drei Gängen mit unterschiedlichen Pärchen speisen!" : "Each pair must dine with different pairs in all three courses!",
                    language.equals("Deutsch") ? "Fehler" : "Error",
                    JOptionPane.ERROR_MESSAGE
            );
            return;
        }

        newGroup.setNumber(getNextGroupNumber());
        event1.getGroups().add(newGroup);

        // Remove added pairs from successor list
        event1.getSuccessorPairs().remove(pair1);
        event1.getSuccessorPairs().remove(pair2);
        event1.getSuccessorPairs().remove(pair3);

        undoManager.addEdit(new AbstractUndoableEdit() {
            private final Group addedGroup = newGroup;

            @Override
            public void undo() {
                super.undo();
                event1.getGroups().remove(addedGroup);
                event1.getSuccessorPairs().add(pair1);
                event1.getSuccessorPairs().add(pair2);
                event1.getSuccessorPairs().add(pair3);
                showGroupManualAdjustmentScreen();
            }

            @Override
            public void redo() {
                super.redo();
                event1.getGroups().add(addedGroup);
                event1.getSuccessorPairs().remove(pair1);
                event1.getSuccessorPairs().remove(pair2);
                event1.getSuccessorPairs().remove(pair3);
                showGroupManualAdjustmentScreen();
            }

            @Override
            public String getPresentationName() {
                return language.equals("Deutsch") ? "Gruppe hinzufügen" : "Add Group";
            }
        });

        showGroupManualAdjustmentScreen();
    }

    /**
     * Checks if the group's food preferences are compatible.
     */
    private boolean isGroupFoodPreferenceCompatible(Group group) {
        // Implement your logic to check group food preference compatibility
        // You may need to add a method in GroupAlgorithm to handle this check
        return true;
    }

    /**
     * Checks if the group meets gender diversity requirements.
     */
    private boolean isGenderDiverse(Group group) {
        // Implement your logic to check gender diversity in the group
        // You may need to add a method in GroupAlgorithm to handle this check
        return true;
    }

    /**
     * Checks if the kitchen utilization is acceptable.
     * A kitchen can be used by at most 3 pairs.
     */
    private boolean isKitchenUtilizationAcceptable(Group group) {
        for (Pair pair : group.getGroupPairs()) {
            if (GroupAlgorithm.getKitchenUsage(pair.getKitchen(), event1.getPairs()) >= 3) {
                return false;
            }
        }
        return true;
    }

    /**
     * Checks if the path length for the group is acceptable.
     * This ensures that the travel distance for participants is within a reasonable limit.
     */
    private boolean isPathLengthAcceptable(Group group) {
        List<Pair> currentPairs = group.getGroupPairs();
        double score = GroupAlgorithm.getPathLengthScore(currentPairs, currentPairs, event1.getAfterDinnerPartyLocation());
        if (score < 0.5) { // Example threshold, adjust as needed
            return false;
        }
        return true;
    }

    /**
     * Ensures that each pair dines with different pairs in all three courses.
     * This method checks that no pair dines with the same pair more than once.
     *
     * @param newGroup The new group to check.
     * @return true if each pair dines with different pairs in all three courses, false otherwise.
     */
    private boolean arePairsDiningWithDifferentPairs(Group newGroup) {
        List<Pair> pairsInNewGroup = newGroup.getGroupPairs();
        for (Pair pair : pairsInNewGroup) {
            for (Group existingGroup : event1.getGroups()) {
                List<Pair> pairsInExistingGroup = existingGroup.getGroupPairs();
                if (pairsInExistingGroup.contains(pair)) {
                    long commonPairsCount = pairsInNewGroup.stream().filter(pairsInExistingGroup::contains).count();
                    if (commonPairsCount > 1) {
                        return false; // Each pair must dine with different pairs in all three courses
                    }
                }
            }
        }
        return true;
    }

    private int getNextGroupNumber() {
        return event1.getGroups().stream()
                .mapToInt(Group::getNumber)
                .max()
                .orElse(0) + 1;
    }

}