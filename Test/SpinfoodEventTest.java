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
    private Pair pair1, pair2, pair3;

    @BeforeEach
    public void setUp() {
        spinfoodEvent = new SpinfoodEvent(new Location(0.0, 0.0));

        pair1 = new Pair(new Participant("01be5c1f-4aa1-458d-a530-b1c109ffbb55", "Person3", FoodPreference.VEGAN, 22, Gender.MALE, new Kitchen(KitchenExists.YES, 0, 8.681372017093311, 50.58207942)),
                new Participant("117ee996-14d3-44e8-8bcb-eb2d29fddda5", "Personx1", FoodPreference.VEGAN, 25, Gender.MALE, new Kitchen(KitchenExists.YES, 0, 8.681372017093311, 50.58207942)),
                FoodPreference.VEGAN, false);
        pair2 = new Pair(new Participant("ab81bb52-28b6-47dc-8d54-8d7c42ceaea1", "Personx2", FoodPreference.NONE, 24, Gender.FEMALE, new Kitchen(KitchenExists.YES, 1, 8.683278559866123, 50.58156255986612)),
                new Participant("01c1372d-d120-4459-9b65-39d56d1ad430", "Person4", FoodPreference.VEGGIE, 23, Gender.MALE, new Kitchen(KitchenExists.YES, 1, 8.683278559866123, 50.58156255986612)),
                FoodPreference.VEGGIE, false);
        pair3 = new Pair(new Participant("04b46884-c678-450a-a38e-9087bb67bf97", "Person7", FoodPreference.VEGGIE, 25, Gender.FEMALE, new Kitchen(KitchenExists.YES, 2, 8.661605134221313, 50.57631493422131)),
                new Participant("c9fb104a-dd47-43c2-9714-e483839c1941", "Personx3", FoodPreference.VEGGIE, 21, Gender.FEMALE, new Kitchen(KitchenExists.YES, 2, 8.661605134221313, 50.57631493422131)),
                FoodPreference.VEGGIE, false);

        spinfoodEvent.getPairs().addAll(Arrays.asList(pair1, pair2, pair3));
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
     * Tests the method to find pairs associated with groups for a specific course.
     * It ensures that the method correctly identifies pairs associated with groups for a specified course.
     */
    @Test
    public void shouldTestFindPairsWithGroups() {
        // 创建一个 Group 对象并添加到 SpinfoodEvent
        Group group = new Group(new ArrayList<>(Arrays.asList(pair1, pair2, pair3)), FoodPreference.VEGAN, Course.APPETIZER, pair1);
        spinfoodEvent.getGroups().add(group);

        // 调用方法
        List<Pair> resultPairs = spinfoodEvent.findPairsWithGroups(Course.APPETIZER);

        // 验证结果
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
        Group group = new Group(new ArrayList<>(Arrays.asList(pair1, pair2,pair3)), FoodPreference.VEGAN, Course.APPETIZER, pair1);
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
        Pair pairToCheck = pair1;
        Pair otherPair1 = pair2;
        Pair otherPair2 = pair3;

        Group group = new Group(Arrays.asList(pairToCheck, otherPair1, otherPair2), FoodPreference.VEGAN, Course.APPETIZER, pair1);
        spinfoodEvent.getGroups().add(group);

        List<Pair> alreadySawPairs = spinfoodEvent.alreadySaw(pairToCheck);

        assertEquals(0, alreadySawPairs.size());
        assertFalse(alreadySawPairs.contains(otherPair1));
        assertFalse(alreadySawPairs.contains(otherPair2));
    }

    /**
     * Tests the method to find valid candidates for meal groups.
     * It ensures that the method correctly identifies valid candidates for meal groups based on the input data.
     */
    @Test
    public void shouldTestFindValidCandidates() {
        // 设置测试数据
        List<Pair> pairs = Arrays.asList(pair1, pair2, pair3);

        // 调用被测试的方法
        List<Pair> candidates = spinfoodEvent.findValidCandidatesForGroups(pair1, pairs) ;

        // 验证结果
        assertNotNull(candidates);
        assertFalse(candidates.isEmpty());
        assertEquals(2, candidates.size()); // pair1 有2个候选配对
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
        Group group1 = new Group(pairList1, FoodPreference.VEGGIE, Course.APPETIZER, pair1);

        List<Pair> pairList2 = new ArrayList<>();
        pairList2.add(new Pair(new Participant("01be5c1f-4aa1-458d-a530-b1c109ffbb55", "Person3", FoodPreference.VEGAN, 22, Gender.MALE, new Kitchen(KitchenExists.YES, 0, 8.681372017093311, 50.58207942)),
                new Participant("117ee996-14d3-44e8-8bcb-eb2d29fddda5", "Personx1", FoodPreference.VEGAN, 25, Gender.MALE, new Kitchen(KitchenExists.YES, 0, 8.681372017093311, 50.58207942)),FoodPreference.VEGAN,false));
        pairList2.add(new Pair(new Participant("ab81bb52-28b6-47dc-8d54-8d7c42ceaea1", "Personx2", FoodPreference.NONE, 24, Gender.FEMALE, new Kitchen(KitchenExists.YES, 1, 8.683278559866123, 50.58156255986612)),
                new Participant("01c1372d-d120-4459-9b65-39d56d1ad430", "Person4", FoodPreference.VEGGIE, 23, Gender.MALE, new Kitchen(KitchenExists.YES, 1, 8.683278559866123, 50.58156255986612)),FoodPreference.VEGGIE,false));
        pairList1.add(new Pair(new Participant("04b46884-c678-450a-a38e-9087bb67bf97", "Person7", FoodPreference.VEGGIE, 25, Gender.FEMALE, new Kitchen(KitchenExists.YES, 2, 8.661605134221313, 50.57631493422131)),
                new Participant("c9fb104a-dd47-43c2-9714-e483839c1941", "Personx3", FoodPreference.VEGGIE, 21, Gender.FEMALE, new Kitchen(KitchenExists.YES, 2, 8.661605134221313, 50.57631493422131)), FoodPreference.VEGGIE, false));
        Group group2 = new Group(pairList2, FoodPreference.VEGAN, Course.MAIN, pair1);

        List<Pair> pairList3 = new ArrayList<>();
        pairList2.add(new Pair(new Participant("01be5c1f-4aa1-458d-a530-b1c109ffbb55", "Person3", FoodPreference.VEGAN, 22, Gender.MALE, new Kitchen(KitchenExists.YES, 0, 8.681372017093311, 50.58207942)),
                new Participant("117ee996-14d3-44e8-8bcb-eb2d29fddda5", "Personx1", FoodPreference.VEGAN, 25, Gender.MALE, new Kitchen(KitchenExists.YES, 0, 8.681372017093311, 50.58207942)),FoodPreference.VEGAN,false));
        pairList2.add(new Pair(new Participant("ab81bb52-28b6-47dc-8d54-8d7c42ceaea1", "Personx2", FoodPreference.NONE, 24, Gender.FEMALE, new Kitchen(KitchenExists.YES, 1, 8.683278559866123, 50.58156255986612)),
                new Participant("01c1372d-d120-4459-9b65-39d56d1ad430", "Person4", FoodPreference.VEGGIE, 23, Gender.MALE, new Kitchen(KitchenExists.YES, 1, 8.683278559866123, 50.58156255986612)),FoodPreference.VEGGIE,false));
        pairList1.add(new Pair(new Participant("04b46884-c678-450a-a38e-9087bb67bf97", "Person7", FoodPreference.VEGGIE, 25, Gender.FEMALE, new Kitchen(KitchenExists.YES, 2, 8.661605134221313, 50.57631493422131)),
                new Participant("c9fb104a-dd47-43c2-9714-e483839c1941", "Personx3", FoodPreference.VEGGIE, 21, Gender.FEMALE, new Kitchen(KitchenExists.YES, 2, 8.661605134221313, 50.57631493422131)), FoodPreference.VEGGIE, false));
        Group group3 = new Group(pairList3, FoodPreference.MEAT, Course.DESSERT, pair1);

        spinfoodEvent.getGroups().add(group1);
        spinfoodEvent.getGroups().add(group2);
        spinfoodEvent.getGroups().add(group3);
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
     * Tests the removal of groups with fewer or more than three pairs.
     * It verifies that only groups with exactly three pairs remain after invoking the method.
     */

    @Test
    public void testRemoveUnfinishedGroups() {
        Group groupWithThreePairs = new Group(null,null,null,null);
        groupWithThreePairs.getGroupPairs().addAll(Arrays.asList(new Pair(null,null,null,false), new Pair(null,null,null,false), new Pair(null,null,null,false)));
        Group groupWithTwoPairs = new Group(null,null,null,null);
        groupWithTwoPairs.getGroupPairs().addAll(Arrays.asList(new Pair(null,null,null,false), new Pair(null,null,null,false)));
        Group groupWithFourPairs = new Group(null,null,null, null);
        groupWithFourPairs.getGroupPairs().addAll(Arrays.asList(new Pair(null,null,null,false), new Pair(null,null,null,false), new Pair(null,null,null,false), new Pair(null,null,null,false)));

        spinfoodEvent.getGroups().add(groupWithThreePairs);
        spinfoodEvent.getGroups().add(groupWithTwoPairs);
        spinfoodEvent.getGroups().add(groupWithFourPairs);

        spinfoodEvent.removeUnfinishedGroups();

        assertTrue(spinfoodEvent.getGroups().contains(groupWithThreePairs), "Group with three pairs should remain.");
        assertEquals(1, spinfoodEvent.getGroups().size(), "Only one group with exactly three pairs should remain.");
    }

    /**
     * Tests the counting of kitchen usage based on whether pairs have used the kitchen.
     * It verifies that the kitchen usage count is accurate based on the cooking status of pairs.
     */
    @Test
    public void testGetKitchenUsage() {
        pair1.setHasCooked(false);
        pair2.setHasCooked(false);
        pair3.setHasCooked(false);

        pair1.setHasCooked(true);
        pair2.setHasCooked(true);

        Kitchen kitchen0 = pair1.getParticipant1().getKitchen();
        Kitchen kitchen1 = pair2.getParticipant1().getKitchen();
        Kitchen kitchen2 = pair3.getParticipant1().getKitchen();

        int usageKitchen0 = spinfoodEvent.getKitchenUsage(kitchen0);
        int usageKitchen1 = spinfoodEvent.getKitchenUsage(kitchen1);
        int usageKitchen2 = spinfoodEvent.getKitchenUsage(kitchen2);

        assertEquals(1, usageKitchen0, "Kitchen 0 should have been used 1 time.");
        assertEquals(1, usageKitchen1, "Kitchen 1 should have been used 1 time.");
        assertEquals(0, usageKitchen2, "Kitchen 2 should not have been used.");
    }

    /**
     * Tests the creation of meal groups based on a specified course.
     * It checks that groups are created with exactly three pairs each and assigns them to the specified course.
     */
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
     * Tests finding the kitchen owner pair in a group for the DESSERT course.
     * The test verifies that the nearest kitchen to the after-dinner party location is selected as the kitchen owner for the DESSERT course.
     */
    @Test
    public void testFindKitchenOwnerPairInGroupForDessertCourse() {
        Group group = new Group(null, null, Course.DESSERT, null);
        group.setGroupPairs(Arrays.asList(pair1, pair2, pair3));  // Using the setter to set group pairs

        assertNotNull(group.getGroupPairs(), "Group pairs should not be null after setting.");
        assertEquals(3, group.getGroupPairs().size(), "Group should have exactly three pairs.");

        Pair kitchenOwner = spinfoodEvent.findKitchenOwnerPairInGroup(group);

        assertNotNull(kitchenOwner, "A kitchen owner should be identified.");
        assertEquals(pair3, kitchenOwner, "The closest kitchen owner for DESSERT should be selected.");
        assertTrue(kitchenOwner.hasCooked(), "The kitchen owner should be marked as having cooked.");
    }

    /**
     * Tests finding the kitchen owner pair in a group for the APPETIZER course.
     * The test verifies that the furthest kitchen from the after-dinner party location is selected as the kitchen owner for the APPETIZER course.
     */
    @Test
    public void testFindKitchenOwnerPairInGroupForAppetizerCourse() {
        Group group = new Group(null, null, Course.APPETIZER, null);
        group.setGroupPairs(Arrays.asList(pair1, pair2, pair3));  // Using the setter to set group pairs

        assertNotNull(group.getGroupPairs(), "Group pairs should not be null after setting.");
        assertEquals(3, group.getGroupPairs().size(), "Group should have exactly three pairs.");

        Pair kitchenOwner = spinfoodEvent.findKitchenOwnerPairInGroup(group);

        assertNotNull(kitchenOwner, "A kitchen owner should be identified.");
        assertEquals(pair1, kitchenOwner, "The furthest kitchen owner for APPETIZER should be selected.");
        assertTrue(kitchenOwner.hasCooked(), "The kitchen owner should be marked as having cooked.");
    }

}