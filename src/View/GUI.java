package View;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.List;

public class GUI extends JFrame {
    JFrame frame;
    JPanel panel;
    JButton button;
    JTable table;
    JScrollPane scrollPane;

    public GUI() {
        frame = new JFrame("Spinfood");
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        panel = new JPanel();
        panel.setPreferredSize(new Dimension(1200, 1200));

        button = new JButton("Show Participant List");
        button.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                displayCsvData("Daten/teilnehmerliste.csv");
            }
        });

        panel.add(button);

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

    private void displayCsvData(String filepath) {
        List<List<String>> csvData = Controller.Main.readCsv(filepath); // Using readCsv from Main
        DefaultTableModel model = (DefaultTableModel) table.getModel();
        model.setRowCount(0); // Clear previous data

        String[] headers = {
                " ", "ID", "Name", "FoodPreference", "Age", "Sex",
                "Kitchen", "Kitchen_Story", "Kitchen_Longitude", "Kitchen_Latitude", "ID_2",
                "Name_2", "Age_2", "Sex_2"
        };
        model.setColumnIdentifiers(headers);

        // Add data to the table model
        for (List<String> rowData : csvData) {
            if (rowData.size() == headers.length) {  // Ensure row has correct number of columns
                model.addRow(rowData.toArray(new String[0]));
            }
        }
    }

    public static void main(String[] args) {
        new GUI();
    }
}
