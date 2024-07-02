package View;

import Controller.Main;
import Model.Location;
import Model.Pair;
import Model.SpinfoodEvent;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableColumn;
import java.awt.*;
import java.util.List;
import java.util.HashSet;
import java.util.ResourceBundle;
import java.util.Set;

public class CriteriaSelectionWindow extends JFrame {

    private JTable pairTable1;
    private JTable pairTable2;
    private ResourceBundle messages;

    public CriteriaSelectionWindow(ResourceBundle messages) {
        this.messages = messages;
        setTitle(messages.getString("criteriaWindowTitle"));
        setSize(800, 400);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);

        setLayout(new BorderLayout());

        JLabel instructionLabel = new JLabel(messages.getString("criteriaInstruction"), SwingConstants.CENTER);
        add(instructionLabel, BorderLayout.NORTH);

        JPanel leftPanel = createCriteriaPanel(1);
        JPanel rightPanel = createCriteriaPanel(2);

        JPanel contentPanel = new JPanel(new GridLayout(1, 2));
        contentPanel.add(leftPanel);
        contentPanel.add(rightPanel);

        add(contentPanel, BorderLayout.CENTER);

        setVisible(true);
    }

    private JPanel createCriteriaPanel(int tableNumber) {
        JPanel panel = new JPanel(new BorderLayout());

        String[] columns = {messages.getString("criteria"), messages.getString("importance")};
        String[][] data = {
                {messages.getString("foodPreference"), ""},
                {messages.getString("ageDifference"), ""},
                {messages.getString("genderDiversity"), ""}
        };

        DefaultTableModel model = new DefaultTableModel(data, columns) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return column == 1;
            }
        };

        JTable table = new JTable(model);
        table.setRowHeight(30);

        JComboBox<String> comboBox = new JComboBox<>(new String[]{"1", "2", "3"});
        TableColumn importanceColumn = table.getColumnModel().getColumn(1);
        importanceColumn.setCellEditor(new DefaultCellEditor(comboBox));

        panel.add(new JScrollPane(table), BorderLayout.CENTER);

        if (tableNumber == 1) {
            pairTable1 = table;
        } else {
            pairTable2 = table;
        }

        JPanel buttonPanel = new JPanel(new FlowLayout());
        JButton startButton = new JButton(messages.getString("startButton"));
        JButton cancelButton = new JButton(messages.getString("cancelButton"));
        buttonPanel.add(startButton);
        buttonPanel.add(cancelButton);
        panel.add(buttonPanel, BorderLayout.SOUTH);

        startButton.addActionListener(e -> handlePair(table, messages.getString("errorMessage")));
        cancelButton.addActionListener(e -> dispose());

        return panel;
    }

    private void handlePair(JTable table, String errorMessage) {
        Set<String> selectedValues = new HashSet<>();
        for (int row = 0; row < table.getRowCount(); row++) {
            Object value = table.getValueAt(row, 1);
            if (value != null && !selectedValues.add(value.toString())) {
                // Show error message if there are duplicate values
                JOptionPane.showMessageDialog(this, errorMessage, "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }
        }

        int foodPreference = Integer.parseInt((String) table.getValueAt(0, 1));
        int ageDifference = Integer.parseInt((String) table.getValueAt(1, 1));
        int genderDiversity = Integer.parseInt((String) table.getValueAt(2, 1));

        // 调用配对算法并显示结果
        List<Pair> pairs = pairParticipants(foodPreference, ageDifference, genderDiversity);
        displayPairs(pairs);
    }

    private List<Pair> pairParticipants(int foodPreference, int ageDifference, int genderDiversity) {
        // 读取CSV数据
        List<List<String>> participants = Main.readCsv("Daten/teilnehmerliste.csv");

        // 创建SpinfoodEvent实例并调用配对算法
        SpinfoodEvent event = new SpinfoodEvent(new Location(0.0, 0.0)); // 实例化位置, 可根据需要调整
        event.createInitialParticipantsAndPairs(participants);
        event.createPairs(foodPreference, ageDifference, genderDiversity);

        return event.getPairs();
    }

    private void displayPairs(List<Pair> pairs) {
        // 创建并显示配对结果窗口
        new PairingResultWindow(pairs, messages);
    }
}