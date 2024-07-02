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

public class CriteriaSelectionWindow extends JFrame {

    private String partyLocationFilePath;
    private String participantFilePath;
    private JTable pairTable1;
    private JTable pairTable2;
    private JTable unpairedTable1;
    private JTable unpairedTable2;
    private JTextArea metricsTextArea1;
    private JTextArea metricsTextArea2;
    private ResourceBundle messages;
    private DefaultTableModel resultTableModel1;
    private DefaultTableModel resultTableModel2;
    private DefaultTableModel unpairedTableModel1;
    private DefaultTableModel unpairedTableModel2;

    public CriteriaSelectionWindow(ResourceBundle messages, String participantFilePath, String partyLocationFilePath) {
        this.messages = messages;
        this.participantFilePath = participantFilePath;
        this.partyLocationFilePath = partyLocationFilePath;
        setTitle(messages.getString("criteriaWindowTitle"));
        setSize(1600, 1000); // 调整窗口大小
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);

        setLayout(new BorderLayout());

        JLabel instructionLabel = new JLabel(messages.getString("criteriaInstruction"), SwingConstants.CENTER);
        add(instructionLabel, BorderLayout.NORTH);

        JPanel leftPanel = createCriteriaPanel(1);
        JPanel rightPanel = createCriteriaPanel(2);

        JPanel contentPanel = new JPanel(new GridLayout(1, 2, 10, 10)); // 设置左右表格之间的间距
        contentPanel.add(leftPanel);
        contentPanel.add(rightPanel);

        add(contentPanel, BorderLayout.CENTER);

