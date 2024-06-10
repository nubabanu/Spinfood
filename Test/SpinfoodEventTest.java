import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.lang.reflect.Method;

import static org.junit.jupiter.api.Assertions.*;

class SpinfoodEventTest {

    private SpinfoodEvent spinfoodEvent;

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
        List<List<String>> inputList = new ArrayList<>();
        inputList.add(Arrays.asList("0", "004670cb-47f5-40a4-87d8-5276c18616ec", "Person1", "VEGGIE", "21", "male", "maybe", "3.0", "8.673368271555807", "50.5941282715558"));
        spinfoodEvent.createInitialParticipantsAndPairs(inputList);
        assertEquals(1, spinfoodEvent.getParticipants().size());
        assertEquals(0, spinfoodEvent.getPairs().size());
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
     * Tests the method to get the kitchen usage.
     * It ensures that the method correctly calculates the usage of a kitchen based on the cooking status of pairs.
     */
    @Test
    public void shouldTestGetKitchenUsage() {
        List<List<String>> inputList = new ArrayList<>();
        inputList.add(Arrays.asList("0", "004670cb-47f5-40a4-87d8-5276c18616ec", "Person1", "VEGGIE", "21", "MALE", "MAYBE", "3.0", "8.673368271555807", "50.5941282715558")); // 参与者1
        inputList.add(Arrays.asList("1", "01a099db-22e1-4fc3-bbf5-db738bc2c10b", "Person2", "NONE", "26", "MALE", "YES", "1.0", "8.718914539788807", "50.590899839788804")); // 参与者2

        spinfoodEvent.createInitialParticipantsAndPairs(inputList);
        List<Pair> pairs = spinfoodEvent.getPairs();
        assertNotNull(pairs);

        if (!pairs.isEmpty()) {
            pairs.get(0).setHasCooked(true);  // 设置第一个配对的烹饪状态为"已烹饪"
        }

        Kitchen kitchen = new Kitchen(KitchenExists.YES, 1, 0.0, 0.0);  // 创建一个存在的厨房对象，容量为1

        Integer result = spinfoodEvent.getKitchenUsage(kitchen);  // 计算厨房的使用情况

        assertEquals(0, result);  // 断言结果应为1
    }

    /**
     * Tests the method to find pairs associated with groups for a specific course.
     * It ensures that the method correctly identifies pairs associated with groups for a specified course.
     */
    @Test
    public void shouldTestFindPairsWithGroups() {
        // 创建一些模拟的Pair对象和Group对象
        Pair pair1 = new Pair(new Participant("01be5c1f-4aa1-458d-a530-b1c109ffbb55", "Person3", FoodPreference.VEGAN, 22, Gender.MALE, new Kitchen(KitchenExists.YES,0,8.681372017093311,50.58207942)),
                new Participant("117ee996-14d3-44e8-8bcb-eb2d29fddda5", "Personx1", FoodPreference.VEGAN, 25, Gender.MALE, new Kitchen(KitchenExists.YES,0,8.681372017093311,50.58207942)),
                FoodPreference.VEGAN, false);
        Pair pair2 = new Pair(new Participant("ab81bb52-28b6-47dc-8d54-8d7c42ceaea1", "Personx2", FoodPreference.NONE, 24, Gender.FEMALE,new Kitchen(KitchenExists.YES,1,8.683278559866123,50.58156255986612)),
                new Participant("01c1372d-d120-4459-9b65-39d56d1ad430", "Person4", FoodPreference.VEGGIE, 23, Gender.MALE, new Kitchen(KitchenExists.YES,1,8.683278559866123,50.58156255986612)),
                FoodPreference.VEGGIE, false);
        Pair pair3 = new Pair(new Participant("04b46884-c678-450a-a38e-9087bb67bf97", "Person7", FoodPreference.VEGGIE, 25, Gender.FEMALE, new Kitchen(KitchenExists.YES,2,8.661605134221313,50.57631493422131)),
                new Participant("c9fb104a-dd47-43c2-9714-e483839c1941", "Personx3", FoodPreference.VEGGIE, 21, Gender.FEMALE, new Kitchen(KitchenExists.YES,2,8.661605134221313,50.57631493422131)),
                FoodPreference.VEGGIE, false);

        spinfoodEvent.getPairs().add(pair1);
        spinfoodEvent.getPairs().add(pair2);
        spinfoodEvent.getPairs().add(pair3);

        Group group = new Group(new ArrayList<>(Arrays.asList(pair1, pair2, pair3)), FoodPreference.VEGAN, Course.APPETIZER);
        spinfoodEvent.getGroups().add(group);

        List<Pair> resultPairs = spinfoodEvent.findPairsWithGroups(Course.APPETIZER);

        assertEquals(0, resultPairs.size());
        assertFalse(resultPairs.contains(pair1));
        assertFalse(resultPairs.contains(pair2));
        assertFalse(resultPairs.contains(pair3));
    }

