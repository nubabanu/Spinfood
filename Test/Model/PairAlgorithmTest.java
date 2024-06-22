package Model;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import static Model.PairAlgorithm.findParticipantsWithPartner;
import static Model.PairAlgorithm.findParticipantsWithoutPartner;
import static org.junit.jupiter.api.Assertions.*;

public class PairAlgorithmTest {
    private SpinfoodEvent spinfoodEvent;

    @BeforeEach
    public void setUp() {
        spinfoodEvent = new SpinfoodEvent(new Location(0.0, 0.0));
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

        List<Participant> participantsWithoutPartner = findParticipantsWithoutPartner(spinfoodEvent.getParticipants(), spinfoodEvent.getPairs());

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

        List<Participant> participantsWithPartner = findParticipantsWithPartner(spinfoodEvent.getParticipants(), spinfoodEvent.getPairs());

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

    // TODO: check if the pairs in the output pair list is valid
}
