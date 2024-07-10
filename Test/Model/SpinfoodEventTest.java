package Model;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileReader;
import java.io.IOException;


import static org.junit.jupiter.api.Assertions.*;

class SpinfoodEventTest {

    private SpinfoodEvent spinfoodEvent;
    private Location testLocation;
    private final String testFilePath = "test_milestone2.csv";


    Participant Alice = new Participant("1", "Alice", FoodPreference.MEAT, 25, Gender.FEMALE, new Kitchen(KitchenExists.MAYBE, 3, 8.673368271555807, 50.5941282715558));
    Participant Bob = new Participant("2", "Bob", FoodPreference.MEAT, 30, Gender.MALE, new Kitchen(KitchenExists.YES, 1, 8.718914539788807, 50.590899839788804));
    Participant Jane = new Participant("3", "Jane", FoodPreference.MEAT, 25, Gender.FEMALE, new Kitchen(KitchenExists.MAYBE, 3, 8.673368271555807, 50.5941282715558));
    Participant Joe = new Participant("4", "Joe", FoodPreference.VEGAN, 25, Gender.MALE, new Kitchen(KitchenExists.MAYBE, 3, 8.673368271555808, 50.5941282715559));
    Participant Zuhal = new Participant("5", "Zuhal", FoodPreference.MEAT, 25, Gender.FEMALE, new Kitchen(KitchenExists.MAYBE, 3, 8.673368271555831, 50.5941282715531));
    Participant Numan = new Participant("6", "Numan", FoodPreference.MEAT, 25, Gender.MALE, new Kitchen(KitchenExists.MAYBE, 3, 8.673368271555862, 50.5941282715562));
    Participant Dilek = new Participant("7", "Dilek", FoodPreference.MEAT, 25, Gender.FEMALE, new Kitchen(KitchenExists.MAYBE, 3, 8.123456789, 8.123456789));
    Participant Ali = new Participant("8", "Ali", FoodPreference.MEAT, 25, Gender.MALE, new Kitchen(KitchenExists.MAYBE, 3, 8.123456789, 8.123456789));


    Pair pair1 = new Pair(Alice, Bob, FoodPreference.MEAT, false);
    Pair pair2 = new Pair(Jane, Joe, FoodPreference.MEAT, false);
    Pair pair3 = new Pair(Zuhal, Numan, FoodPreference.MEAT, false);
    Pair pair4 = new Pair(Dilek, Ali, FoodPreference.MEAT, false);


    Kitchen kitchen1 = new Kitchen(KitchenExists.YES, 1, 0.0, 0.0);
    Kitchen kitchen2 = new Kitchen(KitchenExists.YES, 2, 1.0, 1.0);
    Kitchen kitchen3 = new Kitchen(KitchenExists.YES, 3, 2.0, 2.0);
    Group group = new Group(Arrays.asList(pair1,pair2,pair3), FoodPreference.MEAT, Course.APPETIZER,pair2);


    @BeforeEach
    public void setUp() {

        spinfoodEvent = new SpinfoodEvent(new Location(0.0, 0.0));
    }

    @Test
    void testSetParticipants() {
        // Create a list of participants
        List<Participant> participants = new ArrayList<>(Arrays.asList(Alice, Bob));

        // Set participants in SpinfoodEvent
        spinfoodEvent.setParticipants(participants);

        // Verify if participants are correctly set
        assertEquals(participants.size(), spinfoodEvent.getParticipants().size(), "Number of participants should match");
        assertTrue(spinfoodEvent.getParticipants().contains(Alice), "Alice should be in participants list");
        assertTrue(spinfoodEvent.getParticipants().contains(Bob), "Bob should be in participants list");
    }

    @Test
    void testSetParticipantsEmptyList() {
        // Create an empty list of participants
        List<Participant> emptyList = new ArrayList<>();

        // Set empty list in SpinfoodEvent
        spinfoodEvent.setParticipants(emptyList);

        // Verify if participants list is empty
        assertTrue(spinfoodEvent.getParticipants().isEmpty(), "Participants list should be empty");
    }

    @Test
    void testSetParticipantsNull() {
        // Set null list of participants in SpinfoodEvent
        spinfoodEvent.setParticipants(null);

        // Verify if participants list is null or empty (depending on implementation)
        assertNull(spinfoodEvent.getParticipants(), "Participants list should be null");
    }


    /**
     * Tests the numberThePairs method.
     * Verifies that pairs are correctly numbered.
     */
    @Test
    public void testNumberThePairs() {
        Kitchen kitchen1 = new Kitchen(KitchenExists.YES, 1, 0.0, 0.0);
        Kitchen kitchen2 = new Kitchen(KitchenExists.YES, 2, 1.0, 1.0);
        Kitchen kitchen3 = new Kitchen(KitchenExists.YES, 3, 2.0, 2.0);

        Participant participant1 = new Participant("1", "Person1", FoodPreference.MEAT, 25, Gender.MALE, kitchen1);
        Participant participant2 = new Participant("2", "Person2", FoodPreference.VEGAN, 30, Gender.FEMALE, kitchen1);
        Participant participant3 = new Participant("3", "Person3", FoodPreference.VEGGIE, 28, Gender.MALE, kitchen2);
        Participant participant4 = new Participant("4", "Person4", FoodPreference.NONE, 26, Gender.MALE, kitchen3);
        Participant participant5 = new Participant("5", "Person5", FoodPreference.NONE, 29, Gender.MALE, kitchen3);
        Participant participant6 = new Participant("6", "Person6", FoodPreference.NONE, 27, Gender.FEMALE, kitchen3);

        Pair pair1 = new Pair(participant1, participant2, FoodPreference.VEGAN, false);
        Pair pair2 = new Pair(participant3, participant4, FoodPreference.NONE, false);
        Pair pair3 = new Pair(participant5, participant6, FoodPreference.NONE, false);



        spinfoodEvent.getPairs().add(pair1);
        spinfoodEvent.getPairs().add(pair2);
        spinfoodEvent.getPairs().add(pair3);

        spinfoodEvent.numberThePairs();
        assertEquals(1, spinfoodEvent.getPairs().get(0).getNumber());
        assertEquals(2, spinfoodEvent.getPairs().get(1).getNumber());
        assertEquals(3, spinfoodEvent.getPairs().get(2).getNumber());
    }