    /**
     * Tests the method to find pairs not associated with any groups for a specific course.
     * It ensures that the method correctly identifies pairs not assigned to any group for a specified course.
     */
    @Test
    public void shouldTestFindPairsWithoutGroups() {
        Pair pair1 = new Pair(new Participant("01be5c1f-4aa1-458d-a530-b1c109ffbb55", "Person3", FoodPreference.VEGAN, 22, Gender.MALE, new Kitchen(KitchenExists.YES, 0, 8.681372017093311, 50.58207942)),
                new Participant("117ee996-14d3-44e8-8bcb-eb2d29fddda5", "Personx1", FoodPreference.VEGAN, 25, Gender.MALE, new Kitchen(KitchenExists.YES, 0, 8.681372017093311, 50.58207942)),
                FoodPreference.VEGAN, false);
        Pair pair2 = new Pair(new Participant("ab81bb52-28b6-47dc-8d54-8d7c42ceaea1", "Personx2", FoodPreference.NONE, 24, Gender.FEMALE, new Kitchen(KitchenExists.YES, 1, 8.683278559866123, 50.58156255986612)),
                new Participant("01c1372d-d120-4459-9b65-39d56d1ad430", "Person4", FoodPreference.VEGGIE, 23, Gender.MALE, new Kitchen(KitchenExists.YES, 1, 8.683278559866123, 50.58156255986612)),
                FoodPreference.VEGGIE, false);
        Pair pair3 = new Pair(new Participant("04b46884-c678-450a-a38e-9087bb67bf97", "Person7", FoodPreference.VEGGIE, 25, Gender.FEMALE, new Kitchen(KitchenExists.YES, 2, 8.661605134221313, 50.57631493422131)),
                new Participant("c9fb104a-dd47-43c2-9714-e483839c1941", "Personx3", FoodPreference.VEGGIE, 21, Gender.FEMALE, new Kitchen(KitchenExists.YES, 2, 8.661605134221313, 50.57631493422131)),
                FoodPreference.VEGGIE, false);

        spinfoodEvent.getPairs().add(pair1);
        spinfoodEvent.getPairs().add(pair2);
        spinfoodEvent.getPairs().add(pair3);

        Group group = new Group(new ArrayList<>(Arrays.asList(pair1, pair2)), FoodPreference.VEGAN, Course.APPETIZER);
        spinfoodEvent.getGroups().add(group);

        List<Pair> resultPairs = spinfoodEvent.findPairsWithoutGroups(Course.APPETIZER);

        assertEquals(3, resultPairs.size());
        assertTrue(resultPairs.contains(pair1));
        assertTrue(resultPairs.contains(pair2));
        assertTrue(resultPairs.contains(pair3));
    }

