package View;

import javax.swing.*;
import java.awt.*;
import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.ResourceBundle;

public class PairListScreen extends JFrame {
    private ResourceBundle messages;

    public PairListScreen(ResourceBundle messages, String filepath) {
        this.messages = messages;

        // 设置窗口标题
        setTitle(messages.getString("pairing.title"));
        setSize(1000, 1000);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);   // Fenster zentrieren

        // Verwende BorderLayout als Layout-Manager
        setLayout(new BorderLayout());
        List<String[]> pairs = readCsv(filepath);

        String[] columnNames = {
                messages.getString("pairing.column1"),
                messages.getString("pairing.column2"),
                messages.getString("pairing.column3"),
                messages.getString("pairing.column4"),
                messages.getString("pairing.column5"),
                messages.getString("pairing.column6")
        };

        Object[][] data = new Object[pairs.size()][6];

        // 填充表格数据
        for (int i = 0; i < pairs.size(); i++) {
            String[] pair = pairs.get(i);
            for (int j = 0; j < pair.length && j < columnNames.length; j++) {
                data[i][j] = pair[j];
            }
        }

        JTable table = new JTable(data, columnNames);
        JScrollPane scrollPane = new JScrollPane(table);

        add(scrollPane, BorderLayout.CENTER);

        // Zeige das Fenster
        setVisible(true);
    }

    private List<String[]> readCsv(String filepath) {
        List<String[]> pairs = new ArrayList<>();
        try (BufferedReader br = new BufferedReader(new FileReader(filepath))) {
            String line;
            while ((line = br.readLine()) != null) {
                String[] pair = line.split(",");
                pairs.add(pair);
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
        return pairs;
    }
}