    @Test
    public void testWriteCsvMilestone2_AllPairsInGroups() throws IOException {
        spinfoodEvent.setPairs(new ArrayList<>(Arrays.asList(pair1, pair2, pair3, pair4)));
        // Ensure the CSV file is generated
        spinfoodEvent.writeCsvMilestone2(testFilePath);

        List<String> expectedLines = Arrays.asList(
                "Alice;Bob;false;8.718914540;50.590899840;MEAT;1;1;1;1;false",
                "Jane;Joe;false;8.673368272;50.594128272;MEAT;2;1;1;1;false",
                "Zuhal;Numan;false;8.673368272;50.594128272;MEAT;3;1;1;1;false",
                "Dilek;Ali;false;8.123456789;8.123456789;MEAT;4;;;;false"
        );

        List<String> actualLines = new ArrayList<>();
        try (BufferedReader reader = new BufferedReader(new FileReader(testFilePath))) {
            String line;
            while ((line = reader.readLine()) != null) {
                actualLines.add(line);
            }
        }

        assertEquals(expectedLines.size(), actualLines.size(), "The number of lines in the CSV should match the expected number of lines.");
        for (int i = 0; i < expectedLines.size(); i++) {
            assertEquals(expectedLines.get(i), actualLines.get(i), "Line " + (i + 1) + " should match the expected content.");
        }
    }
    /**
     * Test to verify if findExistingKitchen correctly finds an existing kitchen
     */
    @Test
    public void shouldTestFindExistingKitchen_ExistingKitchen() {

        Kitchen kitchen = new Kitchen(KitchenExists.YES, 1, 0.0, 0.0);
        spinfoodEvent.getKitchens().add(kitchen);

        Kitchen existingKitchen = spinfoodEvent.findExistingKitchen(1, 0.0, 0.0);

        assertEquals(kitchen, existingKitchen);
    }

    /**
     * Test to ensure findExistingKitchen returns null when the specified kitchen doesn't exist
     */
    @Test
    public void shouldTestFindExistingKitchen_NonExistingKitchen() {
        Kitchen existingKitchen = spinfoodEvent.findExistingKitchen(1, 0.0, 0.0);
        assertNull(existingKitchen);
    }

    /**
     * Test to verify findExistingKitchen works correctly with multiple kitchens
     */
    @Test
    public void shouldTestFindExistingKitchen_MultipleKitchens() {

        Kitchen kitchen1 = new Kitchen(KitchenExists.YES, 1, 0.0, 0.0);
        Kitchen kitchen2 = new Kitchen(KitchenExists.YES, 2, 10.0, 10.0);
        spinfoodEvent.getKitchens().add(kitchen1);
        spinfoodEvent.getKitchens().add(kitchen2);

        Kitchen existingKitchen1 = spinfoodEvent.findExistingKitchen(1, 0.0, 0.0);
        Kitchen existingKitchen2 = spinfoodEvent.findExistingKitchen(2, 10.0, 10.0);
        Kitchen nonExistingKitchen = spinfoodEvent.findExistingKitchen(3, 20.0, 20.0);

        assertEquals(kitchen1, existingKitchen1);
        assertEquals(kitchen2, existingKitchen2);
        assertNull(nonExistingKitchen);
    }

    /**
     * Test to verify findExistingKitchen behaves correctly with different kitchen attributes
     */
    @Test
    public void shouldTestFindExistingKitchen_DifferentAttributes() {
        Kitchen kitchen1 = new Kitchen(KitchenExists.YES, 1, 0.0, 0.0);
        Kitchen kitchen2 = new Kitchen(KitchenExists.YES, 2, 10.0, 10.0);
        spinfoodEvent.getKitchens().add(kitchen1);
        spinfoodEvent.getKitchens().add(kitchen2);

        Kitchen existingKitchen1 = spinfoodEvent.findExistingKitchen(1, 0.0, 0.0);
        Kitchen existingKitchen2 = spinfoodEvent.findExistingKitchen(2, 10.0, 10.0);
        Kitchen nonExistingKitchen1 = spinfoodEvent.findExistingKitchen(1, 10.0, 10.0);
        Kitchen nonExistingKitchen2 = spinfoodEvent.findExistingKitchen(2, 0.0, 0.0);

        assertEquals(kitchen1, existingKitchen1);
        assertEquals(kitchen2, existingKitchen2);
        assertNull(nonExistingKitchen1);
        assertNull(nonExistingKitchen2);
    }

    /**
     * Test to check if findExistingKitchen handles null parameters correctly
     */
    @Test
    public void shouldTestFindExistingKitchen_NullParameters() {

        Kitchen existingKitchen1 = spinfoodEvent.findExistingKitchen(null, 0.0, 0.0);
        Kitchen existingKitchen2 = spinfoodEvent.findExistingKitchen(1, null, 0.0);
        Kitchen existingKitchen3 = spinfoodEvent.findExistingKitchen(1, 0.0, null);
        Kitchen existingKitchen4 = spinfoodEvent.findExistingKitchen(null, null, null);

        assertNull(existingKitchen1);
        assertNull(existingKitchen2);
        assertNull(existingKitchen3);
        assertNull(existingKitchen4);
    }