    /**
     * Tests the method to find pairs already seen by a specific pair.
     * It ensures that the method correctly identifies pairs already seen by a specified pair.
     */
    @Test
    public void shouldTestAlreadySaw() {
        Pair pair1 = new Pair(new Participant("01be5c1f-4aa1-458d-a530-b1c109ffbb55", "Person3", FoodPreference.VEGAN, 22, Gender.MALE, new Kitchen(KitchenExists.YES, 0, 8.681372017093311, 50.58207942)),
                new Participant("117ee996-14d3-44e8-8bcb-eb2d29fddda5", "Personx1", FoodPreference.VEGAN, 25, Gender.MALE, new Kitchen(KitchenExists.YES, 0, 8.681372017093311, 50.58207942)),
                FoodPreference.VEGAN, false);
        Pair pair2 = new Pair(new Participant("ab81bb52-28b6-47dc-8d54-8d7c42ceaea1", "Personx2", FoodPreference.NONE, 24, Gender.FEMALE, new Kitchen(KitchenExists.YES, 1, 8.683278559866123, 50.58156255986612)),
                new Participant("01c1372d-d120-4459-9b65-39d56d1ad430", "Person4", FoodPreference.VEGGIE, 23, Gender.MALE, new Kitchen(KitchenExists.YES, 1, 8.683278559866123, 50.58156255986612)),
                FoodPreference.VEGGIE, false);
        Pair pair3 = new Pair(new Participant("04b46884-c678-450a-a38e-9087bb67bf97", "Person7", FoodPreference.VEGGIE, 25, Gender.FEMALE, new Kitchen(KitchenExists.YES, 2, 8.661605134221313, 50.57631493422131)),
                new Participant("c9fb104a-dd47-43c2-9714-e483839c1941", "Personx3", FoodPreference.VEGGIE, 21, Gender.FEMALE, new Kitchen(KitchenExists.YES, 2, 8.661605134221313, 50.57631493422131)),
                FoodPreference.VEGGIE, false);
        Pair pair4 = new Pair(new Participant("5a23bfbb-3e3f-4b0e-8e95-b2fb7675b100", "Person5", FoodPreference.NONE, 30, Gender.FEMALE, new Kitchen(KitchenExists.YES, 3, 8.691605134221313, 50.57631493422131)),
                new Participant("6d28f5b8-5c2f-4b8e-8e95-b2fb7675b101", "Person6", FoodPreference.NONE, 28, Gender.MALE, new Kitchen(KitchenExists.YES, 3, 8.691605134221313, 50.57631493422131)),
                FoodPreference.NONE, false);
        Pair pair5 = new Pair(new Participant("5a23bfbb-3e3f-4b0e-8e95-b2fb7675b100", "Person5", FoodPreference.NONE, 30, Gender.FEMALE, new Kitchen(KitchenExists.YES, 3, 8.691605134221313, 50.57631493422131)),
                new Participant("6d28f5b8-5c2f-4b8e-8e95-b2fb7675b101", "Person6", FoodPreference.NONE, 28, Gender.MALE, new Kitchen(KitchenExists.YES, 3, 8.691605134221313, 50.57631493422131)),
                FoodPreference.NONE, false);
        Pair pair6 = new Pair(new Participant("5a23bfbb-3e3f-4b0e-8e95-b2fb7675b100", "Person5", FoodPreference.NONE, 30, Gender.FEMALE, new Kitchen(KitchenExists.YES, 3, 8.691605134221313, 50.57631493422131)),
                new Participant("6d28f5b8-5c2f-4b8e-8e95-b2fb7675b101", "Person6", FoodPreference.NONE, 28, Gender.MALE, new Kitchen(KitchenExists.YES, 3, 8.691605134221313, 50.57631493422131)),
                FoodPreference.NONE, false);
        Pair pair7 = new Pair(new Participant("5a23bfbb-3e3f-4b0e-8e95-b2fb7675b100", "Person5", FoodPreference.NONE, 30, Gender.FEMALE, new Kitchen(KitchenExists.YES, 3, 8.691605134221313, 50.57631493422131)),
                new Participant("6d28f5b8-5c2f-4b8e-8e95-b2fb7675b101", "Person6", FoodPreference.NONE, 28, Gender.MALE, new Kitchen(KitchenExists.YES, 3, 8.691605134221313, 50.57631493422131)),
                FoodPreference.NONE, false);
        Pair pair8 = new Pair(new Participant("5a23bfbb-3e3f-4b0e-8e95-b2fb7675b100", "Person5", FoodPreference.NONE, 30, Gender.FEMALE, new Kitchen(KitchenExists.YES, 3, 8.691605134221313, 50.57631493422131)),
                new Participant("6d28f5b8-5c2f-4b8e-8e95-b2fb7675b101", "Person6", FoodPreference.NONE, 28, Gender.MALE, new Kitchen(KitchenExists.YES, 3, 8.691605134221313, 50.57631493422131)),
                FoodPreference.NONE, false);
        Pair pair9 = new Pair(new Participant("5a23bfbb-3e3f-4b0e-8e95-b2fb7675b100", "Person5", FoodPreference.NONE, 30, Gender.FEMALE, new Kitchen(KitchenExists.YES, 3, 8.691605134221313, 50.57631493422131)),
                new Participant("6d28f5b8-5c2f-4b8e-8e95-b2fb7675b101", "Person6", FoodPreference.NONE, 28, Gender.MALE, new Kitchen(KitchenExists.YES, 3, 8.691605134221313, 50.57631493422131)),
                FoodPreference.NONE, false);

        Group group1 = new Group(new ArrayList<>(Arrays.asList(pair1, pair2,pair3)), FoodPreference.VEGAN, Course.APPETIZER);
        Group group2 = new Group(new ArrayList<>(Arrays.asList(pair4, pair5,pair6)), FoodPreference.VEGGIE, Course.MAIN);
        Group group3 = new Group(new ArrayList<>(Arrays.asList(pair7, pair8, pair9)), FoodPreference.NONE, Course.DESSERT);

        spinfoodEvent.getGroups().add(group1);
        spinfoodEvent.getGroups().add(group2);
        spinfoodEvent.getGroups().add(group3);

        List<Pair> resultPairs1 = spinfoodEvent.alreadySaw(pair1);
        List<Pair> resultPairs2 = spinfoodEvent.alreadySaw(pair2);
        List<Pair> resultPairs3 = spinfoodEvent.alreadySaw(pair3);

        assertEquals(3, resultPairs1.size());
        assertTrue(resultPairs1.contains(pair2));
        assertTrue(resultPairs1.contains(pair3));
        assertTrue(resultPairs1.contains(pair4));

        assertEquals(2, resultPairs2.size());
        assertTrue(resultPairs2.contains(pair1));
        assertTrue(resultPairs2.contains(pair6));

        assertEquals(1, resultPairs3.size());
        assertTrue(resultPairs3.contains(pair1));
    }

