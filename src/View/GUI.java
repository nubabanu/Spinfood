package View;

import Controller.Main;

import javax.swing.*;
import java.awt.*;
import java.io.File;
import java.util.ResourceBundle;

public class GUI extends JFrame {
    private ResourceBundle messages;
    private JButton languageButton;
    private JButton importFileButton1;
    private JButton importFileButton2;
    private JButton yesButton;
    private JButton cancelButton;
    private JLabel questionLabel;
    private JLabel fileNameLabel1; // 文件名标签1
    private JLabel fileNameLabel2; // 文件名标签2
    private File selectedFile1;
    private File selectedFile2;

    public GUI(ResourceBundle messages) {
        this.messages = messages;
        initComponents();
    }

    private void initComponents() {
        setTitle(messages.getString("title"));
        setSize(800, 400); // 调整窗口大小以适应两个文件名标签
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());

        languageButton = new JButton(messages.getString("languageButton"));
        importFileButton1 = new JButton(messages.getString("importFileButton1"));
        importFileButton2 = new JButton(messages.getString("importFileButton2"));
        yesButton = new JButton(messages.getString("yesButton"));
        cancelButton = new JButton(messages.getString("cancelButton"));
        questionLabel = new JLabel(messages.getString("questionLabel"), JLabel.CENTER);
        fileNameLabel1 = new JLabel("", JLabel.CENTER); // 初始化文件名标签1
        fileNameLabel2 = new JLabel("", JLabel.CENTER); // 初始化文件名标签2

        // 顶部面板
        JPanel topPanel = new JPanel(new BorderLayout());
        JPanel leftTopPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JPanel rightTopPanel = new JPanel(new GridBagLayout());
        leftTopPanel.add(languageButton);

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.anchor = GridBagConstraints.WEST;

        gbc.gridx = 0;
        gbc.gridy = 0;
        rightTopPanel.add(importFileButton1, gbc);

        gbc.gridx = 1;
        rightTopPanel.add(fileNameLabel1, gbc);

        gbc.gridx = 0;
        gbc.gridy = 1;
        rightTopPanel.add(importFileButton2, gbc);

        gbc.gridx = 1;
        rightTopPanel.add(fileNameLabel2, gbc);

        topPanel.add(leftTopPanel, BorderLayout.WEST);
        topPanel.add(rightTopPanel, BorderLayout.EAST);
        add(topPanel, BorderLayout.NORTH);

        // 提问标签
        add(questionLabel, BorderLayout.CENTER);

        // 底部面板
        JPanel bottomPanel = new JPanel(new FlowLayout());
        bottomPanel.add(yesButton);
        bottomPanel.add(cancelButton);
        add(bottomPanel, BorderLayout.SOUTH);

        languageButton.addActionListener(e -> showLanguageMenu(languageButton));
        importFileButton1.addActionListener(e -> importFile(1));
        importFileButton2.addActionListener(e -> importFile(2));
        yesButton.addActionListener(e -> startPairing());
        cancelButton.addActionListener(e -> System.exit(0));
    }



    private void showLanguageMenu(JButton button) {
        JPopupMenu languageMenu = new JPopupMenu();
        JMenuItem germanItem = new JMenuItem("Deutsch");
        JMenuItem englishItem = new JMenuItem("English");

        germanItem.addActionListener(e -> {
            Main.setLanguage("de", "DE");
            updateLanguage(Main.getMessages());
        });
        englishItem.addActionListener(e -> {
            Main.setLanguage("en", "US");
            updateLanguage(Main.getMessages());
        });

        languageMenu.add(germanItem);
        languageMenu.add(englishItem);
        languageMenu.show(button, button.getWidth() / 2, button.getHeight() / 2);
    }

    private void importFile(int fileNumber) {
        JFileChooser fileChooser = new JFileChooser();
        int result = fileChooser.showOpenDialog(this);
        if (result == JFileChooser.APPROVE_OPTION) {
            if (fileNumber == 1) {
                selectedFile1 = fileChooser.getSelectedFile();
                fileNameLabel1.setText(messages.getString("fileSelected1") + ": " + selectedFile1.getName());
            } else {
                selectedFile2 = fileChooser.getSelectedFile();
                fileNameLabel2.setText(messages.getString("fileSelected2") + ": " + selectedFile2.getName());
            }
        }
    }

    private void startPairing() {
        if (selectedFile1 != null && selectedFile2 != null) {
            new CriteriaSelectionWindow(messages, selectedFile1.getPath(), selectedFile2.getPath());
            dispose();  // Close the current window
        } else {
            JOptionPane.showMessageDialog(this, messages.getString("noFileSelectedError"), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    public void updateLanguage(ResourceBundle newMessages) {
        this.messages = newMessages;
        setTitle(messages.getString("title"));
        languageButton.setText(messages.getString("languageButton"));
        importFileButton1.setText(messages.getString("importFileButton1"));
        importFileButton2.setText(messages.getString("importFileButton2"));
        yesButton.setText(messages.getString("pairButton"));
        cancelButton.setText(messages.getString("cancelButton"));
        questionLabel.setText(messages.getString("questionLabel"));
        if (selectedFile1 != null) {
            fileNameLabel1.setText(messages.getString("fileSelected1") + ": " + selectedFile1.getName());
        }
        if (selectedFile2 != null) {
            fileNameLabel2.setText(messages.getString("fileSelected2") + ": " + selectedFile2.getName());
        }
    }
}