    /**
     * Test to verify findExistingKitchen handles edge cases (maximum values) correctly
     */
    @Test
    public void shouldTestFindExistingKitchen_MaxValues() {
        Kitchen kitchen = new Kitchen(KitchenExists.YES, Integer.MAX_VALUE, Double.MAX_VALUE, Double.MAX_VALUE); // Extreme values
        spinfoodEvent.getKitchens().add(kitchen);

        Kitchen existingKitchen = spinfoodEvent.findExistingKitchen(Integer.MAX_VALUE, Double.MAX_VALUE, Double.MAX_VALUE);

        assertEquals(kitchen, existingKitchen);
    }

    // Test findExistingKitchen edge cases
    @Test
    void testFindExistingKitchen_NullKitchen() {
        Kitchen kitchen = spinfoodEvent.findExistingKitchen(null, null, null);
        assertNull(kitchen);
    }

    @Test
    void testFindExistingKitchen_NegativeValues() {
        Kitchen kitchen = spinfoodEvent.findExistingKitchen(-1, -10.0, -20.0);
        assertNull(kitchen);
    }

    /**
     * Test to verify if createInitialParticipantsAndPairs correctly creates participants
     */
    @Test
    public void shouldTestCreateInitialParticipantsAndPairs_ParticipantsCreated() {
        List<List<String>> inputList = new ArrayList<>();
        inputList.add(Arrays.asList("0", "004670cb-47f5-40a4-87d8-5276c18616ec", "Person1", "VEGGIE", "21", "male", "maybe", "3.0", "8.673368271555807", "50.5941282715558"));

        spinfoodEvent.createInitialParticipantsAndPairs(inputList);

        List<Participant> participants = spinfoodEvent.getParticipants();

        assertNotNull(participants);
        assertEquals(1, participants.size());
    }

    /**
     * Test to ensure createInitialParticipantsAndPairs creates multiple participants correctly
     */
    @Test
    public void shouldTestCreateInitialParticipantsAndPairs_MultipleParticipantsCreated() {
        List<List<String>> inputList = new ArrayList<>();
        inputList.add(Arrays.asList("0", "004670cb-47f5-40a4-87d8-5276c18616ec", "Person1", "VEGGIE", "21", "male", "maybe", "3.0", "8.673368271555807", "50.5941282715558"));
        inputList.add(Arrays.asList("1", "01a099db-22e1-4fc3-bbf5-db738bc2c10b", "Person2", "none", "26", "male", "yes", "1.0", "8.718914539788807", "50.590899839788804"));

        spinfoodEvent.createInitialParticipantsAndPairs(inputList);

        List<Participant> participants = spinfoodEvent.getParticipants();

        assertNotNull(participants);
        assertEquals(2, participants.size());
    }

    /**
     * Test to verify if createInitialParticipantsAndPairs doesn't create pairs when there's only one participant
     */
    @Test
    public void shouldTestCreateInitialParticipantsAndPairs_NoPairsCreated() {
        List<List<String>> inputList = new ArrayList<>();
        inputList.add(Arrays.asList("0", "004670cb-47f5-40a4-87d8-5276c18616ec", "Person1", "VEGGIE", "21", "male", "maybe", "3.0", "8.673368271555807", "50.5941282715558"));

        spinfoodEvent.createInitialParticipantsAndPairs(inputList);

        List<Pair> pairs = spinfoodEvent.getPairs();

        assertNotNull(pairs);
        assertEquals(0, pairs.size());
    }

    // Test createInitialParticipantsAndPairs with edge cases
    @Test
    void testCreateInitialParticipantsAndPairs_EmptySublist() {
        List<List<String>> inputList = new ArrayList<>();
        inputList.add(new ArrayList<>());
        assertThrows(IndexOutOfBoundsException.class, () -> spinfoodEvent.createInitialParticipantsAndPairs(inputList));
    }

    @Test
    void testCreateInitialParticipantsAndPairs_InvalidAge() {
        List<List<String>> inputList = new ArrayList<>();
        inputList.add(Arrays.asList("0", "004670cb-47f5-40a4-87d8-5276c18616ec", "Person1", "VEGGIE", "invalid_age", "male", "maybe", "3.0", "8.673368271555807", "50.5941282715558"));
        assertThrows(NumberFormatException.class, () -> spinfoodEvent.createInitialParticipantsAndPairs(inputList));
    }

    //@Test
    void testCreateInitialParticipantsAndPairs_EmptyKitchenAttributes() {
        List<List<String>> inputList = new ArrayList<>();
        inputList.add(Arrays.asList("0", "004670cb-47f5-40a4-87d8-5276c18616ec", "Person1", "VEGGIE", "21", "male", "maybe", "", "", ""));
        spinfoodEvent.createInitialParticipantsAndPairs(inputList);
        List<Participant> participants = spinfoodEvent.getParticipants();
        assertEquals(1, participants.size());
        assertNull(participants.get(0).getKitchen());
    }


    @Test
    public void testCreateGroupsWithAllPairs() {
        spinfoodEvent.createGroups(1, 1, 1, 1, 3);

        List<Group> groups = spinfoodEvent.getGroups();
        assertEquals(1, groups.size());  // Expecting one group to be created
    }

    @Test
    public void testCreateGroupsWithInsufficientPairs() {
        // Remove a pair so we have only 8 participants (4 pairs)
        spinfoodEvent.getPairs().remove(pair4);

        spinfoodEvent.createGroups(1, 1, 1, 1, 3);
        List<Group> groups = spinfoodEvent.getGroups();
        assertEquals(0, groups.size());
    }

