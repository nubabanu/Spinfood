package View;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import java.util.ResourceBundle;

public class ParticipantListWindow extends JFrame {

    public ParticipantListWindow(ResourceBundle messages) {
        setTitle(messages.getString("participantListTitle"));
        setSize(1000, 800);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);

        DefaultTableModel tableModel = new DefaultTableModel();
        JTable table = new JTable(tableModel);
        JScrollPane scrollPane = new JScrollPane(table);
        add(scrollPane, BorderLayout.CENTER);

        try (BufferedReader br = new BufferedReader(new FileReader("Daten/teilnehmerliste.csv"))) {
            String line = br.readLine(); // Read the header line
            if (line != null) {
                String[] columns = line.split(",");
                tableModel.setColumnIdentifiers(columns);
                while ((line = br.readLine()) != null) {
                    String[] data = line.split(",");
                    tableModel.addRow(data);
                }
            }
        } catch (IOException e) {
            e.printStackTrace();
        }

        setVisible(true);
    }
}
