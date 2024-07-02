package View;

import Controller.Main;

import javax.swing.*;
import java.awt.*;
import java.util.ResourceBundle;

public class GUI extends JFrame {
    private ResourceBundle messages;
    private JButton languageButton;
    private JButton showListButton;
    private JButton yesButton;
    private JButton cancelButton;
    private JLabel questionLabel;

    public GUI(ResourceBundle messages) {
        this.messages = messages;
        initComponents();
    }

    private void initComponents() {
        setTitle(messages.getString("title"));
        setSize(400, 200);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new BorderLayout());

        languageButton = new JButton(messages.getString("languageButton"));
        showListButton = new JButton(messages.getString("showListButton"));
        yesButton = new JButton(messages.getString("yesButton"));
        cancelButton = new JButton(messages.getString("cancelButton"));
        questionLabel = new JLabel(messages.getString("questionLabel"), JLabel.CENTER);

        JPanel topPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        topPanel.add(languageButton);
        topPanel.add(showListButton);
        add(topPanel, BorderLayout.NORTH);
        add(questionLabel, BorderLayout.CENTER);

        JPanel bottomPanel = new JPanel(new FlowLayout());
        bottomPanel.add(yesButton);
        bottomPanel.add(cancelButton);
        add(bottomPanel, BorderLayout.SOUTH);

        languageButton.addActionListener(e -> showLanguageMenu(languageButton));
        showListButton.addActionListener(e -> new ParticipantListWindow(messages));
        yesButton.addActionListener(e -> startPairing());
        cancelButton.addActionListener(e -> System.exit(0));
    }

    private void showLanguageMenu(JButton button) {
        JPopupMenu languageMenu = new JPopupMenu();
        JMenuItem germanItem = new JMenuItem("Deutsch");
        JMenuItem englishItem = new JMenuItem("English");

        germanItem.addActionListener(e -> Main.setLanguage("de", "DE"));
        englishItem.addActionListener(e -> Main.setLanguage("en", "US"));

        languageMenu.add(germanItem);
        languageMenu.add(englishItem);
        languageMenu.show(button, button.getWidth() / 2, button.getHeight() / 2);
    }

    private void startPairing() {
        new CriteriaSelectionWindow(messages);
        dispose();  // Close the current window
    }

    public void updateLanguage(ResourceBundle newMessages) {
        this.messages = newMessages;
        setTitle(messages.getString("title"));
        languageButton.setText(messages.getString("languageButton"));
        showListButton.setText(messages.getString("showListButton"));
        yesButton.setText(messages.getString("pairButton"));
        cancelButton.setText(messages.getString("cancelButton"));
        questionLabel.setText(messages.getString("questionLabel"));
    }
}