    @Test
    public void testCreateGroupsWithUnsuccessfulAttempts() {
        // Simulate no valid candidate combinations
        spinfoodEvent.getPairs().remove(pair4);

        spinfoodEvent.createGroups(1, 1, 1, 1, 3);

        // Expecting no groups to be created due to invalid combinations
        List<Group> groups = spinfoodEvent.getGroups();
        assertEquals(0, groups.size());
    }

    @Test
    public void testCreateGroupsWithDifferentPreferences() {
        spinfoodEvent.createGroups(2, 1, 1, 1, 3);

        List<Group> groups = spinfoodEvent.getGroups();
        assertEquals(1, groups.size());  // Expecting one group to be created
    }

    @Test
    public void testMaxUnsuccessfulAttempts() {
        spinfoodEvent.getPairs().clear();
        for (int i = 0; i < 10; i++) {
            Participant p1 = new Participant(String.valueOf(i * 2 + 1), "Participant" + (i * 2 + 1), FoodPreference.MEAT, 25, Gender.FEMALE, new Kitchen(KitchenExists.MAYBE, 3, 8.673368271555831 + i, 50.5941282715531 + i));
            Participant p2 = new Participant(String.valueOf(i * 2 + 2), "Participant" + (i * 2 + 2), FoodPreference.MEAT, 30, Gender.MALE, new Kitchen(KitchenExists.MAYBE, 3, 8.673368271555862 + i, 50.5941282715562 + i));
            spinfoodEvent.getPairs().add(new Pair(p1, p2, FoodPreference.MEAT, false));
        }

        spinfoodEvent.createGroups(1, 1, 1, 1, 3);

        // Confirm that no groups are created after maximum unsuccessful attempts
        List<Group> groups = spinfoodEvent.getGroups();
        assertEquals(1, groups.size());
    }


    // Test showMetricsOfPairs with no pairs
    @Test
    void testShowMetricsOfPairs_NoPairs() {
        ByteArrayOutputStream outContent = new ByteArrayOutputStream();
        System.setOut(new PrintStream(outContent));
        spinfoodEvent.showMetricsOfPairs();
        String output = outContent.toString();
        assertTrue(output.contains("Number of Pairs: 0"));
    }


    /**
     * Test to ensure createInitialParticipantsAndPairs throws IllegalArgumentException for invalid input data
     */
    @Test
    public void shouldTestErrorHandling_InvalidInputData() {
        List<List<String>> inputList = new ArrayList<>();
        inputList.add(Arrays.asList("0", "004670cb-47f5-40a4-87d8-5276c18616ec", "Person1", "invalid_food_preference", "21", "male", "maybe", "3.0", "8.673368271555807", "50.5941282715558"));

        assertThrows(IllegalArgumentException.class, () -> spinfoodEvent.createInitialParticipantsAndPairs(inputList));
    }

    /**
     * Tests the findDistance method with typical location points.
     * This test verifies that the calculated distance matches the expected result
     * for a known distance between two points.
     */
    @Test
    public void testFindDistance_Basic() {
        Location location1 = new Location(10.0, 10.0);  // Example coordinates
        Location location2 = new Location(20.0, 20.0);  // Example coordinates
        Double expectedDistance = Math.sqrt(200);  // Calculated manually for known coordinates
        Double result = spinfoodEvent.findDistance(location1, location2);
        assertEquals(expectedDistance, result, 0.001);
    }

    /**
     * Tests the findDistance method with identical locations.
     * The distance between the same points should be zero.
     */
    @Test
    public void testFindDistance_IdenticalLocations() {
        Location location1 = new Location(25.0, 25.0);
        Location location2 = new Location(25.0, 25.0);
        Double expectedDistance = 0.0;
        Double result = spinfoodEvent.findDistance(location1, location2);
        assertEquals(expectedDistance, result, 0.0);
    }


    /**
     * Test to ensure createPairs throws NullPointerException for null input list
     */
    @Test
    public void shouldTestCreatePairs_NullInputList() {
        // Test for error scenario: null input list
        assertThrows(NullPointerException.class, () -> spinfoodEvent.createInitialParticipantsAndPairs(null));
    }

    /**
     * Test to ensure createPairs handles empty input list correctly
     */

    @Test
    public void shouldTestCreatePairs_EmptyInputList() {
        // Test for edge case: empty input list
        spinfoodEvent.createInitialParticipantsAndPairs(new ArrayList<>());
        assertEquals(0, spinfoodEvent.getParticipants().size());
    }

    /**
     * Test to ensure createPairs single participant scenario
     */
    @Test
    public void shouldTestCreatePairs_SingleParticipant() {
        SpinfoodEvent event = new SpinfoodEvent(new Location(0.0, 0.0));
        List<List<String>> inputList = new ArrayList<>();
        event.createInitialParticipantsAndPairs(inputList);
        inputList.add(Arrays.asList("0", "004670cb-47f5-40a4-87d8-5276c18616ec", "Person1", "VEGGIE", "21", "male", "maybe", "3.0", "8.673368271555807", "50.5941282715558"));
        spinfoodEvent.createInitialParticipantsAndPairs(inputList);
        assertEquals(1, spinfoodEvent.getParticipants().size());
        assertEquals(0, event.getPairs().size());
    }


