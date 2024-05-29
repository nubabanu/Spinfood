import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.io.File;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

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
     *  Test to verify if createInitialParticipantsAndPairs doesn't create pairs when there's only one participant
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
    public void shouldTestCreatePairs_FoodPreferencePriority(){
        SpinfoodEvent event =new SpinfoodEvent(new Location(0.0,0.0));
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
}