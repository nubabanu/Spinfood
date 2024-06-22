package Model;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class SpinfoodEventTest {

    private SpinfoodEvent spinfoodEvent;
    private Pair pair1, pair2, pair3;

    @BeforeEach
    public void setUp() {
        spinfoodEvent = new SpinfoodEvent(new Location(0.0, 0.0));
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
     * Test to ensure pairs are created based on age difference priority
     */
    @Test
    public void shouldTestCreatePairs_AgeDifferencePriority() {
        SpinfoodEvent event = new SpinfoodEvent(new Location(0.0, 0.0));
        List<List<String>> inputList = new ArrayList<>();
        inputList.add(Arrays.asList("0", "004670cb-47f5-40a4-87d8-5276c18616ec", "Person1", "VEGGIE", "21", "male", "maybe", "3.0", "8.673368271555807", "50.5941282715558"));
        inputList.add(Arrays.asList("1", "01a099db-22e1-4fc3-bbf5-db738bc2c10b", "Person2", "VEGGIE", "26", "male", "yes", "1.0", "8.718914539788807", "50.590899839788804"));
        event.createInitialParticipantsAndPairs(inputList);

        event.createPairs(2, 1, 3);

        assertEquals(1, event.getPairs().size());
    }

    /**
     * Test to ensure pairs are created based on gender diversity priority.
     */
    @Test
    public void shouldTestCreatePairs_GenderDiversityPriority() {
        SpinfoodEvent event = new SpinfoodEvent(new Location(0.0, 0.0));
        List<List<String>> inputList = new ArrayList<>();
        inputList.add(Arrays.asList("0", "004670cb-47f5-40a4-87d8-5276c18616ec", "Person1", "VEGGIE", "21", "male", "maybe", "3.0", "8.673368271555807", "50.5941282715558"));
        inputList.add(Arrays.asList("1", "01a099db-22e1-4fc3-bbf5-db738bc2c10b", "Person2", "VEGGIE", "26", "female", "yes", "1.0", "8.718914539788807", "50.590899839788804"));
        event.createInitialParticipantsAndPairs(inputList);

        event.createPairs(3, 2, 1);

        assertEquals(1, event.getPairs().size());
    }

    /**
     * Test to ensure no pairs are created when conditions do not match.
     */
    @Test
    public void shouldTestCreatePairs_NoPairsCreated() {
        SpinfoodEvent event = new SpinfoodEvent(new Location(0.0, 0.0));
        List<List<String>> inputList = new ArrayList<>();
        inputList.add(Arrays.asList("0", "004670cb-47f5-40a4-87d8-5276c18616ec", "Person1", "VEGGIE", "21", "male", "maybe", "3.0", "8.673368271555807", "50.5941282715558"));
        event.createInitialParticipantsAndPairs(inputList);

        event.createPairs(1, 2, 3);

        assertEquals(0, event.getPairs().size());
    }

    /**
     * Test to ensure pairs are created based on food preference priority.
     */
    @Test
    public void shouldTestCreatePairs_FoodPreferencePriority() {
        SpinfoodEvent event = new SpinfoodEvent(new Location(0.0, 0.0));
        List<List<String>> inputList = new ArrayList<>();
        inputList.add(Arrays.asList("0", "004670cb-47f5-40a4-87d8-5276c18616ec", "Person1", "VEGGIE", "21", "male", "maybe", "3.0", "8.673368271555807", "50.5941282715558"));
        inputList.add(Arrays.asList("1", "01a099db-22e1-4fc3-bbf5-db738bc2c10b", "Person2", "VEGGIE", "26", "male", "yes", "1.0", "8.718914539788807", "50.590899839788804"));
        event.createInitialParticipantsAndPairs(inputList);

        event.createPairs(3, 1, 2);

        assertEquals(1, event.getPairs().size());
    }

    /**
     * Test to ensure no pairs are created when kitchen match condition is not met.
     */
    @Test
    public void shouldTestCreatePairs_NoKitchenMatch() {
        SpinfoodEvent event = new SpinfoodEvent(new Location(0.0, 0.0));
        List<List<String>> inputList = new ArrayList<>();
        inputList.add(Arrays.asList("0", "004670cb-47f5-40a4-87d8-5276c18616ec", "Person1", "VEGGIE", "21", "male", "no", "3.0", "8.673368271555807", "50.5941282715558"));
        inputList.add(Arrays.asList("1", "01a099db-22e1-4fc3-bbf5-db738bc2c10b", "Person2", "VEGGIE", "26", "female", "no", "1.0", "8.718914539788807", "50.590899839788804"));
        event.createInitialParticipantsAndPairs(inputList);

        event.createPairs(1, 2, 3);

        assertEquals(0, event.getPairs().size());
    }

    /**
     * Test to ensure no pairs are created when participants have different food preferences.
     */
    @Test
    public void shouldTestCreatePairs_DifferentFoodPreferences() {
        SpinfoodEvent event = new SpinfoodEvent(new Location(0.0, 0.0));
        List<List<String>> inputList = new ArrayList<>();
        inputList.add(Arrays.asList("0", "004670cb-47f5-40a4-87d8-5276c18616ec", "Person1", "VEGGIE", "21", "male", "maybe", "3.0", "8.673368271555807", "50.5941282715558"));
        inputList.add(Arrays.asList("1", "01a099db-22e1-4fc3-bbf5-db738bc2c10b", "Person2", "MEAT", "26", "female", "yes", "1.0", "8.718914539788807", "50.590899839788804"));
        event.createInitialParticipantsAndPairs(inputList);

        event.createPairs(1, 2, 3);

        assertEquals(0, event.getPairs().size());
    }

    /**
     * Test to ensure pairs are created when participants are in the same age group.
     */
    @Test
    public void shouldTestCreatePairs_SameAgeGroup() {
        SpinfoodEvent event = new SpinfoodEvent(new Location(0.0, 0.0));
        List<List<String>> inputList = new ArrayList<>();
        inputList.add(Arrays.asList("0", "004670cb-47f5-40a4-87d8-5276c18616ec", "Person1", "VEGGIE", "21", "male", "maybe", "3.0", "8.673368271555807", "50.5941282715558"));
        inputList.add(Arrays.asList("1", "01a099db-22e1-4fc3-bbf5-db738bc2c10b", "Person2", "VEGGIE", "21", "female", "yes", "1.0", "8.718914539788807", "50.590899839788804"));
        event.createInitialParticipantsAndPairs(inputList);

        event.createPairs(2, 1, 3);

        assertEquals(1, event.getPairs().size());
    }

    /**
     * Test to ensure no pairs are created when there are no participants.
     */
    @Test
    public void shouldTestCreatePairs_NoParticipants() {
        SpinfoodEvent event = new SpinfoodEvent(new Location(0.0, 0.0));
        event.createPairs(1, 2, 3);
        assertEquals(0, event.getPairs().size());
    }

    /**
     * Test to find participants without a partner.
     */
    @Test
    public void shouldTestFindParticipantsWithoutPartner() {
        List<List<String>> inputList = new ArrayList<>();
        inputList.add(Arrays.asList("0", "004670cb-47f5-40a4-87d8-5276c18616ec", "Person1", "VEGGIE", "21", "male", "maybe", "3.0", "8.673368271555807", "50.5941282715558"));
        inputList.add(Arrays.asList("1", "01a099db-22e1-4fc3-bbf5-db738bc2c10b", "Person2", "VEGGIE", "26", "female", "yes", "1.0", "8.718914539788807", "50.590899839788804"));
        spinfoodEvent.createInitialParticipantsAndPairs(inputList);

        List<Participant> participantsWithoutPartner = spinfoodEvent.findParticipantsWithoutPartner();

        assertNotNull(participantsWithoutPartner);
        assertEquals(2, participantsWithoutPartner.size());
    }

    /**
     * Test to find participants with a partner.
     */
    @Test
    public void shouldTestFindParticipantsWithPartner() {

        List<List<String>> inputList = new ArrayList<>();
        inputList.add(Arrays.asList("0", "004670cb-47f5-40a4-87d8-5276c18616ec", "Person1", "VEGGIE", "21", "male", "maybe", "3.0", "8.673368271555807", "50.5941282715558"));
        inputList.add(Arrays.asList("1", "01a099db-22e1-4fc3-bbf5-db738bc2c10b", "Person2", "VEGGIE", "26", "female", "yes", "1.0", "8.718914539788807", "50.590899839788804"));
        spinfoodEvent.createInitialParticipantsAndPairs(inputList);
        spinfoodEvent.createPairs(1, 2, 3);

        List<Participant> participantsWithPartner = spinfoodEvent.findParticipantsWithPartner();

        assertNotNull(participantsWithPartner);
        assertEquals(2, participantsWithPartner.size());
    }

    /**
     * Test to ensure pairs are created when participants have the same gender.
     */
    @Test
    public void shouldTestCreatePairs_SameGender() {
        SpinfoodEvent event = new SpinfoodEvent(new Location(0.0, 0.0));
        List<List<String>> inputList = new ArrayList<>();
        inputList.add(Arrays.asList("0", "004670cb-47f5-40a4-87d8-5276c18616ec", "Person1", "VEGGIE", "21", "male", "maybe", "3.0", "8.673368271555807", "50.5941282715558"));
        inputList.add(Arrays.asList("1", "01a099db-22e1-4fc3-bbf5-db738bc2c10b", "Person2", "VEGGIE", "26", "male", "yes", "1.0", "8.718914539788807", "50.590899839788804"));
        event.createInitialParticipantsAndPairs(inputList);

        event.createPairs(3, 2, 1);

        assertEquals(1, event.getPairs().size());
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
     * Test to ensure each pair has a number assigned to it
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
     * Test to ensure when foodPreference is given higher priority, pairs are created based on same food preference and
     * participants with different food preferences are not paired.
     */
    @Test
    public void shouldTestCreatePairs_FoodPreferencePriority2() {
        SpinfoodEvent event = new SpinfoodEvent(new Location(0.0, 0.0));
        List<List<String>> inputList = new ArrayList<>();
        inputList.add(Arrays.asList("0", "004670cb-47f5-40a4-87d8-5276c18616ec", "Person1", "MEAT", "26", "male", "yes", "3.0", "8.673368271555807", "50.5941282715558"));
        inputList.add(Arrays.asList("1", "01a099db-22e1-4fc3-bbf5-db738bc2c10b", "Person2", "MEAT", "29", "male", "no", "1.0", "8.718914539788807", "50.590899839788804"));
        inputList.add(Arrays.asList("2", "01a099db-22e1-4fc3-bbf5-db738bc2c10b", "Person3", "VEGAN", "26", "male", "no", "1.0", "8.718914539788807", "50.590899839788804"));
        event.createInitialParticipantsAndPairs(inputList);

        event.createPairs(1, 2, 3); // Food preference has higher priority

        assertEquals(1, event.getPairs().size());
        assertEquals("Person1", event.getPairs().get(0).getParticipant1().getName());
        assertEquals("Person2", event.getPairs().get(0).getParticipant2().getName());


        // Check that "Person1" and "Person3" are not paired
        boolean isPerson1AndPerson3Paired = event.getPairs().stream()
                .anyMatch(pair -> (pair.getParticipant1().getName().equals("Person1") && pair.getParticipant2().getName().equals("Person3"))
                        || (pair.getParticipant1().getName().equals("Person3") && pair.getParticipant2().getName().equals("Person1")));

        assertFalse(isPerson1AndPerson3Paired, "Person1 and Person3 should not be paired");

    }

    /**
     * Test to ensure when age difference is given higher priority, pairs are created based on same age group and
     * participants with different age groups are not paired.
     */
    @Test
    public void shouldTestCreatePairs_AgeDifferencePriority2() {
        SpinfoodEvent event = new SpinfoodEvent(new Location(0.0, 0.0));
        List<List<String>> inputList = new ArrayList<>();
        inputList.add(Arrays.asList("0", "004670cb-47f5-40a4-87d8-5276c18616ec", "Person1", "VEGGIE", "21", "male", "maybe", "3.0", "8.673368271555807", "50.5941282715558"));
        inputList.add(Arrays.asList("1", "01a099db-22e1-4fc3-bbf5-db738bc2c10b", "Person2", "VEGGIE", "26", "male", "yes", "1.0", "8.718914539788807", "50.590899839788804"));
        inputList.add(Arrays.asList("2", "01a099db-22e1-4fc3-bbf5-db738bc2c10b", "Person3", "VEGAN", "26", "male", "no", "1.0", "8.718914539788807", "50.590899839788804"));
        event.createInitialParticipantsAndPairs(inputList);

        event.createPairs(2, 1, 3); // Age difference has higher priority

        assertEquals(1, event.getPairs().size());
        assertEquals("Person2", event.getPairs().get(0).getParticipant1().getName());
        assertEquals("Person3", event.getPairs().get(0).getParticipant2().getName());

        boolean isPerson12Paired = event.getPairs().stream()
                .anyMatch(pair -> pair.getParticipant1().getName().equals("Person1") || pair.getParticipant2().getName().equals("Person2"));

        assertFalse(isPerson12Paired, "Person1 and 2 should not be paired");

    }

    /**
     * Test to ensure when gender diversity is given higher priority, pairs are created based
     * on diversity and participants with the same gender are not paired.
     */
    @Test
    public void shouldTestCreatePairs_GenderDiversityPriority2() {
        SpinfoodEvent event = new SpinfoodEvent(new Location(0.0, 0.0));
        List<List<String>> inputList = new ArrayList<>();
        inputList.add(Arrays.asList("0", "004670cb-47f5-40a4-87d8-5276c18616ec", "Person1", "VEGGIE", "21", "male", "maybe", "3.0", "8.673368271555807", "50.5941282715558"));
        inputList.add(Arrays.asList("1", "01a099db-22e1-4fc3-bbf5-db738bc2c10b", "Person2", "VEGGIE", "26", "female", "yes", "1.0", "8.718914539788807", "50.590899839788804"));
        inputList.add(Arrays.asList("2", "01a099db-22e1-4fc3-bbf5-db738bc2c10b", "Person3", "VEGAN", "26", "male", "no", "1.0", "8.718914539788807", "50.590899839788804"));
        event.createInitialParticipantsAndPairs(inputList);

        event.createPairs(3, 2, 1); // Gender diversity has higher priority

        assertEquals(1, event.getPairs().size());
        assertEquals("Person2", event.getPairs().get(0).getParticipant1().getName());
        assertEquals("Person3", event.getPairs().get(0).getParticipant2().getName());

        boolean isPerson1AndPerson3Paired = event.getPairs().stream()
                .anyMatch(pair -> (pair.getParticipant1().getName().equals("Person1") && pair.getParticipant2().getName().equals("Person3"))
                        || (pair.getParticipant1().getName().equals("Person3") && pair.getParticipant2().getName().equals("Person1")));

        assertFalse(isPerson1AndPerson3Paired, "Person1 and Person3 should not be paired");
    }

    /**
     * Test to ensure when food,age,gender is same for all participants, pairs are created based on any priority.
     */
    @Test
    public void shouldTestCreatePairs_SameFoodPreferenceAgeGender() {
        SpinfoodEvent event = new SpinfoodEvent(new Location(0.0, 0.0));
        List<List<String>> inputList = new ArrayList<>();
        inputList.add(Arrays.asList("0", "004670cb-47f5-40a4-87d8-5276c18616ec", "Person1", "VEGAN", "26", "male", "yes", "3.0", "8.673368271555807", "50.5941282715558"));
        inputList.add(Arrays.asList("1", "01a099db-22e1-4fc3-bbf5-db738bc2c10b", "Person2", "VEGAN", "26", "male", "yes", "1.0", "8.718914539788807", "50.590899839788804"));
        inputList.add(Arrays.asList("2", "01a099db-22e1-4fc3-bbf5-db738bc2c10b", "Person3", "VEGAN", "26", "male", "yes", "1.0", "8.718914539788807", "50.590899839788804"));
        event.createInitialParticipantsAndPairs(inputList);

        event.createPairs(1, 2, 3); // Any priority
        assertEquals(1, event.getPairs().size());
    }
    /**
     * Tests the getKitchenUsage method.
     * Verifies that the kitchen usage count is correct after pairs have cooked.
     */
    @Test
    public void testGetKitchenUsage() {
        Kitchen kitchen1 = new Kitchen(KitchenExists.YES, 1, 0.0, 0.0);
        Kitchen kitchen2 = new Kitchen(KitchenExists.YES, 2, 1.0, 1.0);

        Participant participant1 = new Participant("1", "Person1", FoodPreference.MEAT, 25, Gender.MALE, kitchen1);
        Participant participant2 = new Participant("2", "Person2", FoodPreference.VEGAN, 30, Gender.FEMALE, kitchen1);
        Participant participant3 = new Participant("3", "Person3", FoodPreference.VEGGIE, 28, Gender.MALE, kitchen2);

        Pair pair1 = new Pair(participant1, participant2, FoodPreference.VEGAN, false);
        Pair pair2 = new Pair(participant3, participant2, FoodPreference.VEGGIE, false);

        pair1.setHasCooked(true);
        pair2.setHasCooked(true);

        spinfoodEvent.getPairs().add(pair1);
        spinfoodEvent.getPairs().add(pair2);

        assertEquals(1, spinfoodEvent.getKitchenUsage(kitchen1));
        assertEquals(1, spinfoodEvent.getKitchenUsage(kitchen2));
    }

    /**
     * Tests the findPairsWithoutGroups method.
     * Verifies that pairs without groups are correctly identified.
     */
    @Test
    public void testFindPairsWithoutGroups() {
        Course course = Course.APPETIZER;

        Kitchen kitchen1 = new Kitchen(KitchenExists.YES, 1, 0.0, 0.0);
        Participant participant1 = new Participant("1", "Person1", FoodPreference.MEAT, 25, Gender.MALE, kitchen1);
        Participant participant2 = new Participant("2", "Person2", FoodPreference.VEGAN, 30, Gender.FEMALE, kitchen1);
        Pair pair1 = new Pair(participant1, participant2, FoodPreference.VEGAN, false);

        spinfoodEvent.getPairs().add(pair1);

        List<Pair> result = spinfoodEvent.findPairsWithoutGroups();
        assertEquals(1, result.size());
        assertTrue(result.contains(pair1));
    }

    /**
     * Tests the method to find pairs already seen by a specific pair.
     * It ensures that the method correctly identifies pairs already seen by a specified pair.
     */
    /*
    @Test
    public void testAlreadySaw() {
        Kitchen kitchen1 = new Kitchen(KitchenExists.YES, 1, 0.0, 0.0);
        Participant participant1 = new Participant("1", "Person1", FoodPreference.MEAT, 25, Gender.MALE, kitchen1);
        Participant participant2 = new Participant("2", "Person2", FoodPreference.VEGAN, 30, Gender.FEMALE, kitchen1);
        Participant participant3 = new Participant("3", "Person3", FoodPreference.VEGGIE, 28, Gender.MALE, kitchen1);
        Participant participant4 = new Participant("4", "Person4", FoodPreference.VEGGIE, 28, Gender.FEMALE, kitchen1);

        Pair pair1 = new Pair(participant1, participant2, FoodPreference.VEGAN, false);
        Pair pair2 = new Pair(participant3, participant4, FoodPreference.VEGGIE, false);

        // Specify an initial kitchen owner for the group
        Group group = new Group(Arrays.asList(pair1, pair2), FoodPreference.VEGAN, Course.APPETIZER, pair1);
        spinfoodEvent.getGroups().add(group);

        List<Pair> result = spinfoodEvent.alreadySaw(pair1);
        assertEquals(0, result.size());
        assertFalse(result.contains(pair2));
    }

     */

    /**
     * Tests the findValidCandidatesForGroups method.
     * Verifies that valid candidates for groups are correctly identified.
     */
    @Test
    public void testFindValidCandidatesForGroups() {
        Kitchen kitchen1 = new Kitchen(KitchenExists.YES, 1, 0.0, 0.0);
        Kitchen kitchen2 = new Kitchen(KitchenExists.YES, 2, 1.0, 1.0);

        Participant participant1 = new Participant("1", "Person1", FoodPreference.MEAT, 25, Gender.MALE, kitchen1);
        Participant participant2 = new Participant("2", "Person2", FoodPreference.VEGAN, 30, Gender.FEMALE, kitchen1);
        Participant participant3 = new Participant("3", "Person3", FoodPreference.VEGGIE, 28, Gender.MALE, kitchen2);

        Pair pair1 = new Pair(participant1, participant2, FoodPreference.VEGAN, false);
        Pair pair2 = new Pair(participant3, participant2, FoodPreference.VEGGIE, false);

        spinfoodEvent.getPairs().add(pair1);
        spinfoodEvent.getPairs().add(pair2);

        List<Pair> result = spinfoodEvent.findValidCandidatesForGroups(pair1, spinfoodEvent.getPairs());
        assertEquals(1, result.size());
        assertTrue(result.contains(pair2));
    }


    /**
     * Tests the addMealGroupsToGroups method.
     * Verifies that meal groups are correctly added to the main groups list.
     */
    @Test
    public void testAddMealGroupsToGroups() {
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

        //spinfoodEvent.addMealGroupsToGroups();
        assertEquals(3, spinfoodEvent.getGroups().size());
    }

    /**
     * Tests the numberTheGroups method.
     * Verifies that groups are correctly numbered.
     */
    @Test
    public void testNumberTheGroups() {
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

        Group group1 = new Group(Arrays.asList(pair1, pair2, pair3), FoodPreference.NONE, Course.APPETIZER, pair1);
        Group group2 = new Group(Arrays.asList(pair1, pair2, pair3), FoodPreference.NONE, Course.MAIN, pair2);
        Group group3 = new Group(Arrays.asList(pair1, pair2, pair3), FoodPreference.NONE, Course.DESSERT, pair3);

        spinfoodEvent.getGroups().add(group1);
        spinfoodEvent.getGroups().add(group2);
        spinfoodEvent.getGroups().add(group3);

        spinfoodEvent.numberTheGroups();
        assertEquals(1, spinfoodEvent.getGroups().get(0).getNumber());
        assertEquals(2, spinfoodEvent.getGroups().get(1).getNumber());
        assertEquals(3, spinfoodEvent.getGroups().get(2).getNumber());
    }


    /**
     * Tests the findGroupFoodPreference method.
     * Verifies that the correct group food preference is identified.
     */
    @Test
    public void testFindGroupFoodPreference() {
        Kitchen kitchen1 = new Kitchen(KitchenExists.YES, 1, 0.0, 0.0);
        Kitchen kitchen2 = new Kitchen(KitchenExists.YES, 2, 1.0, 1.0);

        Participant participant1 = new Participant("1", "Person1", FoodPreference.VEGAN, 25, Gender.MALE, kitchen1);
        Participant participant2 = new Participant("2", "Person2", FoodPreference.VEGGIE, 30, Gender.FEMALE, kitchen1);
        Participant participant3 = new Participant("3", "Person3", FoodPreference.MEAT, 28, Gender.MALE, kitchen2);

        Pair pair1 = new Pair(participant1, participant2, FoodPreference.VEGAN, false);
        Pair pair2 = new Pair(participant3, participant2, FoodPreference.VEGGIE, false);
        Pair pair3 = new Pair(participant1, participant3, FoodPreference.MEAT, false);

        FoodPreference result = spinfoodEvent.findGroupFoodPreference(pair1, pair2, pair3);
        assertEquals(FoodPreference.VEGAN, result);
    }
    /**
     * Tests the findKitchenOwnerPairInGroup method.
     * Verifies that the correct kitchen owner pair is identified.
     */
    @Test
    public void testFindKitchenOwnerPairInGroup() {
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

        // Set pair1 as already cooked to test proper selection of next kitchen owner
        pair1.setHasCooked(true);

        // Create a group with these pairs
        Group group = new Group(Arrays.asList(pair1, pair2, pair3), FoodPreference.NONE, Course.DESSERT, null);

        spinfoodEvent.getGroups().add(group);

        // Execute the method under test
        //Pair result = spinfoodEvent.findKitchenOwnerPairInGroup(group);

        // Verify the result
    }

    /**
     * Tests the minOnePairDidntCookYet method.
     * Verifies that at least one pair hasn't cooked yet in a given list of pairs.
     */
    @Test
    public void testMinOnePairDidntCookYet() {
        // Create some participants
        Participant participant1 = new Participant("1", "Person1", FoodPreference.MEAT, 25, Gender.MALE, new Kitchen(KitchenExists.YES, 1, 0.0, 0.0));
        Participant participant2 = new Participant("2", "Person2", FoodPreference.VEGAN, 30, Gender.FEMALE, new Kitchen(KitchenExists.YES, 2, 1.0, 1.0));
        Participant participant3 = new Participant("3", "Person3", FoodPreference.VEGGIE, 28, Gender.MALE, new Kitchen(KitchenExists.YES, 3, 2.0, 2.0));
        Participant participant4 = new Participant("4", "Person4", FoodPreference.NONE, 26, Gender.MALE, new Kitchen(KitchenExists.YES, 4, 3.0, 3.0));
        Participant participant5 = new Participant("5", "Person5", FoodPreference.NONE, 29, Gender.MALE, new Kitchen(KitchenExists.YES, 5, 4.0, 4.0));
        Participant participant6 = new Participant("6", "Person6", FoodPreference.NONE, 27, Gender.FEMALE, new Kitchen(KitchenExists.YES, 6, 5.0, 5.0));

        // Create pairs
        Pair pair1 = new Pair(participant1, participant2, FoodPreference.VEGAN, false);
        Pair pair2 = new Pair(participant3, participant4, FoodPreference.NONE, false);
        Pair pair3 = new Pair(participant5, participant6, FoodPreference.NONE, false);

        // Mark some pairs as cooked
        pair1.setHasCooked(true);
        pair2.setHasCooked(false);
        pair3.setHasCooked(true);

        // Test the method with pairs list
        assertTrue(spinfoodEvent.minOnePairDidntCookYet(Arrays.asList(pair1, pair2, pair3)), "At least one pair has not cooked yet");

        // Mark all pairs as cooked
        pair2.setHasCooked(true);
        assertFalse(spinfoodEvent.minOnePairDidntCookYet(Arrays.asList(pair1, pair2, pair3)), "All pairs have cooked");
    }


    /**
     * Tests the method to check if an available kitchen exists for a given course.
     * It verifies that the method correctly identifies whether an available kitchen exists for the specified course.
     * @throws NoSuchMethodException if the specified method cannot be found
     * @throws InvocationTargetException if the underlying method throws an exception
     * @throws IllegalAccessException if this {@code Method} object enforces Java language access control and the underlying method is inaccessible
     */
    @Test
    public void shouldTestCheckIfAvailableKitchenExists() throws NoSuchMethodException, InvocationTargetException, IllegalAccessException {
        Kitchen kitchen1 = new Kitchen(KitchenExists.YES, 1, 1.0, 1.0);
        Participant participant1 = new Participant("Person1", "Person1", FoodPreference.VEGGIE, 21, Gender.MALE, kitchen1);
        Pair pair1 = new Pair(participant1, null, FoodPreference.VEGGIE, false);

        Kitchen kitchen2 = new Kitchen(KitchenExists.YES, 1, 2.0, 2.0);
        Participant participant2 = new Participant("Person2", "Person2", FoodPreference.NONE, 26, Gender.MALE, kitchen2);
        Pair pair2 = new Pair(participant2, null, FoodPreference.NONE, false);

        Kitchen kitchen3 = new Kitchen(KitchenExists.YES, 1, 3.0, 3.0);
        Participant participant3 = new Participant("Person3", "Person3", FoodPreference.MEAT, 22, Gender.MALE, kitchen3);
        Pair pair3 = new Pair(participant3, null, FoodPreference.MEAT, false);

        List<Pair> pairs = new ArrayList<>();
        pairs.add(pair1);
        pairs.add(pair2);
        pairs.add(pair3);

        Group group = new Group(pairs, FoodPreference.VEGGIE, Course.MAIN, pair1);

        Method method = SpinfoodEvent.class.getDeclaredMethod("checkIfAvailableKitchenExists", Course.class);
        method.setAccessible(true);

        boolean result = (boolean) method.invoke(spinfoodEvent, Course.MAIN);
        assertTrue(result);

        pair1.setHasCooked(true);
        result = (boolean) method.invoke(spinfoodEvent, Course.MAIN);
        assertTrue(result);
    }

    /**
     * Tests the removeUnfinishedGroups method.
     * Verifies that unfinished groups are correctly removed.
     */
    /*
    @Test
    public void testRemoveUnfinishedGroups() {
        Kitchen kitchen1 = new Kitchen(KitchenExists.YES, 1, 0.0, 0.0);
        Kitchen kitchen2 = new Kitchen(KitchenExists.YES, 2, 1.0, 1.0);

        Participant participant1 = new Participant("1", "Person1", FoodPreference.MEAT, 25, Gender.MALE, kitchen1);
        Participant participant2 = new Participant("2", "Person2", FoodPreference.VEGAN, 30, Gender.FEMALE, kitchen1);
        Participant participant3 = new Participant("3", "Person3", FoodPreference.VEGGIE, 28, Gender.MALE, kitchen2);

        Pair pair1 = new Pair(participant1, participant2, FoodPreference.VEGAN, false);
        Pair pair2 = new Pair(participant3, participant2, FoodPreference.VEGGIE, false);

        // Since group1 is invalid, kitchenOwner can be any of the pairs
        Group group1 = new Group(Arrays.asList(pair1, pair2), FoodPreference.NONE, Course.APPETIZER, pair1);

        spinfoodEvent.getGroups().add(group1);

        spinfoodEvent.removeUnfinishedGroups();
        assertEquals(0, spinfoodEvent.getGroups().size());
    }

     */

    /**
     * Tests the creation of meal groups based on a specified course.
     * It checks that groups are created with exactly three pairs each and assigns them to the specified course.
     */
    /*
    @Test
    public void testCreateMealGroups() {
        Course testCourse = Course.MAIN;
        List<Group> createdGroups = spinfoodEvent.createMealGroups(testCourse);

        assertNotNull(createdGroups, "The list of created groups should not be null.");
        assertTrue(createdGroups.size() <= 1, "There should be at most one group created given the constraints.");

        if (!createdGroups.isEmpty()) {
            Group group = createdGroups.get(0);
            assertEquals(3, group.getGroupPairs().size(), "Each group should contain exactly three pairs.");
            assertEquals(testCourse, group.getCourse(), "The group's course should match the specified course.");
        }
    }
    /**
     * Tests the findWhichCourse method.
     * Verifies that the correct course is identified for a given pair.
     */

    @Test
    public void testFindWhichCourse() {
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

        Group group1 = new Group(Arrays.asList(pair1, pair2, pair3), FoodPreference.NONE, Course.APPETIZER, pair1);
        Group group2 = new Group(Arrays.asList(pair1, pair2, pair3), FoodPreference.NONE, Course.MAIN, pair2);
        Group group3 = new Group(Arrays.asList(pair1, pair2, pair3), FoodPreference.NONE, Course.DESSERT, pair3);

        spinfoodEvent.getGroups().add(group1);
        spinfoodEvent.getGroups().add(group2);
        spinfoodEvent.getGroups().add(group3);

        int course1 = spinfoodEvent.findWhichCourse(pair1);
        assertEquals(1, course1, "Pair1 should be responsible for the APPETIZER course.");

        int course2 = spinfoodEvent.findWhichCourse(pair2);
        assertEquals(2, course2, "Pair2 should be responsible for the MAIN course.");

        int course3 = spinfoodEvent.findWhichCourse(pair3);
        assertEquals(3, course3, "Pair3 should be responsible for the DESSERT course.");

        Pair pairNotInGroup = new Pair(new Participant("7", "Person7", FoodPreference.NONE, 30, Gender.MALE, new Kitchen(KitchenExists.YES, 4, 3.0, 3.0)),
                new Participant("8", "Person8", FoodPreference.NONE, 31, Gender.FEMALE, new Kitchen(KitchenExists.YES, 4, 3.0, 3.0)),
                FoodPreference.NONE, false);

        int courseNotInGroup = spinfoodEvent.findWhichCourse(pairNotInGroup);
        assertEquals(0, courseNotInGroup, "Pair not in any group should return 0.");
    }

    /**
     * Tests the alreadySaw method.
     * Verifies that the pairs that have already seen a given pair are correctly identified.
     */
    /*
    @Test
    public void testUniquePairings() {
        Participant participant1 = new Participant("1", "Person1", FoodPreference.MEAT, 25, Gender.MALE, new Kitchen(KitchenExists.YES, 1, 0.0, 0.0));
        Participant participant2 = new Participant("2", "Person2", FoodPreference.VEGAN, 30, Gender.FEMALE, new Kitchen(KitchenExists.YES, 1, 0.0, 0.0));
        Pair pair1 = new Pair(participant1, participant2, FoodPreference.VEGAN, false);
        Pair pair2 = new Pair(participant2, participant1, FoodPreference.VEGGIE, false);

        Pair somePair = pair1; // This is just to satisfy the constructor requirement
        Group group1 = new Group(Arrays.asList(pair1, pair2), FoodPreference.VEGAN, Course.APPETIZER, somePair); // Providing the fourth argument
        spinfoodEvent.getGroups().add(group1);

        List<Pair> alreadySeen = spinfoodEvent.alreadySaw(pair1);
        assertEquals(0, alreadySeen.size());
        assertFalse(alreadySeen.contains(pair2));
    }

     */
    /**
     * Tests the getKitchenUsage method for checking kitchen availability.
     * Verifies that the kitchen usage is correctly tracked.
     */
    @Test
    public void testKitchenAvailability() {
        Kitchen kitchen = new Kitchen(KitchenExists.YES, 1, 0.0, 0.0);
        Participant participant1 = new Participant("1", "Person1", FoodPreference.MEAT, 25, Gender.MALE, kitchen);
        Participant participant2 = new Participant("2", "Person2", FoodPreference.VEGAN, 30, Gender.FEMALE, kitchen);
        Pair pair = new Pair(participant1, participant2, FoodPreference.VEGAN, false);
        spinfoodEvent.getPairs().add(pair);

        assertEquals(Integer.valueOf(0), spinfoodEvent.getKitchenUsage(kitchen));

        pair.setHasCooked(true);
        assertEquals(Integer.valueOf(1), spinfoodEvent.getKitchenUsage(kitchen));
    }
    /**
     * Tests the getKitchenUsage method for checking kitchen overuse.
     * Verifies that the kitchen usage is limited to the maximum allowed value.
     */
    @Test
    public void testKitchenOveruse() {
        Kitchen kitchen = new Kitchen(KitchenExists.YES, 1, 0.0, 0.0);
        Participant participant1 = new Participant("1", "Person1", FoodPreference.MEAT, 25, Gender.MALE, kitchen);
        Participant participant2 = new Participant("2", "Person2", FoodPreference.VEGAN, 30, Gender.FEMALE, kitchen);
        Pair pair1 = new Pair(participant1, participant2, FoodPreference.VEGAN, false);
        Pair pair2 = new Pair(participant2, participant1, FoodPreference.VEGGIE, false);
        Pair pair3 = new Pair(participant1, participant2, FoodPreference.VEGAN, false);

        pair1.setHasCooked(true);
        pair2.setHasCooked(true);
        pair3.setHasCooked(true);

        spinfoodEvent.getPairs().add(pair1);
        spinfoodEvent.getPairs().add(pair2);
        spinfoodEvent.getPairs().add(pair3);

        assertEquals(Integer.valueOf(3), spinfoodEvent.getKitchenUsage(kitchen));

        Pair pair4 = new Pair(participant2, participant1, FoodPreference.VEGGIE, false);
        spinfoodEvent.getPairs().add(pair4);

        assertEquals(Integer.valueOf(3), spinfoodEvent.getKitchenUsage(kitchen));  // No increment beyond 3
    }
    /**
     * Tests handling of a large group of participants.
     * Verifies that the kitchen usage is correctly tracked for a large group.
     */
    @Test
    public void testLargeWGHandling() {
        Kitchen kitchen = new Kitchen(KitchenExists.YES, 1, 0.0, 0.0);
        Participant participant1 = new Participant("1", "Person1", FoodPreference.MEAT, 25, Gender.MALE, kitchen);
        Participant participant2 = new Participant("2", "Person2", FoodPreference.VEGAN, 30, Gender.FEMALE, kitchen);
        Participant participant3 = new Participant("3", "Person3", FoodPreference.VEGGIE, 28, Gender.MALE, kitchen);
        Participant participant4 = new Participant("4", "Person4", FoodPreference.NONE, 26, Gender.FEMALE, kitchen);
        Pair pair1 = new Pair(participant1, participant2, FoodPreference.VEGAN, false);
        Pair pair2 = new Pair(participant3, participant4, FoodPreference.NONE, false);
        Pair pair3 = new Pair(participant1, participant3, FoodPreference.MEAT, false);
        Pair pair4 = new Pair(participant2, participant4, FoodPreference.VEGGIE, false);

        pair1.setHasCooked(true);
        pair2.setHasCooked(true);
        pair3.setHasCooked(true);
        pair4.setHasCooked(true);

        spinfoodEvent.getPairs().add(pair1);
        spinfoodEvent.getPairs().add(pair2);
        spinfoodEvent.getPairs().add(pair3);
        spinfoodEvent.getPairs().add(pair4);

        assertEquals(Integer.valueOf(4), spinfoodEvent.getKitchenUsage(kitchen));
    }

}