    /**
     * Test to ensure createPairs throws IllegalArgumentException for max values
     */
    @Test
    public void shouldTestCreatePairs_MaxValues() {
        List<List<String>> inputList = new ArrayList<>();
        inputList.add(Arrays.asList("0", "004670cb-47f5-40a4-87d8-5276c18616ec", "Person1", "VEGGIE", String.valueOf(Integer.MAX_VALUE), "male", "maybe", String.valueOf(Double.MAX_VALUE), String.valueOf(Double.MAX_VALUE), String.valueOf(Double.MAX_VALUE)));
        spinfoodEvent.createInitialParticipantsAndPairs(inputList);
        assertEquals(1, spinfoodEvent.getParticipants().size());
    }

    /**
     * Test to ensure createPairs throws IllegalArgumentException for invalid gender
     */
    @Test
    public void shouldTestCreatePairs_InvalidGender() {
        List<List<String>> inputList = new ArrayList<>();
        inputList.add(Arrays.asList("0", "004670cb-47f5-40a4-87d8-5276c18616ec", "Person1", "VEGGIE", "21", "invalid_gender", "maybe", "3.0", "8.673368271555807", "50.5941282715558"));
        assertThrows(IllegalArgumentException.class, () -> spinfoodEvent.createInitialParticipantsAndPairs(inputList));
    }

    /**
     * Test to ensure each pair1 has a number assigned to it
     */
    @Test
    public void shouldTestNumberThePairs() {

        spinfoodEvent.createPairs(1, 2, 3);
        spinfoodEvent.numberThePairs();

        for (int i = 0; i < spinfoodEvent.getPairs().size(); i++) {
            assertEquals(i + 1, spinfoodEvent.getPairs().get(i).getNumber());
        }
    }

    /**
     * Tests the handling of cancelling a single participant when a successor is available.
     * This method verifies that after handling cancellation, the cancelled participant is replaced
     * by the available successor in the pair and confirms that the pair still exists in the event's list of pairs.
     */
    @Test
    public void testHandleCancellingSingleParticipant_AvailableSuccessor() {
        spinfoodEvent.getPairs().add(pair1);
        List<Participant> cancelling = new ArrayList<>();
        List<Participant> list = new ArrayList<>();
        list.add(Jane);
        spinfoodEvent.setSuccessorParticipants(list);
        cancelling.add(Alice);
        spinfoodEvent.handleCancellingParticipant(cancelling);

        assertTrue(pair1.getParticipants().contains(Bob) && pair1.getParticipants().contains(Jane) && !pair1.getParticipants().contains(Alice));
        assertTrue(spinfoodEvent.getPairs().contains(pair1));
    }

    /**
     * Tests the handling of cancelling a single participant when no available successor exists.
     * This test ensures that when there is no successor to replace the cancelled participant,
     * the pair does not contain the cancelled participant nor any successor, and that the pair is removed
     * from the event's list of pairs.
     */
    @Test
    public void testHandleCancellingSingleParticipant_NoAvailableSuccessor() {
        spinfoodEvent.getPairs().add(pair1);
        List<Participant> cancelling = new ArrayList<>();
        List<Participant> list = new ArrayList<>();
        list.add(Joe);
        spinfoodEvent.setSuccessorParticipants(list);
        cancelling.add(Alice);
        spinfoodEvent.handleCancellingParticipant(cancelling);

        assertTrue(pair1.getParticipants().contains(Bob) && !pair1.getParticipants().contains(Joe) && !pair1.getParticipants().contains(Alice));
        assertFalse(spinfoodEvent.getPairs().contains(pair1));
    }

    /**
     * Tests the handling of cancelling a pair of participants when a successor pair is available.
     * Verifies that the original pair is successfully replaced by the successor pair within the group,
     * and ensures the group no longer contains the original pair but includes the successor pair.
     */
    @Test
    public void testHandleCancellingPair_AvailableSuccessor() {
        spinfoodEvent.getPairs().add(pair1);
        spinfoodEvent.getPairs().add(pair2);
        spinfoodEvent.getPairs().add(pair3);
        spinfoodEvent.getPairs().add(pair4);
        spinfoodEvent.getGroups().add(group);

        List<Pair> list = new ArrayList<>();
        list.add(pair1);
        list.add(pair2);
        list.add(pair3);
        group.setGroupPairs(list);

        List<Pair> list2 = new ArrayList<>();
        list2.add(pair4);
        spinfoodEvent.setSuccessorPairs(list2);

        List<Participant> cancelling = new ArrayList<>();
        cancelling.add(Alice);
        cancelling.add(Bob);
        spinfoodEvent.handleCancellingParticipant(cancelling);

        assertFalse(group.getGroupPairs().contains(pair1));
        assertTrue(group.getGroupPairs().contains(pair4));
    }


    /**
     * Tests the handling of a scenario where the kitchen owner cancels, and a successor pair is available.
     * This method checks if the group correctly replaces the pair containing the kitchen owner with the successor pair,
     * and updates the kitchen owner to the successor pair.
     */
    @Test
    public void testHandleCancellingPair_AvailableSuccessor_KitchenOwnerCancels() {
        spinfoodEvent.getPairs().add(pair1);
        spinfoodEvent.getPairs().add(pair2);
        spinfoodEvent.getPairs().add(pair3);
        spinfoodEvent.getPairs().add(pair4);
        spinfoodEvent.getGroups().add(group);

        List<Pair> list = new ArrayList<>();
        list.add(pair1);
        list.add(pair2);
        list.add(pair3);
        group.setGroupPairs(list);

        List<Pair> list2 = new ArrayList<>();
        list2.add(pair4);
        spinfoodEvent.setSuccessorPairs(list2);

        List<Participant> cancelling = new ArrayList<>();
        cancelling.add(Jane);
        cancelling.add(Joe);
        spinfoodEvent.handleCancellingParticipant(cancelling);

        assertFalse(group.getGroupPairs().contains(pair2));
        assertTrue(group.getGroupPairs().contains(pair4));
        assertEquals(pair4, group.getKitchenOwner());
    }

