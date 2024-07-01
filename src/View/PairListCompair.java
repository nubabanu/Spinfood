package View;

import Model.Pair;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

public class PairListCompair extends JFrame {
    private List<Pair> pairsList1;
    private List<Pair> pairsList2;
    private JTable pairTable1;
    private JTable pairTable2;

    public PairListCompair(List<Pair> pairsList1, List<Pair> pairsList2) {
        this.pairsList1 = pairsList1;
        this.pairsList2 = pairsList2;

        setTitle("Pair Comparison");
        setSize(1200, 600);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);

        JPanel mainPanel = new JPanel(new GridLayout(1, 2));
        setContentPane(mainPanel);

        pairTable1 = new JTable();
        JScrollPane pairScrollPane1 = new JScrollPane(pairTable1);
        mainPanel.add(pairScrollPane1);

        pairTable2 = new JTable();
        JScrollPane pairScrollPane2 = new JScrollPane(pairTable2);
        mainPanel.add(pairScrollPane2);

        updatePairTables();
    }

    private void updatePairTables() {
        DefaultTableModel tableModel1 = createPairTableModel(pairsList1);
        pairTable1.setModel(tableModel1);

        DefaultTableModel tableModel2 = createPairTableModel(pairsList2);
        pairTable2.setModel(tableModel2);
    }

    private DefaultTableModel createPairTableModel(List<Pair> pairs) {
        String[] columnNames = {"Pair ID", "Participant 1", "Participant 2", "Food Preference Deviation", "Age Difference", "Gender Diversity"};

        DefaultTableModel tableModel = new DefaultTableModel(columnNames, 0);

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

        return tableModel;
    }
}