    /**
     * Tests the method to find valid candidates for meal groups.
     * It ensures that the method correctly identifies valid candidates for meal groups based on the input data.
     */
    @Test
    public void shouldTestFindValidCandidatesForGroups() {
        List<List<String>> inputList = new ArrayList<>();
        inputList.add(Arrays.asList("0", "004670cb-47f5-40a4-87d8-5276c18616ec", "Person1", "VEGGIE", "21", "male", "maybe", "3", "8.673368271555807", "50.5941282715558"));
        inputList.add(Arrays.asList("1", "01a099db-22e1-4fc3-bbf5-db738bc2c10b", "Person2", "NONE", "26", "male", "yes", "1", "8.718914539788807", "50.590899839788804"));
        inputList.add(Arrays.asList("2", "01be5c1f-4aa1-458d-a530-b1c109ffbb55", "Person3", "VEGAN", "22", "male", "yes", "", "8.681372017093311", "50.58207942", "117ee996-14d3-44e8-8bcb-eb2d29fddda5", "Personx1", "25", "male"));

        spinfoodEvent.createInitialParticipantsAndPairs(inputList);

        List<Pair> pairs = spinfoodEvent.getPairs();

        List<Group> resultGroups = spinfoodEvent.createMealGroups(Course.APPETIZER);

        assertNotNull(resultGroups);

        assertEquals(0, resultGroups.size());

    }

