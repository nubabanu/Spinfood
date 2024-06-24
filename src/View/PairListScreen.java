package View;

import Model.Participant;
import Model.FoodPreference;
import Model.Gender;
import Model.Kitchen;
import Model.KitchenExists;
import Model.PairAlgorithm;
import Model.Pair;
import Model.SpinfoodEvent;
import Model.Location;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.ResourceBundle;

public class PairListScreen extends JFrame {
    private ResourceBundle messages;

    public PairListScreen(ResourceBundle messages, String participantFilePath, String locationFilePath) {
        this.messages = messages;

        // Setzt den Fenstertitel
        setTitle(messages.getString("pairing.title"));
        setSize(1200, 800);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);   // Fenster zentrieren

        // Verwendet BorderLayout als Layout-Manager
        setLayout(new BorderLayout());

        // Liest die Teilnehmerdaten aus der CSV-Datei
        List<Participant> participants = readParticipants(participantFilePath);
        Location afterDinnerPartyLocation = readLocation(locationFilePath);

        // Erstellt eine Instanz von SpinfoodEvent und generiert die Paarungen
        SpinfoodEvent event = new SpinfoodEvent(afterDinnerPartyLocation);
        PairAlgorithm.handlePairMatchingWithPreference(
                participants,
                participants,
                1, // Beispiel für Priorität
                2, // Beispiel für Priorität
                3, // Beispiel für Priorität
                false, // Beispiel für boolean Wert
                event
        );
        List<Pair> pairs = event.getPairs();

        String[] columnNames = {
                "ID", "Name", "FoodPreference", "Age", "Sex", "Kitchen", "Kitchen_Story",
                "Kitchen_Longitude", "Kitchen_Latitude", "ID_2", "Name_2", "Age_2", "Sex_2"
        };

        Object[][] data = new Object[pairs.size()][columnNames.length];

        // Füllt die Tabellendaten
        for (int i = 0; i < pairs.size(); i++) {
            Pair pair = pairs.get(i);
            Participant p1 = pair.getParticipants().get(0);
            Participant p2 = pair.getParticipants().get(1);
            data[i][0] = p1.getId();
            data[i][1] = p1.getName();
            data[i][2] = p1.getFoodPreference().name();
            data[i][3] = String.valueOf(p1.getAge());
            data[i][4] = p1.getGender().name();
            data[i][5] = p1.getKitchen().getExists().name();
            data[i][6] = String.valueOf(p1.getKitchen().getStory());
            data[i][7] = String.valueOf(p1.getKitchen().getLocation().getLongitude());
            data[i][8] = String.valueOf(p1.getKitchen().getLocation().getLatitude());
            data[i][9] = p2.getId();
            data[i][10] = p2.getName();
            data[i][11] = String.valueOf(p2.getAge());
            data[i][12] = p2.getGender().name();
        }

        JTable table = new JTable(data, columnNames);
        JScrollPane scrollPane = new JScrollPane(table);
        add(scrollPane, BorderLayout.CENTER);

        // Erstellt ein Panel für die Schaltflächen
        JPanel buttonPanel = new JPanel();
        buttonPanel.setLayout(new FlowLayout());

        // Erstellt und fügt die Schaltflächen hinzu
        JButton modifyButton = new JButton(messages.getString("pairing.modify"));
        JButton continueButton = new JButton(messages.getString("pairing.continue"));
        JButton cancelButton = new JButton(messages.getString("pairing.cancel"));

        buttonPanel.add(modifyButton);
        buttonPanel.add(continueButton);
        buttonPanel.add(cancelButton);

        add(buttonPanel, BorderLayout.SOUTH);

        // Fügt ActionListener zu den Schaltflächen hinzu
        modifyButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                new MatchCriteriaScreen(messages); // Öffnet den MatchCriteriaScreen
                dispose(); // Schließt das aktuelle Fenster
            }
        });

        continueButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                // Öffnet ein neues Fenster
                // Hier sollte der Code zum Öffnen des neuen Fensters hinzugefügt werden
                // new NextScreen(messages); // Beispiel: Öffnen des nächsten Fensters
                dispose(); // Schließt das aktuelle Fenster
            }
        });

        cancelButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                dispose(); // Schließt das aktuelle Fenster
            }
        });

        // Zeigt das Fenster
        setVisible(true);
    }

    private List<Participant> readParticipants(String filepath) {
        List<Participant> participants = new ArrayList<>();
        try (BufferedReader br = new BufferedReader(new FileReader(filepath))) {
            String line;
            while ((line = br.readLine()) != null) {
                // Verwendet reguläre Ausdrücke, um Sonderzeichen in der CSV-Datei zu verarbeiten
                String[] fields = line.split(";");
                String id = fields[0];
                String name = fields[1];
                FoodPreference foodPreference = FoodPreference.valueOf(fields[2]);
                int age = Integer.parseInt(fields[3]);
                Gender gender = Gender.valueOf(fields[4]);
                KitchenExists kitchenExists = KitchenExists.valueOf(fields[5]);
                int kitchenStory = Integer.parseInt(fields[6]);
                double kitchenLongitude = Double.parseDouble(fields[7]);
                double kitchenLatitude = Double.parseDouble(fields[8]);
                Kitchen kitchen = new Kitchen(kitchenExists, kitchenStory, kitchenLongitude, kitchenLatitude);
                Participant participant = new Participant(id, name, foodPreference, age, gender, kitchen);
                participants.add(participant);
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
        return participants;
    }

    private Location readLocation(String filepath) {
        try (BufferedReader br = new BufferedReader(new FileReader(filepath))) {
            String line;
            if ((line = br.readLine()) != null) {
                String[] fields = line.split(";");
                double longitude = Double.parseDouble(fields[0]);
                double latitude = Double.parseDouble(fields[1]);
                return new Location(longitude, latitude);
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
        return null;
    }

}
