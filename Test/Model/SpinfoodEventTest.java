package Model;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.*;

import static org.junit.jupiter.api.Assertions.*;

public class SpinfoodEventTest {
    GroupAlgorithm groupAlgorithm = new GroupAlgorithm();
    private SpinfoodEvent spinfoodEvent;
    private Participant Alice, Bob, Jane, Joe, Zuhal, Numan, Dilek, Ali, Ziyan, Zoe, Eman;
    private Pair pair1, pair2, pair3, pair4, pair5, pair6, pair7, pair8, pair9, pair10;
    private Group group1, group2;
    List<Pair> pairs = new ArrayList<>();
    List<Group> groups = new ArrayList<>();
    private Map<Pair, Course> pairCourseMap;
    private Map<Pair, Course> courseAssignments;
    private Location partyLocation;
    private List<Pair> validCandidates, cluster, availablePairs, eventPairs;
    private List<Group> eventGroups;
    private int foodPreference, ageDifference, genderDiversity, pathLength, numberOfElements;


    @BeforeEach
    public void setUp() {
        spinfoodEvent = new SpinfoodEvent(new Location(0.0, 0.0));
        Alice = new Participant("1", "Alice", FoodPreference.MEAT, 20, Gender.FEMALE, new Kitchen(KitchenExists.MAYBE, 3, 8.673368271555807, 50.5941282715558));
        Bob = new Participant("2", "Bob", FoodPreference.MEAT, 20, Gender.MALE, new Kitchen(KitchenExists.YES, 1, 8.718914539788807, 50.590899839788804));
        Jane = new Participant("3", "Jane", FoodPreference.MEAT, 25, Gender.FEMALE, new Kitchen(KitchenExists.MAYBE, 3, 8.673368271555807, 50.5941282715558));
        Joe = new Participant("4", "Joe", FoodPreference.VEGAN, 25, Gender.MALE, new Kitchen(KitchenExists.MAYBE, 3, 8.673368271555808, 50.5941282715559));
        Zuhal = new Participant("5", "Zuhal", FoodPreference.MEAT, 30, Gender.FEMALE, new Kitchen(KitchenExists.MAYBE, 3, 8.673368271555831, 50.5941282715531));
        Numan = new Participant("6", "Numan", FoodPreference.MEAT, 30, Gender.MALE, new Kitchen(KitchenExists.MAYBE, 3, 8.673368271555862, 50.5941282715562));
        Dilek = new Participant("7", "Dilek", FoodPreference.MEAT, 35, Gender.FEMALE, new Kitchen(KitchenExists.MAYBE, 3, 8.123456789, 8.123456789));
        Ali = new Participant("8", "Ali", FoodPreference.MEAT, 35, Gender.MALE, new Kitchen(KitchenExists.MAYBE, 3, 8.123456780, 8.123456780));
        Ziyan = new Participant("9", "Ziyan", FoodPreference.MEAT, 35, Gender.FEMALE, new Kitchen(KitchenExists.MAYBE, 3, 1.23456, 1.23456));
        Zoe = new Participant("10", "Zoe", FoodPreference.MEAT, 35, Gender.FEMALE, new Kitchen(KitchenExists.MAYBE, 3, 6.54321, 6.54321));
        Eman = new Participant("11", "Eman", FoodPreference.MEAT, 35, Gender.FEMALE, new Kitchen(KitchenExists.MAYBE, 3, 5.5, 5.5));


        pair1 = new Pair(Alice, Bob, FoodPreference.MEAT, false);
        pair2 = new Pair(Jane, Joe, FoodPreference.VEGAN, false);
        pair3 = new Pair(Numan, Zuhal, FoodPreference.MEAT, false);
        pair4 = new Pair(Dilek, Ali, FoodPreference.MEAT, false);
        pair5 = new Pair(Bob, Joe, FoodPreference.MEAT, false);
        pair6 = new Pair(Joe, Bob, FoodPreference.MEAT, false);
        pair7 = new Pair(Eman, Ziyan, FoodPreference.MEAT, false);
        pair8 = new Pair(Zuhal, Eman, FoodPreference.MEAT, false);
        pair9 = new Pair(Ziyan, Zuhal, FoodPreference.MEAT, false);
        pair10 = new Pair(Zoe, Eman, FoodPreference.MEAT, false);

        group1 = new Group(Arrays.asList(pair1, pair2, pair3), FoodPreference.MEAT, Course.APPETIZER, pair2);
        group2 = new Group(Arrays.asList(pair1, pair2, pair4), FoodPreference.MEAT, Course.APPETIZER, pair4);

        group1.setGroupPairs(Arrays.asList(pair1, pair2, pair3));
        group2.setGroupPairs(Arrays.asList(pair1, pair2, pair4));

        pairs = spinfoodEvent.getPairs();
        groups = spinfoodEvent.getGroups();

        pairCourseMap = new HashMap<>();

        partyLocation = new Location(0.0, 0.0);

        validCandidates = new ArrayList<>();
        cluster = new ArrayList<>();
        availablePairs = new ArrayList<>();
        eventPairs = new ArrayList<>();
        eventPairs.addAll(Arrays.asList(pair1,pair2,pair3,pair4,pair5,pair6,pair7,pair8,pair9,pair10));
        eventGroups = new ArrayList<>();
        eventGroups.addAll(Arrays.asList(group1, group2));

        foodPreference = 5;
        ageDifference = 1;
        genderDiversity = 2;
        pathLength = 3;
        numberOfElements = 4;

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
     * Test numbering pairs when the list of pairs is empty.
     * Ensures that the method can handle an empty list without errors.
     */
    @Test
    public void testNumberThePairs_emptyList() {
        spinfoodEvent.setPairs(Collections.emptyList());
        spinfoodEvent.numberThePairs();
        assertEquals(0, spinfoodEvent.getPairs().size(), "The list should be empty.");
    }

    /**
     * Test numbering pairs when the list of pairs contains multiple elements.
     * Ensures that each pair is assigned a unique number starting from 1.
     */
    @Test
    public void testNumberThePairs_multiplePairs() {
        spinfoodEvent.setPairs(Arrays.asList(pair1, pair2, pair3, pair4));
        spinfoodEvent.numberThePairs();

        assertEquals(1, pair1.getNumber(), "First pair should be numbered 1.");
        assertEquals(2, pair2.getNumber(), "Second pair should be numbered 2.");
        assertEquals(3, pair3.getNumber(), "Third pair should be numbered 3.");
        assertEquals(4, pair4.getNumber(), "Fourth pair should be numbered 4.");
    }

    /**
     * Test numbering pairs when the list of pairs contains a single element.
     * Ensures that the single pair is assigned the number 1.
     */
    @Test
    public void testNumberThePairs_singlePair() {
        spinfoodEvent.setPairs(Collections.singletonList(pair1));
        spinfoodEvent.numberThePairs();

        assertEquals(1, pair1.getNumber(), "The single pair should be numbered 1.");
    }

    /**
     * Test numberTheGroups with an empty groups list.
     */
    @Test
    public void testNumberTheGroups_EmptyList() {
        spinfoodEvent.numberTheGroups();
        assertEquals(0, spinfoodEvent.getGroups().size(), "The groups list should be empty.");
    }

    /**
     * Test numberTheGroups with a non-empty groups list.
     */
    @Test
    public void testNumberTheGroups_NonEmptyList() {
        spinfoodEvent.setGroups(Arrays.asList(group1, group2));
        spinfoodEvent.numberTheGroups();
        assertEquals(1, group1.getNumber(), "The first group's number should be 1.");
        assertEquals(2, group2.getNumber(), "The second group's number should be 2.");
    }

    /**
     * Test method for {@link SpinfoodEvent#createGroups(int, int, int, int, int)}.
     * This test covers the case where groups are successfully created.
     */
    @Test
    public void testCreateGroups_Successful() {
        spinfoodEvent.setPairs(eventPairs);
        spinfoodEvent.createGroups(1, 2, 3, 4, 5);

        List<Group> groups = spinfoodEvent.getGroups();
        assertTrue(groups.size() >= 1); // Ensure new groups are created
    }

    /**
     * Test method for {@link SpinfoodEvent#createGroups(int, int, int, int, int)}.
     * This test covers the case where there are no available pairs to cook, therefore no groups can be created.
     */
    @Test
    public void testCreateGroups_Unsuccessful() {
        spinfoodEvent.setPairs(eventPairs);
        for(Pair p : eventPairs)
            p.setHasCooked(true);
        spinfoodEvent.createGroups(1, 2, 3, 4, 5);

        List<Group> groups = spinfoodEvent.getGroups();
        assertEquals(0, groups.size());
    }

    /**
     * Test method for {@link SpinfoodEvent#createGroups(int, int, int, int, int)}.
     * This test covers the case where available pairs are less than required.
     */
    @Test
    public void testCreateGroups_NotEnoughPairs() {
        spinfoodEvent.setPairs(Arrays.asList(pair1,pair2));
        spinfoodEvent.createGroups(2, 2, 2, 2, 6);

        // Test should ensure that no new groups are created due to insufficient pairs.
        List<Group> groups = spinfoodEvent.getGroups();
        assertEquals(0, groups.size());
    }

    /**
     * Test method for {@link SpinfoodEvent#createGroups(int, int, int, int, int)}.
     * This test covers the case where groups are created with different preference and age.
     */
    @Test
    public void testCreateGroups_DifferentPreferenceAndAge() {
        spinfoodEvent.setPairs(eventPairs);
        spinfoodEvent.createGroups(4, 3, 2, 1, 5);

        List<Group> groups = spinfoodEvent.getGroups();
        assertTrue(groups.size() >= 1); // Ensure new groups are created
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
        pair2.setFoodPreference(FoodPreference.MEAT);
        spinfoodEvent.getPairs().add(pair1);
        spinfoodEvent.getPairs().add(pair2);
        spinfoodEvent.getPairs().add(pair3);
        spinfoodEvent.getPairs().add(pair4);
        spinfoodEvent.getGroups().add(group1);

        List<Pair> list = new ArrayList<>();
        list.add(pair1);
        list.add(pair2);
        list.add(pair3);
        group1.setGroupPairs(list);

        List<Pair> list2 = new ArrayList<>();
        list2.add(pair4);
        spinfoodEvent.setSuccessorPairs(list2);

        List<Participant> cancelling = new ArrayList<>();
        cancelling.add(Alice);
        cancelling.add(Bob);
        spinfoodEvent.handleCancellingParticipant(cancelling);

        assertFalse(group1.getGroupPairs().contains(pair1));
        assertTrue(group1.getGroupPairs().contains(pair4));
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
        spinfoodEvent.getGroups().add(group1);

        List<Pair> list = new ArrayList<>();
        list.add(pair1);
        list.add(pair2);
        list.add(pair3);
        group1.setGroupPairs(list);

        List<Pair> list2 = new ArrayList<>();
        list2.add(pair4);
        spinfoodEvent.setSuccessorPairs(list2);

        List<Participant> cancelling = new ArrayList<>();
        cancelling.add(Jane);
        cancelling.add(Joe);
        spinfoodEvent.handleCancellingParticipant(cancelling);

        assertFalse(group1.getGroupPairs().contains(pair2));
        assertTrue(group1.getGroupPairs().contains(pair4));
        assertEquals(pair4, group1.getKitchenOwner());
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
        spinfoodEvent.getGroups().add(group1);

        List<Pair> list = new ArrayList<>();
        list.add(pair1);
        list.add(pair2);
        list.add(pair3);
        group1.setGroupPairs(list);

        List<Participant> cancelling = new ArrayList<>();
        cancelling.add(Alice);
        cancelling.add(Bob);
        spinfoodEvent.handleCancellingParticipant(cancelling);

        assertFalse(group1.getGroupPairs().contains(pair1));
        assertFalse(spinfoodEvent.getGroups().contains(group1));
    }
}