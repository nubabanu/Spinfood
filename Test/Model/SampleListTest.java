package Model;

import Controller.Main;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * The committed sample is 237 registration rows. Pairing uses food, age, gender
 * as 1, 2, 3. Grouping uses criterion set A (food 1, path 2, age 3, gender 4).
 * Those are the priorities behind Daten/output.csv.
 */
class SampleListTest {

    @Test
    void sampleListKeepsEveryRegistrationAndFormsThePublishedPlan() {
        List<List<String>> registrations = Main.readCsv("Daten/teilnehmerliste.csv");
        List<String> party = Main.readCsv("Daten/partylocation.csv").get(0);
        assertEquals(237, registrations.size());

        int expectedPeople = 0;
        for (List<String> row : registrations) {
            assertTrue(row.size() >= 7);
            expectedPeople++;
            if (row.size() >= 14 && !row.get(10).isEmpty()) {
                expectedPeople++;
            }
        }

        SpinfoodEvent event = new SpinfoodEvent(new Location(
                Double.parseDouble(party.get(0)),
                Double.parseDouble(party.get(1))));
        event.createInitialParticipantsAndPairs(registrations);
        assertEquals(expectedPeople, event.getParticipants().size());

        event.createPairs(1, 2, 3);
        assertEquals(152, event.getPairs().size());

        event.createGroups(1, 3, 4, 2, 5);
        assertEquals(144, event.getGroups().size());

        int appetizer = 0;
        int mainCourse = 0;
        int dessert = 0;
        for (Group group : event.getGroups()) {
            assertNotNull(group.getKitchenOwner());
            assertTrue(group.getKitchenOwner().hasCooked());
            assertEquals(3, group.getGroupPairs().size());
            if (group.getCourse() == Course.APPETIZER) {
                appetizer++;
            } else if (group.getCourse() == Course.MAIN) {
                mainCourse++;
            } else if (group.getCourse() == Course.DESSERT) {
                dessert++;
            }
        }
        assertEquals(48, appetizer);
        assertEquals(48, mainCourse);
        assertEquals(48, dessert);

        for (Pair pair : event.getPairs()) {
            if (!pair.hasCooked()) {
                continue;
            }
            boolean hostsAKeptGroup = false;
            for (Group group : event.getGroups()) {
                if (group.getKitchenOwner() == pair) {
                    hostsAKeptGroup = true;
                    break;
                }
            }
            assertTrue(hostsAKeptGroup);
        }
    }
}
