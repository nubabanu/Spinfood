package Model;

import Controller.Main;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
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

    /**
     * Person3 is in a grouped pair. The six unpaired people are meat eaters, so they
     * cannot take the vegan seat, and the eight ungrouped pairs share a kitchen with
     * too many registrations for the grouping check. The cancellation still has to
     * use one of those waiting pairs. One dropout must not delete the nine groups.
     */
    @Test
    void cancellingOneGroupedGuestKeepsTheCluster() {
        List<List<String>> registrations = Main.readCsv("Daten/teilnehmerliste.csv");
        List<String> party = Main.readCsv("Daten/partylocation.csv").get(0);
        SpinfoodEvent event = new SpinfoodEvent(new Location(
                Double.parseDouble(party.get(0)),
                Double.parseDouble(party.get(1))));
        event.createInitialParticipantsAndPairs(registrations);
        event.createPairs(1, 2, 3);
        assertEquals(152, event.getPairs().size());
        event.createGroups(1, 3, 4, 2, 5);
        assertEquals(144, event.getGroups().size());

        Participant person3 = null;
        for (Participant participant : event.getParticipants()) {
            if ("01be5c1f-4aa1-458d-a530-b1c109ffbb55".equals(participant.getId())) {
                person3 = participant;
                break;
            }
        }
        assertNotNull(person3);

        Pair cancelledPair = null;
        for (Pair pair : event.getPairs()) {
            if (pair.getParticipants().contains(person3)) {
                cancelledPair = pair;
                break;
            }
        }
        assertNotNull(cancelledPair);

        List<Participant> waitingParticipants = new ArrayList<>(event.getSuccessorParticipants());
        List<Pair> waitingPairs = new ArrayList<>(event.getSuccessorPairs());
        assertTrue(waitingParticipants.size() > 0);
        assertTrue(waitingPairs.size() > 0);

        event.handleCancellingParticipant(List.of(person3));

        assertEquals(144, event.getGroups().size());
        int appetizer = 0;
        int mainCourse = 0;
        int dessert = 0;
        for (Group group : event.getGroups()) {
            assertNotNull(group.getKitchenOwner());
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

        boolean usedWaitingParticipant = false;
        if (event.getPairs().contains(cancelledPair)) {
            assertFalse(cancelledPair.getParticipants().contains(person3));
            for (Participant participant : cancelledPair.getParticipants()) {
                if (waitingParticipants.contains(participant)) {
                    usedWaitingParticipant = true;
                }
            }
            assertEquals(152, event.getPairs().size());
        } else {
            assertEquals(151, event.getPairs().size());
            for (Group group : event.getGroups()) {
                assertFalse(group.getGroupPairs().contains(cancelledPair));
            }
        }

        boolean usedWaitingPair = false;
        for (Pair waitingPair : waitingPairs) {
            for (Group group : event.getGroups()) {
                if (group.getGroupPairs().contains(waitingPair)) {
                    usedWaitingPair = true;
                    break;
                }
            }
        }
        assertTrue(usedWaitingParticipant || usedWaitingPair);
    }
}