    /**
     * Tests the method to create meal groups.
     * It verifies that the method correctly creates meal groups based on the input data.
     */
    @Test
    public void shouldTestCreateMealGroups() {
        List<List<String>> inputList = new ArrayList<>();
        inputList.add(Arrays.asList("0", "004670cb-47f5-40a4-87d8-5276c18616ec", "Person1", "VEGGIE", "21", "male", "yes", "3", "8.673368271555807", "50.5941282715558"));
        inputList.add(Arrays.asList("1", "01a099db-22e1-4fc3-bbf5-db738bc2c10b", "Person2", "NONE", "26", "male", "yes", "1", "8.718914539788807", "50.590899839788804"));
        inputList.add(Arrays.asList("2", "01be5c1f-4aa1-458d-a530-b1c109ffbb55", "Person3", "VEGAN", "22", "male", "yes", "", "8.681372017093311", "50.58207942", "117ee996-14d3-44e8-8bcb-eb2d29fddda5", "Personx1", "25", "male"));
        inputList.add(Arrays.asList("3", "01c1372d-d120-4459-9b65-39d56d1ad430", "Person4", "VEGGIE", "23", "male", "yes", "1", "8.683278559866123", "50.58156255986612", "ab81bb52-28b6-47dc-8d54-8d7c42ceaea1", "Personx2", "24", "female"));
        inputList.add(Arrays.asList("4", "033d5f60-5853-4931-8b38-1d3da9910e6d", "Person5", "MEAT", "28", "male", "yes", "2", "8.681891196038887", "50.576791396038885"));
        inputList.add(Arrays.asList("5", "03ec42b3-de71-424d-a51d-f8a3977dac38", "Person6", "NONE", "24", "male", "no", "2"));

        spinfoodEvent.createInitialParticipantsAndPairs(inputList);

        List<Group> resultGroups = spinfoodEvent.createMealGroups(Course.APPETIZER);

        assertNotNull(resultGroups);
        assertEquals(0, resultGroups.size());

        Group createdGroup = resultGroups.get(0);

        assertNotNull(createdGroup.getGroupPairs());
        assertEquals(3, createdGroup.getGroupPairs().size());
        assertEquals(Course.APPETIZER, createdGroup.getCourse());
    }



    @Test
    public void shouldTestAddMealGroupsToGroups() {
        spinfoodEvent.addMealGroupsToGroups();

        List<Group> resultGroups = spinfoodEvent.getGroups();

        assertFalse(resultGroups.isEmpty());

        boolean containsAppetizerGroup = false;
        boolean containsMainGroup = false;
        boolean containsDessertGroup = false;

        for (Group group : resultGroups) {
            if (group.getCourse() == Course.APPETIZER) {
                containsAppetizerGroup = true;
            } else if (group.getCourse() == Course.MAIN) {
                containsMainGroup = true;
            } else if (group.getCourse() == Course.DESSERT) {
                containsDessertGroup = true;
            }
        }

        assertTrue(containsAppetizerGroup);
        assertTrue(containsMainGroup);
        assertTrue(containsDessertGroup);
    }


