package View;

import Model.Pair;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;
import java.util.ResourceBundle;

public class PairingResultWindow extends JFrame {

    public PairingResultWindow(List<Pair> pairs, ResourceBundle messages) {
        setTitle(messages.getString("pairingResultTitle"));
        setSize(600, 400);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);

        String[] columns = {
                messages.getString("pairNumber"),
                messages.getString("participant1"),
                messages.getString("participant2"),
                messages.getString("foodPreference"),
                messages.getString("participant2IsKitchenOwner")
        };
        DefaultTableModel model = new DefaultTableModel(columns, 0);

        int pairNumber = 1;
        for (Pair pair : pairs) {
            String participant1 = pair.getParticipant1().getName();
            String participant2 = pair.getParticipant2().getName();
            String foodPreference = pair.getFoodPreference().toString();  // Convert FoodPreference to String
            String participant2IsKitchenOwner = String.valueOf(pair.getPariticipant2IsKitchenOwner());  // Correct method name
            model.addRow(new Object[]{pairNumber++, participant1, participant2, foodPreference, participant2IsKitchenOwner});
        }

        JTable table = new JTable(model);
        table.setRowHeight(30);

        add(new JScrollPane(table), BorderLayout.CENTER);

        setVisible(true);
    }
}