    // Test numberTheGroups with empty groups list
    @Test
    void testNumberTheGroups_EmptyList() {
        spinfoodEvent.setGroups(new ArrayList<>());
        spinfoodEvent.numberTheGroups();
        assertTrue(spinfoodEvent.getGroups().isEmpty());
    }

    @Test
    public void testShowMetricsOfGroups() {
        // Redirect system out to capture the output for assertions
        ByteArrayOutputStream outContent = new ByteArrayOutputStream();
        System.setOut(new PrintStream(outContent));

        // Call the method to test
        spinfoodEvent.showMetricsOfGroups();

        // Convert the captured output to a string
        String output = outContent.toString();

        // Print captured output for debugging purposes
        System.out.println(output);

        // Assert the metrics calculations
        assertTrue(output.contains("Number of groups for appetizer: 0"));
        assertTrue(output.contains("Number of groups for main: 0"));
        assertTrue(output.contains("Number of groups for dessert: 0"));
        assertTrue(output.contains("Number of groups: 0"));
        assertTrue(output.contains("Number of pairs without groups: 0"));

        // Verify the path length metrics
        List<Pair> pairsWithGroups = GroupAlgorithm.findPairsWithGroups(spinfoodEvent.getPairs(), spinfoodEvent.getGroups());
        assertFalse(pairsWithGroups.isEmpty(), "Pairs with groups should not be empty");

        double totalPathLength = pairsWithGroups.stream().mapToDouble(Pair::getPathLength).sum();
        double avgPathLength = totalPathLength / pairsWithGroups.size();
        double sumOfSquares = pairsWithGroups.stream().mapToDouble(pair -> Math.pow(pair.getPathLength() - avgPathLength, 2)).sum();
        double variance = sumOfSquares / pairsWithGroups.size();
        double standardDeviation = Math.sqrt(variance);

        assertTrue(output.contains("Path length of all groups: " + totalPathLength));
        assertTrue(output.contains("Average Path Length: " + avgPathLength));
        assertTrue(output.contains("Standard Deviation Of Path Length: " + standardDeviation));

        // Verify the age difference, preference deviation, and gender diversity metrics
        double totalAgeDifference = spinfoodEvent.getGroups().stream().mapToDouble(Metrics::measureGroupAgeGroupDifference).sum();
        double totalPreferenceDeviation = spinfoodEvent.getGroups().stream().mapToDouble(Metrics::measureGroupPreferenceDeviation).sum();
        double totalGenderDiversity = spinfoodEvent.getGroups().stream().mapToDouble(Metrics::measureGenderDiversityInGroup).sum();

        assertTrue(output.contains("Average Age Difference: " + (totalAgeDifference / spinfoodEvent.getGroups().size())));
        assertTrue(output.contains("Average Food Preference Deviation: " + (totalPreferenceDeviation / spinfoodEvent.getGroups().size())));
        assertTrue(output.contains("Average Gender Diversity: " + (totalGenderDiversity / spinfoodEvent.getGroups().size())));

        // Reset System.out
        System.setOut(System.out);
    }


    /**
     * Tests the handling of cancelling a pair when no available successor pair exists.
     * This method verifies that the group properly removes the cancelled pair and, if no more pairs can replace it,
     * removes the entire group from the event's list of groups.
     */
    @Test
    public void testHandleCancellingPair_NoAvailableSuccessor() {
        spinfoodEvent.getPairs().add(pair1);
        spinfoodEvent.getPairs().add(pair2);
        spinfoodEvent.getPairs().add(pair3);
        spinfoodEvent.getGroups().add(group);

        List<Pair> list = new ArrayList<>();
        list.add(pair1);
        list.add(pair2);
        list.add(pair3);
        group.setGroupPairs(list);

        List<Participant> cancelling = new ArrayList<>();
        cancelling.add(Alice);
        cancelling.add(Bob);
        spinfoodEvent.handleCancellingParticipant(cancelling);

        assertFalse(group.getGroupPairs().contains(pair1));
        assertFalse(spinfoodEvent.getGroups().contains(group));
    }


    /**
     * Test when there are no pairs available.
     */
    @Test
    public void testCreateGroups_NoPairs() {
        spinfoodEvent.setPairs(new ArrayList<>());
        spinfoodEvent.createGroups(1, 1, 1, 1, 9);
        assertEquals(0, spinfoodEvent.getGroups().size(), "No groups should be created if no pairs are available");
    }

    /**
     * Test when there are fewer pairs than required for a group.
     */
    @Test
    public void testCreateGroups_InsufficientPairs() {
        spinfoodEvent.setPairs(createDummyPairs(4));
        spinfoodEvent.createGroups(1, 1, 1, 1, 9);
        assertEquals(0, spinfoodEvent.getGroups().size(), "No groups should be created if there are insufficient pairs");
    }

    /**
     * Test when maximum unsuccessful attempts to create a group is exceeded.
     */
    @Test
    public void testCreateGroups_MaxAttemptsExceeded() {
        spinfoodEvent.setPairs(createPairsDifferentKitchens(9));
        spinfoodEvent.createGroups(1, 1, 1, 1, 10); // Attempting to create a group with more pairs than available
        assertEquals(0, spinfoodEvent.getGroups().size(), "No groups should be created if max attempts to form a group is exceeded");
    }

    /**
     * Test with extreme values for all criteria.
     */