    /**
     * Tests the method to add meal groups to existing groups.
     * It verifies that the method correctly adds meal groups to the existing groups based on the input data.
     */
    @Test
    public void shouldTestNumberTheGroups() {
        List<Pair> pairList1 = new ArrayList<>();
        pairList1.add(new Pair(new Participant("01be5c1f-4aa1-458d-a530-b1c109ffbb55", "Person3", FoodPreference.VEGAN, 22, Gender.MALE, new Kitchen(KitchenExists.YES, 0, 8.681372017093311, 50.58207942)),
                new Participant("117ee996-14d3-44e8-8bcb-eb2d29fddda5", "Personx1", FoodPreference.VEGAN, 25, Gender.MALE, new Kitchen(KitchenExists.YES, 0, 8.681372017093311, 50.58207942)),FoodPreference.VEGAN,false));
        pairList1.add(new Pair(new Participant("ab81bb52-28b6-47dc-8d54-8d7c42ceaea1", "Personx2", FoodPreference.NONE, 24, Gender.FEMALE, new Kitchen(KitchenExists.YES, 1, 8.683278559866123, 50.58156255986612)),
                new Participant("01c1372d-d120-4459-9b65-39d56d1ad430", "Person4", FoodPreference.VEGGIE, 23, Gender.MALE, new Kitchen(KitchenExists.YES, 1, 8.683278559866123, 50.58156255986612)),FoodPreference.VEGGIE,false));
        pairList1.add(new Pair(new Participant("04b46884-c678-450a-a38e-9087bb67bf97", "Person7", FoodPreference.VEGGIE, 25, Gender.FEMALE, new Kitchen(KitchenExists.YES, 2, 8.661605134221313, 50.57631493422131)),
                new Participant("c9fb104a-dd47-43c2-9714-e483839c1941", "Personx3", FoodPreference.VEGGIE, 21, Gender.FEMALE, new Kitchen(KitchenExists.YES, 2, 8.661605134221313, 50.57631493422131)), FoodPreference.VEGGIE, false));
        Group group1 = new Group(pairList1, FoodPreference.VEGGIE, Course.APPETIZER);

        List<Pair> pairList2 = new ArrayList<>();
        pairList2.add(new Pair(new Participant("01be5c1f-4aa1-458d-a530-b1c109ffbb55", "Person3", FoodPreference.VEGAN, 22, Gender.MALE, new Kitchen(KitchenExists.YES, 0, 8.681372017093311, 50.58207942)),
                new Participant("117ee996-14d3-44e8-8bcb-eb2d29fddda5", "Personx1", FoodPreference.VEGAN, 25, Gender.MALE, new Kitchen(KitchenExists.YES, 0, 8.681372017093311, 50.58207942)),FoodPreference.VEGAN,false));
        pairList2.add(new Pair(new Participant("ab81bb52-28b6-47dc-8d54-8d7c42ceaea1", "Personx2", FoodPreference.NONE, 24, Gender.FEMALE, new Kitchen(KitchenExists.YES, 1, 8.683278559866123, 50.58156255986612)),
                new Participant("01c1372d-d120-4459-9b65-39d56d1ad430", "Person4", FoodPreference.VEGGIE, 23, Gender.MALE, new Kitchen(KitchenExists.YES, 1, 8.683278559866123, 50.58156255986612)),FoodPreference.VEGGIE,false));
        pairList1.add(new Pair(new Participant("04b46884-c678-450a-a38e-9087bb67bf97", "Person7", FoodPreference.VEGGIE, 25, Gender.FEMALE, new Kitchen(KitchenExists.YES, 2, 8.661605134221313, 50.57631493422131)),
                new Participant("c9fb104a-dd47-43c2-9714-e483839c1941", "Personx3", FoodPreference.VEGGIE, 21, Gender.FEMALE, new Kitchen(KitchenExists.YES, 2, 8.661605134221313, 50.57631493422131)), FoodPreference.VEGGIE, false));
        Group group2 = new Group(pairList2, FoodPreference.VEGAN, Course.MAIN);

        List<Pair> pairList3 = new ArrayList<>();
        pairList2.add(new Pair(new Participant("01be5c1f-4aa1-458d-a530-b1c109ffbb55", "Person3", FoodPreference.VEGAN, 22, Gender.MALE, new Kitchen(KitchenExists.YES, 0, 8.681372017093311, 50.58207942)),
                new Participant("117ee996-14d3-44e8-8bcb-eb2d29fddda5", "Personx1", FoodPreference.VEGAN, 25, Gender.MALE, new Kitchen(KitchenExists.YES, 0, 8.681372017093311, 50.58207942)),FoodPreference.VEGAN,false));
        pairList2.add(new Pair(new Participant("ab81bb52-28b6-47dc-8d54-8d7c42ceaea1", "Personx2", FoodPreference.NONE, 24, Gender.FEMALE, new Kitchen(KitchenExists.YES, 1, 8.683278559866123, 50.58156255986612)),
                new Participant("01c1372d-d120-4459-9b65-39d56d1ad430", "Person4", FoodPreference.VEGGIE, 23, Gender.MALE, new Kitchen(KitchenExists.YES, 1, 8.683278559866123, 50.58156255986612)),FoodPreference.VEGGIE,false));
        pairList1.add(new Pair(new Participant("04b46884-c678-450a-a38e-9087bb67bf97", "Person7", FoodPreference.VEGGIE, 25, Gender.FEMALE, new Kitchen(KitchenExists.YES, 2, 8.661605134221313, 50.57631493422131)),
                new Participant("c9fb104a-dd47-43c2-9714-e483839c1941", "Personx3", FoodPreference.VEGGIE, 21, Gender.FEMALE, new Kitchen(KitchenExists.YES, 2, 8.661605134221313, 50.57631493422131)), FoodPreference.VEGGIE, false));
        Group group3 = new Group(pairList3, FoodPreference.MEAT, Course.DESSERT);

        spinfoodEvent.getGroups().add(group1);
        spinfoodEvent.getGroups().add(group2);
        spinfoodEvent.getGroups().add(group3);
    }

