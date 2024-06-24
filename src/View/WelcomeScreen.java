package View;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.Locale;
import java.util.ResourceBundle;

public class WelcomeScreen extends JFrame {
    private ResourceBundle messages;

    public WelcomeScreen(ResourceBundle messages) {
        this.messages = messages;

        // Setze den Fenstertitel
        setTitle("Spinfood Event");
        setSize(500, 400);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);  // Fenster zentrieren

        JPanel panel = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);


        // Erstelle Menüleiste
        JMenuBar menuBar = new JMenuBar();
        setJMenuBar(menuBar);

        JMenu languageMenu = new JMenu("Language");
        menuBar.add(languageMenu);

        JMenuItem germanMenuItem = new JMenuItem("Deutsch");
        languageMenu.add(germanMenuItem);
        germanMenuItem.addActionListener(e -> switchLanguage("de", "DE"));

        JMenuItem englishMenuItem = new JMenuItem("English");
        languageMenu.add(englishMenuItem);
        englishMenuItem.addActionListener(e -> switchLanguage("en", "US"));

        add(panel);
        placeComponents(panel, gbc);

        // Zeige das Fenster
        setVisible(true);
    }

    private void placeComponents(JPanel panel, GridBagConstraints gbc) {
        gbc.anchor = GridBagConstraints.WEST;
        gbc.fill = GridBagConstraints.HORIZONTAL;

        // Erstelle Willkommen-Label
        JLabel welcomeLabel = new JLabel(messages.getString("welcome.message"), SwingConstants.CENTER);
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.gridwidth = 2;
        panel.add(welcomeLabel, gbc);

        JPanel buttonPanel = new JPanel(new GridLayout(1, 2, 10, 0));

        // Erstelle "Ja"-Button
        JButton yesButton = new JButton(messages.getString("yes.button"));
        buttonPanel.add(yesButton);
        // Erstelle "Nein"-Button
        JButton noButton = new JButton(messages.getString("no.button"));
        buttonPanel.add(noButton);

        gbc.gridx = 0;
        gbc.gridy = 1;
        gbc.gridwidth = 2;
        panel.add(buttonPanel, gbc);

        // Setze Button-Aktionen
        yesButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                // Öffne das Benutzerinformationsfenster
                new UserInfoScreen(messages);
                // Schließe das Willkommensfenster
                dispose();
            }
        });

        noButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                // Beende das Programm
                System.exit(0);
            }
        });
    }

    private void switchLanguage(String language, String country) {
        Locale locale = new Locale(language, country);
        messages = ResourceBundle.getBundle("messages", locale);
        // Erstelle das Fenster neu, um die neue Sprache anzuwenden
        dispose();
        new WelcomeScreen(messages);
    }
}