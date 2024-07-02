package View;

import Controller.Main;
import Model.Location;
import Model.SpinfoodEvent;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;

import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.HashSet;
import java.util.List;
import java.util.Set;


public class GUI extends JFrame {
    JFrame frame;
    JPanel panel;
    JButton splButton;
    JButton createPairsButton;
    JButton resetButton;
    JTable table;
    JScrollPane scrollPane;
    JComboBox<String> comboBox1;
    JComboBox<String> comboBox2;
    JComboBox<String> comboBox3;
    Set<String> selectedItems = new HashSet<>();


    public GUI() {
        frame = new JFrame("Spinfood");
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        panel = new JPanel();
        panel.setPreferredSize(new Dimension(1200, 1200));

        splButton = new JButton("Show Participant List");
        createPairsButton = new JButton("Create Pairs");
        resetButton = new JButton("Reset Choices");
        resetButton.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                resetCombos();
            }
        });
        splButton.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                String[] headers = {
                        " ", "ID", "Name", "FoodPreference", "Age", "Sex",
                        "Kitchen", "Kitchen_Story", "Kitchen_Longitude", "Kitchen_Latitude", "ID_2",
                        "Name_2", "Age_2", "Sex_2"
                };
                displayCsvData("Daten/teilnehmerliste.csv", headers);
            }
        });
        createPairsButton.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                String[] headers = {
                        " ", "ID", "Name", "FoodPreference", "Age", "Sex",
                        "Kitchen", "Kitchen_Story", "Kitchen_Longitude", "Kitchen_Latitude", "ID_2",
                        "Name_2", "Age_2", "Sex_2"
                };
                if((comboBox1.getSelectedIndex() == 1 || comboBox1.getSelectedIndex() == 2 || comboBox1.getSelectedIndex() == 3)
                    && (comboBox2.getSelectedIndex() == 1 || comboBox2.getSelectedIndex() == 2 || comboBox2.getSelectedIndex() == 3)
                        && (comboBox3.getSelectedIndex() == 1 || comboBox3.getSelectedIndex() == 2 || comboBox3.getSelectedIndex() == 3)){

                    Main.startCreatingPairs(comboBox1.getSelectedIndex(),comboBox2.getSelectedIndex(),comboBox3.getSelectedIndex());
                    displayCsvData("Daten/pairs.csv",headers);
                } else showErrorDialog("Please select 1-3 to create pairs");
            }
        });


        comboBox1 = createComboBox();
        comboBox2 = createComboBox();
        comboBox3 = createComboBox();
        comboBox1.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                // Optionally, do something when a selection is made
                updateCombos(comboBox1);
            }
        });
        comboBox2.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                // Optionally, do something when a selection is made
                updateCombos(comboBox2);
            }
        });
        comboBox3.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                // Optionally, do something when a selection is made
                updateCombos(comboBox3);
            }
        });

        panel.add(comboBox1);
        panel.add(comboBox2);
        panel.add(comboBox3);
        panel.add(splButton);
        panel.add(createPairsButton);
        panel.add(resetButton);

        // Initialize table with a DefaultTableModel
        table = new JTable(new DefaultTableModel());
        table.setAutoResizeMode(JTable.AUTO_RESIZE_OFF);  // Allow horizontal scroll
        scrollPane = new JScrollPane(table, JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED, JScrollPane.HORIZONTAL_SCROLLBAR_AS_NEEDED);
        scrollPane.setPreferredSize(new Dimension(1150, 1050));
        panel.add(scrollPane);

        frame.getContentPane().add(panel);

        frame.pack();
        frame.setVisible(true);
    }

    // Method to reset all JComboBoxes
    private void resetCombos() {
        comboBox1.setSelectedItem("-");
        comboBox2.setSelectedItem("-");
        comboBox3.setSelectedItem("-");
        updateCombos(null);  // Update all combos to reset available options
    }

    // Helper method to create a JComboBox with default settings
    private JComboBox<String> createComboBox() {
        JComboBox<String> comboBox = new JComboBox<>(new String[]{"-", "1", "2", "3"});
        comboBox.setSelectedItem("-");
        comboBox.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                updateCombos(comboBox);
            }
        });
        return comboBox;
    }


    private void updateCombos(JComboBox<String> changedCombo) {
        // Prevent action listeners from triggering while updating other combos
        ActionListener[] listeners1 = comboBox1.getActionListeners();
        ActionListener[] listeners2 = comboBox2.getActionListeners();
        ActionListener[] listeners3 = comboBox3.getActionListeners();
        for (ActionListener l : listeners1) comboBox1.removeActionListener(l);
        for (ActionListener l : listeners2) comboBox2.removeActionListener(l);
        for (ActionListener l : listeners3) comboBox3.removeActionListener(l);

        // Remember previous selections and set all selections to include all items
        String selectedItem1 = (String) comboBox1.getSelectedItem();
        String selectedItem2 = (String) comboBox2.getSelectedItem();
        String selectedItem3 = (String) comboBox3.getSelectedItem();
        selectedItems.clear();
        selectedItems.add(selectedItem1);
        selectedItems.add(selectedItem2);
        selectedItems.add(selectedItem3);

        // Update available options in all combos
        updateComboOptions(comboBox1, selectedItem1);
        updateComboOptions(comboBox2, selectedItem2);
        updateComboOptions(comboBox3, selectedItem3);

        // Re-add action listeners
        for (ActionListener l : listeners1) comboBox1.addActionListener(l);
        for (ActionListener l : listeners2) comboBox2.addActionListener(l);
        for (ActionListener l : listeners3) comboBox3.addActionListener(l);
    }

    private void updateComboOptions(JComboBox<String> combo, String selectedItem) {
        combo.removeAllItems();
        combo.addItem("-");
        for (int i = 1; i <= 3; i++) {
            String item = String.valueOf(i);
            if (!selectedItems.contains(item) || item.equals(selectedItem)) {
                combo.addItem(item);
            }
        }
        combo.setSelectedItem(selectedItem);
    }
    private void displayCsvData(String filepath, String[] headers) {
        List<List<String>> csvData = Controller.Main.readCsv(filepath); // Using readCsv from Main
        DefaultTableModel model = (DefaultTableModel) table.getModel();
        model.setRowCount(0); // Clear previous data
        model.setColumnIdentifiers(headers);

        // Add data to the table model
        for (List<String> rowData : csvData) {
            model.addRow(rowData.toArray(new String[0]));
        }
    }

    private void showErrorDialog(String message) {
        JDialog errorDialog = new JDialog(frame, "Error", true);
        errorDialog.setLayout(new BorderLayout());
        errorDialog.add(new JLabel(message, SwingConstants.CENTER), BorderLayout.CENTER);
        JButton okButton = new JButton("OK");
        okButton.addActionListener(e -> errorDialog.dispose());
        errorDialog.add(okButton, BorderLayout.SOUTH);
        errorDialog.setSize(300, 200);
        errorDialog.setLocationRelativeTo(frame);
        errorDialog.setVisible(true);
    }

}