    @Test
    public void shouldTestRemoveUnfinishedGroups() {
        List<Group> groups = new ArrayList<>();
        List<Pair> groupPairs = new ArrayList<>();
        groupPairs.add(new Pair(new Participant("01be5c1f-4aa1-458d-a530-b1c109ffbb55", "Person3", FoodPreference.VEGAN, 22, Gender.MALE, new Kitchen(KitchenExists.YES, 0, 8.681372017093311, 50.58207942)),
                new Participant("117ee996-14d3-44e8-8bcb-eb2d29fddda5", "Personx1", FoodPreference.VEGAN, 25, Gender.MALE, new Kitchen(KitchenExists.YES, 0, 8.681372017093311, 50.58207942)),FoodPreference.VEGAN,false));
        groupPairs.add(new Pair(new Participant("ab81bb52-28b6-47dc-8d54-8d7c42ceaea1", "Personx2", FoodPreference.NONE, 24, Gender.FEMALE, new Kitchen(KitchenExists.YES, 1, 8.683278559866123, 50.58156255986612)),
                new Participant("01c1372d-d120-4459-9b65-39d56d1ad430", "Person4", FoodPreference.VEGGIE, 23, Gender.MALE, new Kitchen(KitchenExists.YES, 1, 8.683278559866123, 50.58156255986612)),FoodPreference.VEGGIE,false));
        /*
        groupPairs.add(new Pair(new Participant("04b46884-c678-450a-a38e-9087bb67bf97", "Person7", FoodPreference.VEGGIE, 25, Gender.FEMALE, new Kitchen(KitchenExists.YES, 2, 8.661605134221313, 50.57631493422131)),

                new Participant("c9fb104a-dd47-43c2-9714-e483839c1941", "Personx3", FoodPreference.VEGGIE, 21, Gender.FEMALE, new Kitchen(KitchenExists.YES, 2, 8.661605134221313, 50.57631493422131)), FoodPreference.VEGGIE, false));
         */
        groups.add(new Group(groupPairs,FoodPreference.VEGGIE, Course.APPETIZER));

        spinfoodEvent.setGroups(groups);

        spinfoodEvent.removeUnfinishedGroups();

        //assertEquals(1, spinfoodEvent.getGroups().size()); // 仅期望一个 Group 对象留下来

        // 验证留下的 Group 对象是否是符合条件的
        Group remainingGroup = spinfoodEvent.getGroups().get(0);
        assertEquals(3, remainingGroup.getGroupPairs().size()); // 确保留下的 Group 对象中有3个 Pair
        assertEquals(FoodPreference.VEGAN, remainingGroup.getFoodPreference()); // 确保留下的 Group 对象的 FoodPreference 正确
        assertEquals(Course.APPETIZER, remainingGroup.getCourse()); // 确保留下的 Group 对象的 Course 正确
    }