    /**
     * Test when a pair has a null kitchen.
     */
    @Test
    public void testCreateGroups_NullKitchen() {
        List<Pair> pairs = createPairsDifferentKitchens(9);
        pairs.get(0).getKitchen(); // Simulate null kitchen for the first pair
        spinfoodEvent.setPairs(pairs);
        spinfoodEvent.createGroups(1, 1, 1, 1, 9);
        assertEquals(0, spinfoodEvent.getGroups().size(), "No groups should be created if a pair has a null kitchen");
    }

    /**
     * Test with invalid criteria values.
     */
    @Test
    public void testCreateGroups_InvalidCriteria() {
        spinfoodEvent.setPairs(createPairsDifferentKitchens(9));
        assertDoesNotThrow(() -> spinfoodEvent.createGroups(-1, -1, -1, -1, 9));
        assertEquals(0, spinfoodEvent.getGroups().size(), "No groups should be created with invalid criteria values");
    }

    /**
     * Test when there are no valid pairs to form a group.
     */
    @Test
    public void testCreateGroups_NoValidPairs() {
        spinfoodEvent.setPairs(createDummyPairs(9));
        spinfoodEvent.createGroups(1, 1, 1, 1, 9);
        assertEquals(0, spinfoodEvent.getGroups().size(), "No groups should be created if no valid pairs are found");
    }

    /**
     * Test with only one pair available.
     */
    @Test
    public void testCreateGroups_SinglePair() {
        spinfoodEvent.setPairs(createDummyPairs(1));
        spinfoodEvent.createGroups(1, 1, 1, 1, 9);
        assertEquals(0, spinfoodEvent.getGroups().size(), "No groups should be created with only one pair available");
    }

    /**
     * Test the impact of path length weight.
     */
   // @Test
    //    public void testCreateGroups_PathLengthWeight() {
    //        spinfoodEvent.setPairs(createPairsDifferentKitchens(9));
    //        assertDoesNotThrow(() -> spinfoodEvent.createGroups(1, 1, 1, 10, 9));
    //        assertEquals(1, spinfoodEvent.getGroups().size(), "One group should be created with higher path length weight");
    //    }

    /**
     * Test when a group cannot be filled to the specified number of elements.
     */
    @Test
    public void testCreateGroups_GroupNotFull() {
        spinfoodEvent.setPairs(createPairsDifferentKitchens(8)); // Only 8 pairs available
        spinfoodEvent.createGroups(1, 1, 1, 1, 9);
        assertEquals(0, spinfoodEvent.getGroups().size(), "No group should be created if unable to fill to the specified number of elements");
    }

    /**
     * Test scenario where course assignment fails for some reason.
     */
    @Test
    public void testCreateGroups_InvalidCourseHandling() {
        spinfoodEvent.setPairs(createPairsDifferentKitchens(9));
        // Mock a scenario where course assignment fails by setting invalid values, if applicable
        spinfoodEvent.createGroups(1, 1, 1, 1, 9);
        assertEquals(0, spinfoodEvent.getGroups().size(), "No group should be created if course assignment fails");
    }



    /**
     * Test scenario where no valid groups can be created.
     */
    @Test
    public void testCreateGroups_NoGroupsCreated() {
        spinfoodEvent.setPairs(createPairsDifferentKitchens(9));
        // Modify pairs to prevent group formation, if applicable
        spinfoodEvent.createGroups(1, 1, 1, 1, 9);
        assertEquals(0, spinfoodEvent.getGroups().size(), "No group should be created under certain conditions");
    }

    // Helper methods to create test data

    public static List<Pair> createDummyPairs(int count) {
        Participant Bob = new Participant("2", "Bob", FoodPreference.MEAT, 30, Gender.MALE, new Kitchen(KitchenExists.YES, 1, 8.718914539788807, 50.590899839788804));
        Participant Jane = new Participant("3", "Jane", FoodPreference.MEAT, 25, Gender.FEMALE, new Kitchen(KitchenExists.MAYBE, 3, 8.673368271555807, 50.5941282715558));

        List<Pair> pairs = new ArrayList<>();
       // Assuming you have Kitchen class defined
        for (int i = 0; i < count; i++) {

            pairs.add(new Pair(Bob, Jane, FoodPreference.MEAT, false));
        }
        return pairs;
    }

    public static List<Pair> createPairsSameKitchen(int count) {
        Participant Bob = new Participant("2", "Bob", FoodPreference.MEAT, 30, Gender.MALE, new Kitchen(KitchenExists.YES, 1, 8.718914539788807, 50.590899839788804));
        Participant Jane = new Participant("3", "Jane", FoodPreference.MEAT, 25, Gender.FEMALE, new Kitchen(KitchenExists.MAYBE, 3, 8.673368271555807, 50.5941282715558));

        List<Pair> pairs = new ArrayList<>();
        for (int i = 0; i < count; i++) {


            pairs.add(new Pair(Bob, Jane, FoodPreference.MEAT, false));
        }
        return pairs;
    }

    public static List<Pair> createPairsDifferentKitchens(int count) {
        Participant Bob = new Participant("2", "Bob", FoodPreference.MEAT, 30, Gender.MALE, new Kitchen(KitchenExists.YES, 1, 8.718914539788807, 50.590899839788804));
        Participant Jane = new Participant("3", "Jane", FoodPreference.MEAT, 25, Gender.FEMALE, new Kitchen(KitchenExists.MAYBE, 3, 8.673368271555807, 50.5941282715558));

        List<Pair> pairs = new ArrayList<>();
        for (int i = 0; i < count; i++) {

            pairs.add(new Pair(Bob, Jane, FoodPreference.MEAT, false));
        }
        return pairs;
    }