        setVisible(true);
    }

    private JPanel createCriteriaPanel(int tableNumber) {
        JPanel panel = new JPanel(new BorderLayout(10, 10)); // 设置内边距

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
        criteriaTable.setPreferredScrollableViewportSize(new Dimension(400, 150)); // 设置表格的首选尺寸
        criteriaTable.setFillsViewportHeight(true);

        JComboBox<String> comboBox = new JComboBox<>(new String[]{"1", "2", "3", "4", "5"});
        TableColumn importanceColumn = criteriaTable.getColumnModel().getColumn(1);
        importanceColumn.setCellEditor(new DefaultCellEditor(comboBox));

        panel.add(new JScrollPane(criteriaTable), BorderLayout.NORTH);

        // 创建并添加配对结果表格面板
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
        resultTable.setPreferredScrollableViewportSize(new Dimension(400, 300)); // 设置表格的首选尺寸
        resultTable.setFillsViewportHeight(true);

        JPanel resultPanel = new JPanel(new BorderLayout());
        JLabel resultLabel = new JLabel(messages.getString("pairingResultTitle"), SwingConstants.CENTER);
        resultPanel.add(resultLabel, BorderLayout.NORTH);
        resultPanel.add(new JScrollPane(resultTable), BorderLayout.CENTER);

        // 创建并添加未配对参与者表格面板
        String[] unpairedColumns = {
                messages.getString("name"),
                messages.getString("foodPreference"),
                messages.getString("age"),
                messages.getString("gender"),
                messages.getString("kitchen")
        };

        DefaultTableModel unpairedTableModel = new DefaultTableModel(unpairedColumns, 0);
        JTable unpairedTable = new JTable(unpairedTableModel);
        unpairedTable.setRowHeight(30);
        unpairedTable.setPreferredScrollableViewportSize(new Dimension(400, 150)); // 设置表格的首选尺寸
        unpairedTable.setFillsViewportHeight(true);

        JPanel unpairedPanel = new JPanel(new BorderLayout());
        JLabel unpairedLabel = new JLabel(messages.getString("unpairedParticipants"), SwingConstants.CENTER);
        unpairedPanel.add(unpairedLabel, BorderLayout.NORTH);
        unpairedPanel.add(new JScrollPane(unpairedTable), BorderLayout.CENTER);

        // 创建并添加配对指标 JTextArea 面板
        JTextArea metricsTextArea = new JTextArea();
        metricsTextArea.setRows(10); // 设置文本区域的行数
        metricsTextArea.setEditable(false);
        JScrollPane metricsScrollPane = new JScrollPane(metricsTextArea);

        JPanel combinedPanel = new JPanel(new BorderLayout(10, 10));
        combinedPanel.add(resultPanel, BorderLayout.NORTH);
        combinedPanel.add(unpairedPanel, BorderLayout.CENTER);
        combinedPanel.add(metricsScrollPane, BorderLayout.SOUTH);

        panel.add(combinedPanel, BorderLayout.CENTER);

        if (tableNumber == 1) {
            pairTable1 = criteriaTable;
            resultTableModel1 = resultTableModel;
            unpairedTable1 = unpairedTable;
            unpairedTableModel1 = unpairedTableModel;
            metricsTextArea1 = metricsTextArea;
        } else {
            pairTable2 = criteriaTable;
            resultTableModel2 = resultTableModel;
            unpairedTable2 = unpairedTable;
            unpairedTableModel2 = unpairedTableModel;
            metricsTextArea2 = metricsTextArea;
        }

        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT)); // 设置按钮对齐方式
        JButton startButton = new JButton(messages.getString("startButton"));
        JButton cancelButton = new JButton(messages.getString("cancelButton"));
        JButton nextButton = new JButton(messages.getString("nextToGroupFormationButton"));
        buttonPanel.add(startButton);
        buttonPanel.add(cancelButton);
        buttonPanel.add(nextButton);
        panel.add(buttonPanel, BorderLayout.SOUTH);

        startButton.addActionListener(e -> handlePair(criteriaTable, resultTableModel, unpairedTableModel, metricsTextArea, messages.getString("errorMessage")));
        cancelButton.addActionListener(e -> dispose());
        nextButton.addActionListener(e -> handleNextToGroupFormation());

        return panel;
    }

    private void handlePair(JTable criteriaTable, DefaultTableModel resultTableModel, DefaultTableModel unpairedTableModel, JTextArea metricsTextArea, String errorMessage) {
        Set<String> selectedValues = new HashSet<>();
        for (int row = 0; row < criteriaTable.getRowCount(); row++) {
            Object value = criteriaTable.getValueAt(row, 1);
            if (value != null && !selectedValues.add(value.toString())) {
                // Show error message if there are duplicate values
                JOptionPane.showMessageDialog(this, errorMessage, "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }
        }

        int foodPreference = Integer.parseInt((String) criteriaTable.getValueAt(0, 1));
        int ageDifference = Integer.parseInt((String) criteriaTable.getValueAt(1, 1));
        int genderDiversity = Integer.parseInt((String) criteriaTable.getValueAt(2, 1));
        int pathLength = Integer.parseInt((String) criteriaTable.getValueAt(3, 1));
        int numberOfElements = Integer.parseInt((String) criteriaTable.getValueAt(4, 1));

        // 调用配对算法并显示结果
        SpinfoodEvent event = new SpinfoodEvent(new Location(0.0, 0.0)); // 实例化位置, 可根据需要调整
        List<List<String>> participants = Main.readCsv("Daten/teilnehmerliste.csv");
        event.createInitialParticipantsAndPairs(participants);
        event.createPairs(foodPreference, ageDifference, genderDiversity);

        List<Pair> pairs = event.getPairs();
        List<Participant> unpairedParticipants = PairAlgorithm.findParticipantsWithoutPartner(event.getParticipants(), pairs);

        updateResultTable(resultTableModel, pairs);
        updateUnpairedTable(unpairedTableModel, unpairedParticipants);
        updateMetricsTextArea(metricsTextArea, event);
    }

    private void updateResultTable(DefaultTableModel resultTableModel, List<Pair> pairs) {
        resultTableModel.setRowCount(0); // 清空表格内容

        int pairNumber = 1;
        for (Pair pair : pairs) {
            String participant1 = pair.getParticipant1().getName();
            String participant2 = pair.getParticipant2().getName();
            String foodPreference = pair.getFoodPreference().toString();  // Convert FoodPreference to String
            String participant2IsKitchenOwner = String.valueOf(pair.getPariticipant2IsKitchenOwner());
            resultTableModel.addRow(new Object[]{pairNumber++, participant1, participant2, foodPreference, participant2IsKitchenOwner});
        }
    }

    private void updateUnpairedTable(DefaultTableModel unpairedTableModel, List<Participant> unpairedParticipants) {
        unpairedTableModel.setRowCount(0); // 清空表格内容

        for (Participant participant : unpairedParticipants) {
            String kitchen = participant.getKitchen() != null ? participant.getKitchen().toString() : "";
            unpairedTableModel.addRow(new Object[]{
                    participant.getName(),
                    participant.getFoodPreference().toString(),
                    participant.getAge(),
                    participant.getGender().toString(),
                    kitchen
            });
        }
    }

    private void updateMetricsTextArea(JTextArea metricsTextArea, SpinfoodEvent event) {
        // 使用 ByteArrayOutputStream 捕获 showMetricsOfPairs 的输出
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        PrintStream ps = new PrintStream(baos);
        PrintStream old = System.out;
        System.setOut(ps);

        // 调用 showMetricsOfPairs 方法
        event.showMetricsOfPairs();

        // 还原 System.out
        System.out.flush();
        System.setOut(old);

        // 将捕获的输出设置到 JTextArea
        metricsTextArea.setText(baos.toString());
    }

    private void handleNextToGroupFormation() {
        // 在这里添加处理组形成逻辑的代码
        // 可以创建新的窗口或执行其他操作
        JOptionPane.showMessageDialog(this, "Proceeding to group formation...", "Info", JOptionPane.INFORMATION_MESSAGE);
    }
}