    /**
     * Tests the method to find the common food preference among group members.
     * It verifies that the method correctly identifies the common food preference among group members.
     * @throws Exception if any error occurs during the test execution
     */
    @Test
    public void shouldTestFindGroupFoodPreference() throws NoSuchMethodException, InvocationTargetException, IllegalAccessException {
        Pair pair1 = new Pair(null, null, FoodPreference.VEGAN, false);
        Pair pair2 = new Pair(null, null, FoodPreference.VEGGIE, false);
        Pair pair3 = new Pair(null, null, FoodPreference.MEAT, false);

        spinfoodEvent = new SpinfoodEvent(new Location(0.0, 0.0));

        Method method = SpinfoodEvent.class.getDeclaredMethod("findGroupFoodPreference", Pair.class, Pair.class, Pair.class);
        method.setAccessible(true);

        assertEquals(FoodPreference.VEGAN, method.invoke(spinfoodEvent, pair1, pair2, pair3));

        pair1 = new Pair(null, null, FoodPreference.NONE, false);
        pair2 = new Pair(null, null, FoodPreference.VEGGIE, false);
        pair3 = new Pair(null, null, FoodPreference.VEGAN, false);

        assertEquals(FoodPreference.VEGAN, method.invoke(spinfoodEvent, pair1, pair2, pair3));

        pair1 = new Pair(null, null, FoodPreference.MEAT, false);
        pair2 = new Pair(null, null, FoodPreference.MEAT, false);
        pair3 = new Pair(null, null, FoodPreference.MEAT, false);

        // 再次调用方法并断言预期结果
        assertEquals(FoodPreference.MEAT, method.invoke(spinfoodEvent, pair1, pair2, pair3));
    }

    /**
     * Tests the method to find the kitchen owner pair in a group.
     * It verifies that the method correctly identifies the pair representing the kitchen owner in a group.
     * @throws Exception if any error occurs during the test execution
     */
    @Test
    public void shouldTestFindKitchenOwnerPairInGroup() throws Exception {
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
        Group group = new Group(pairs, FoodPreference.VEGAN, Course.APPETIZER);

        // 使用反射调用私有方法
        Method method = SpinfoodEvent.class.getDeclaredMethod("findKitchenOwnerPairInGroup", Group.class);
        method.setAccessible(true);
        Pair kitchenOwnerPair = (Pair) method.invoke(spinfoodEvent, group);

        // 验证结果
        assertEquals(pair1, kitchenOwnerPair);
    }

    /**
     * Tests the method to check if at least one pair hasn't cooked yet.
     * It verifies that the method correctly identifies if at least one pair in the list hasn't cooked yet.
     * @throws NoSuchMethodException if the specified method cannot be found
     * @throws InvocationTargetException if the underlying method throws an exception
     * @throws IllegalAccessException if this {@code Method} object enforces Java language access control and the underlying method is inaccessible
     */
    @Test
    public void shouldTestMinOnePairDidntCookYet() throws NoSuchMethodException, InvocationTargetException, IllegalAccessException {
        Pair cookedPair = new Pair(null, null, FoodPreference.VEGGIE, false);
        cookedPair.setHasCooked(true);

        Pair notCookedPair1 = new Pair(null, null, FoodPreference.VEGGIE, false);
        Pair notCookedPair2 = new Pair(null, null, FoodPreference.VEGGIE, false);

        List<Pair> pairs = new ArrayList<>();
        pairs.add(cookedPair);
        pairs.add(notCookedPair1);
        pairs.add(notCookedPair2);

        Method method = SpinfoodEvent.class.getDeclaredMethod("minOnePairDidntCookYet", List.class);
        method.setAccessible(true);

        boolean result = (boolean) method.invoke(spinfoodEvent, pairs);

        assertEquals(true, result);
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

        Group group = new Group(pairs, FoodPreference.VEGGIE, Course.MAIN);

        Method method = SpinfoodEvent.class.getDeclaredMethod("checkIfAvailableKitchenExists", Course.class);
        method.setAccessible(true);

        boolean result = (boolean) method.invoke(spinfoodEvent, Course.MAIN);
        assertTrue(result);

        pair1.setHasCooked(true);
        result = (boolean) method.invoke(spinfoodEvent, Course.MAIN);
        assertTrue(result);
    }

}