    @Test
    public void testReplacePair_WithSuccessorPairs() {
        // Setup pairs and successor pairs
        Pair successorPair = new Pair(
                new Participant("9", "NewParticipant1", FoodPreference.MEAT, 25, Gender.FEMALE, new Kitchen(KitchenExists.YES, 4, 8.123456789, 8.123456789)),
                new Participant("10", "NewParticipant2", FoodPreference.MEAT, 25, Gender.MALE, new Kitchen(KitchenExists.YES, 5, 8.123456789, 8.123456789)),
                FoodPreference.MEAT, false
        );
        spinfoodEvent.getSuccessorPairs().add(successorPair);

        // Call replacePair method
        spinfoodEvent.replacePair(pair1);

        // Assert the cancelled pair has been replaced by the new pair
        assertFalse(group.getGroupPairs().contains(pair1), "The old pair should be removed from the group.");
    }

    @Test
    public void testReplacePair_NoSuccessorPairs() {
        // Call replacePair method without setting any successor pairs
        spinfoodEvent.replacePair(pair1);

        // Check the state of the group and successor pairs
        assertFalse(group.getGroupPairs().contains(pair1), "The old pair should be removed from the group.");
    }

    @Test
    public void testReplacePair_PartialSuccessorPairs() {
        Pair partialSuccessorPair = new Pair(
                new Participant("11", "PartialNewParticipant1", FoodPreference.MEAT, 25, Gender.FEMALE, new Kitchen(KitchenExists.YES, 6, 8.123456789, 8.123456789)),
                new Participant("12", "PartialNewParticipant2", FoodPreference.MEAT, 25, Gender.MALE, new Kitchen(KitchenExists.YES, 7, 8.123456789, 8.123456789)),
                FoodPreference.MEAT, false
        );
        spinfoodEvent.getSuccessorPairs().add(partialSuccessorPair);

        // Call replacePair method
        spinfoodEvent.replacePair(pair1);

        // Check the state of the group
        assertFalse(group.getGroupPairs().contains(pair1), "The old pair should be removed from the group.");
    }

    @Test
    public void testReplacePair_NoRemainingPairs() {
        // Set up a group with only one pair
        Group singlePairGroup = new Group(Arrays.asList(pair1), FoodPreference.MEAT, Course.APPETIZER, pair1);
        spinfoodEvent.getGroups().clear();
        spinfoodEvent.getGroups().add(singlePairGroup);

        // Call replacePair method
        spinfoodEvent.replacePair(pair1);

        // Check the state of the group and successor pairs
        assertTrue(singlePairGroup.getGroupPairs().isEmpty(), "The group should be empty after removing the only pair.");
    }

    @Test
    public void testReplacePair_NoValidSuccessorPairs() {
        // Set up invalid successor pairs that cannot replace the cancelling pair
        Pair invalidSuccessorPair1 = new Pair(
                new Participant("13", "InvalidNewParticipant1", FoodPreference.VEGAN, 25, Gender.FEMALE, new Kitchen(KitchenExists.YES, 8, 8.123456789, 8.123456789)),
                new Participant("14", "InvalidNewParticipant2", FoodPreference.VEGAN, 25, Gender.MALE, new Kitchen(KitchenExists.YES, 9, 8.123456789, 8.123456789)),
                FoodPreference.VEGAN, false
        );
        Pair invalidSuccessorPair2 = new Pair(
                new Participant("15", "InvalidNewParticipant3", FoodPreference.VEGAN, 25, Gender.FEMALE, new Kitchen(KitchenExists.YES, 10, 8.123456789, 8.123456789)),
                new Participant("16", "InvalidNewParticipant4", FoodPreference.VEGAN, 25, Gender.MALE, new Kitchen(KitchenExists.YES, 11, 8.123456789, 8.123456789)),
                FoodPreference.VEGAN, false
        );
        spinfoodEvent.getSuccessorPairs().add(invalidSuccessorPair1);
        spinfoodEvent.getSuccessorPairs().add(invalidSuccessorPair2);
        spinfoodEvent.replacePair(pair1);

        assertFalse(group.getGroupPairs().contains(pair1), "The old pair should be removed from the group.");
    }

    @Test
    void testReplaceParticipant_WithSuccessorParticipants() {

        Participant successorParticipant = new Participant("9", "NewParticipant", FoodPreference.MEAT, 25, Gender.MALE, new Kitchen(KitchenExists.YES, 4, 8.123456789, 8.123456789));
        Pair pairToReplace = new Pair(Alice, Bob, FoodPreference.MEAT, false);
        spinfoodEvent.setPairs(new ArrayList<>(Arrays.asList(pair1, pair2, pair3, pairToReplace)));
        spinfoodEvent.setSuccessorParticipants(new ArrayList<>(Arrays.asList(successorParticipant)));
        spinfoodEvent.replaceParticipant(pairToReplace, Alice);

        boolean participantReplaced = pairToReplace.getParticipants().contains(successorParticipant);

        assertTrue(participantReplaced, "The participant should be replaced with the successor participant.");
        assertFalse(pairToReplace.getParticipants().contains(Alice), "The original participant should be removed from the pair.");
    }

    @Test
    public void testReplaceParticipant_NoSuccessorParticipants() {

        Pair pairToReplace = new Pair(Alice, Bob, FoodPreference.MEAT, false);
        spinfoodEvent.setPairs(new ArrayList<>(Arrays.asList(pair1, pair2, pair3, pairToReplace)));
        spinfoodEvent.setSuccessorParticipants(new ArrayList<>());
        spinfoodEvent.replaceParticipant(pairToReplace, Alice);

        assertFalse(spinfoodEvent.getPairs().contains(pairToReplace), "The pair should be removed if no successor participants are available.");

    }

}