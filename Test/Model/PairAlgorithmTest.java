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


    /**
     * Tests the sorting of participants by their food preference similarity to a given participant.
     * Ensures that participants with the same food preference as the reference participant
     * are prioritized first in the sorted list.
     */

    @Test
    public void testSortParticipantsBySameFoodPreferenceFirst_SamePreference() {
        Kitchen kitchen1 = new Kitchen(KitchenExists.YES, 1, 0.0, 0.0);
        Kitchen kitchen2 = new Kitchen(KitchenExists.YES, 2, 1.0, 1.0);

        // Arrange
        Participant participant = new Participant("001", "Participant", FoodPreference.VEGAN, 25, Gender.MALE, kitchen1);

        List<Participant> candidates = new ArrayList<>();
        candidates.add(new Participant("002", "Candidate1", FoodPreference.VEGAN, 30, Gender.FEMALE, kitchen1));
        candidates.add(new Participant("003", "Candidate2", FoodPreference.MEAT, 20, Gender.MALE, kitchen2));
        candidates.add(new Participant("004", "Candidate3", FoodPreference.VEGGIE, 28, Gender.FEMALE, kitchen1));

        // Act
        List<Participant> sortedList = PairAlgorithm.sortParticipantsBySameFoodPreferenceFirst(participant, candidates);

        // Assert
        assertEquals("Candidate1", sortedList.get(0).getName());
        assertEquals("Candidate3", sortedList.get(1).getName());
        assertEquals("Candidate2", sortedList.get(2).getName());
    }


    @Test
    public void testSortParticipantsBySameFoodPreferenceFirst_EmptyList() {
        Kitchen kitchen1 = new Kitchen(KitchenExists.YES, 1, 0.0, 0.0);
        // Arrange
        Participant participant = new Participant("001", "Participant", FoodPreference.VEGGIE, 27, Gender.MALE, kitchen1);
        List<Participant> candidates = new ArrayList<>();
        // Act
        List<Participant> sortedList = PairAlgorithm.sortParticipantsBySameFoodPreferenceFirst(participant, candidates);
        // Assert
        assertTrue(sortedList.isEmpty());
    }

    /**
     * Test to ensure priority is correctly assigned when participant prefers MEAT.
     */
    @Test
    public void shouldAssignPriority_MeatPreference() {
        FoodPreference participantPreference = FoodPreference.MEAT;

        assertEquals(1, PairAlgorithm.getFoodPreferencePriority(participantPreference, FoodPreference.MEAT));
        assertEquals(2, PairAlgorithm.getFoodPreferencePriority(participantPreference, FoodPreference.NONE));
        assertEquals(3, PairAlgorithm.getFoodPreferencePriority(participantPreference, FoodPreference.VEGGIE));
        assertEquals(4, PairAlgorithm.getFoodPreferencePriority(participantPreference, FoodPreference.VEGAN));
    }

    /**
     * Test to ensure priority is correctly assigned when participant prefers NONE.
     */
    @Test
    public void shouldAssignPriority_NonePreference() {
        FoodPreference participantPreference = FoodPreference.NONE;

        assertEquals(1, PairAlgorithm.getFoodPreferencePriority(participantPreference, FoodPreference.NONE));
        assertEquals(2, PairAlgorithm.getFoodPreferencePriority(participantPreference, FoodPreference.MEAT));
        assertEquals(3, PairAlgorithm.getFoodPreferencePriority(participantPreference, FoodPreference.VEGGIE));
        assertEquals(4, PairAlgorithm.getFoodPreferencePriority(participantPreference, FoodPreference.VEGAN));
    }

    /**
     * Test to ensure priority is correctly assigned when participant prefers VEGGIE.
     */
    @Test
    public void shouldAssignPriority_VeggiePreference() {
        FoodPreference participantPreference = FoodPreference.VEGGIE;

        assertEquals(1, PairAlgorithm.getFoodPreferencePriority(participantPreference, FoodPreference.VEGGIE));
        assertEquals(2, PairAlgorithm.getFoodPreferencePriority(participantPreference, FoodPreference.VEGAN));
        assertEquals(3, PairAlgorithm.getFoodPreferencePriority(participantPreference, FoodPreference.NONE));
        assertEquals(4, PairAlgorithm.getFoodPreferencePriority(participantPreference, FoodPreference.MEAT));
    }

    /**
     * Test to ensure priority is correctly assigned when participant prefers VEGAN.
     */
    @Test
    public void shouldAssignPriority_VeganPreference() {
        FoodPreference participantPreference = FoodPreference.VEGAN;

        assertEquals(1, PairAlgorithm.getFoodPreferencePriority(participantPreference, FoodPreference.VEGAN));
        assertEquals(2, PairAlgorithm.getFoodPreferencePriority(participantPreference, FoodPreference.VEGGIE));
        assertEquals(3, PairAlgorithm.getFoodPreferencePriority(participantPreference, FoodPreference.NONE));
        assertEquals(4, PairAlgorithm.getFoodPreferencePriority(participantPreference, FoodPreference.MEAT));
    }



    /**
     * Test to ensure default priority is correctly assigned when candidate preference is null.
     */
    @Test
    public void shouldAssignDefaultPriority_NullCandidatePreference() {
        FoodPreference participantPreference = FoodPreference.VEGAN;

        assertEquals(Integer.MAX_VALUE, PairAlgorithm.getFoodPreferencePriority(participantPreference, null));
    }

    /**
     * Test when both participants have the same food preference.
     */
    @Test
    public void testSameFoodPreference() {
        Kitchen kitchen1 = new Kitchen(KitchenExists.YES, 1, 0.0, 0.0);
        Kitchen kitchen2 = new Kitchen(KitchenExists.YES, 2, 1.0, 1.0);

        Participant participant1 = new Participant("1", "Alice", FoodPreference.VEGAN, 25, Gender.FEMALE,kitchen1);
        Participant participant2 = new Participant("2", "Bob", FoodPreference.VEGAN, 30, Gender.MALE, kitchen2);

        assertEquals(FoodPreference.VEGAN, PairAlgorithm.findPairFoodPreference(participant1, participant2));
    }

    /**
     * Test when one participant prefers MEAT.
     */
    @Test
    public void testMeatPreference() {
        Kitchen kitchen1 = new Kitchen(KitchenExists.YES, 1, 0.0, 0.0);
        Kitchen kitchen2 = new Kitchen(KitchenExists.YES, 2, 1.0, 1.0);

        Participant participant1 = new Participant("1", "Alice", FoodPreference.MEAT, 25, Gender.FEMALE, kitchen1);
        Participant participant2 = new Participant("2", "Bob", FoodPreference.VEGAN, 30, Gender.MALE, kitchen2);

        assertEquals(FoodPreference.MEAT, PairAlgorithm.findPairFoodPreference(participant1, participant2));
    }

    /**
     * Test when one participant prefers NONE.
     */
    @Test
    public void testNonePreference() {
        Kitchen kitchen1 = new Kitchen(KitchenExists.YES, 1, 0.0, 0.0);
        Kitchen kitchen2 = new Kitchen(KitchenExists.YES, 2, 1.0, 1.0);

        Participant participant1 = new Participant("1", "Alice", FoodPreference.NONE, 25, Gender.FEMALE, kitchen1);
        Participant participant2 = new Participant("2", "Bob", FoodPreference.VEGAN, 30, Gender.MALE, kitchen2);

        assertEquals(FoodPreference.NONE, PairAlgorithm.findPairFoodPreference(participant1, participant2));
    }

    /**
     * Test when both participants prefer MEAT.
     */
    @Test
    public void testBothMeatPreference() {
        Kitchen kitchen1 = new Kitchen(KitchenExists.YES, 1, 0.0, 0.0);
        Kitchen kitchen2 = new Kitchen(KitchenExists.YES, 2, 1.0, 1.0);

        Participant participant1 = new Participant("1", "Alice", FoodPreference.MEAT, 25, Gender.FEMALE, kitchen1);
        Participant participant2 = new Participant("2", "Bob", FoodPreference.MEAT, 30, Gender.MALE, kitchen2);

        assertEquals(FoodPreference.MEAT, PairAlgorithm.findPairFoodPreference(participant1, participant2));
    }

    /**
     * Test when one participant prefers VEGAN and the other prefers NONE.
     */
    @Test
    public void testVeganAndNonePreference() {
        Kitchen kitchen1 = new Kitchen(KitchenExists.YES, 1, 0.0, 0.0);
        Kitchen kitchen2 = new Kitchen(KitchenExists.YES, 2, 1.0, 1.0);

        Participant participant1 = new Participant("1", "Alice", FoodPreference.VEGAN, 25, Gender.FEMALE, kitchen1);
        Participant participant2 = new Participant("2", "Bob", FoodPreference.VEGAN, 30, Gender.MALE, kitchen2);

        assertEquals(FoodPreference.VEGAN, PairAlgorithm.findPairFoodPreference(participant1, participant2));
    }

    /**
     * Test to verify sorting by age group and then by different gender when foodPreference < ageDifference.
     */
    @Test
    public void testSortByAgeAndDifferentGender() {
        Kitchen kitchen1 = new Kitchen(KitchenExists.YES, 1, 0.0, 0.0);
        Kitchen kitchen2 = new Kitchen(KitchenExists.YES, 2, 1.0, 1.0);
        Kitchen kitchen3 = new Kitchen(KitchenExists.YES, 3, 2.0, 2.0);


        // Create test participants
        Participant participant = new Participant("1", "Alice", FoodPreference.VEGAN, 25, Gender.FEMALE, kitchen1);
        List<Participant> candidates = Arrays.asList(
                new Participant("2", "Bob", FoodPreference.VEGGIE, 30, Gender.MALE, kitchen2),
                new Participant("3", "Charlie", FoodPreference.MEAT, 22, Gender.MALE, kitchen3)
        );

        // Call the method under test
        List<Participant> sortedCandidates = PairAlgorithm.sortByBestCandidates(1, 2, 3, false, participant, candidates);

        // Assert that candidates are sorted by age group and then by different gender
        assertEquals("2", sortedCandidates.get(0).getId()); //  Bob is the youngest
        assertEquals("3", sortedCandidates.get(1).getId()); // Charlie is older
    }


    /**
     * Test to verify sorting by age group and then by same food preference when foodPreference < genderDiversity.
     */
    @Test
    public void testSortByAgeAndSameFoodPreference() {
        Kitchen kitchen1 = new Kitchen(KitchenExists.YES, 1, 0.0, 0.0);
        Kitchen kitchen2 = new Kitchen(KitchenExists.YES, 2, 1.0, 1.0);
        Kitchen kitchen3 = new Kitchen(KitchenExists.YES, 3, 2.0, 2.0);


        // Create test participants
        Participant participant = new Participant("1", "Alice", FoodPreference.VEGAN, 25, Gender.FEMALE, kitchen1);
        List<Participant> candidates = Arrays.asList(
                new Participant("2", "Bob", FoodPreference.VEGAN, 30, Gender.MALE, kitchen2),
                new Participant("3", "Charlie", FoodPreference.MEAT, 22, Gender.MALE, kitchen3)
        );

        // Call the method under test
        List<Participant> sortedCandidates = PairAlgorithm.sortByBestCandidates(1, 3, 2, false, participant, candidates);

        // Assert that candidates are sorted by age group and then by same food preference
        assertEquals("2", sortedCandidates.get(0).getId()); // Bob has the same food preference (VEGAN)
        assertEquals("3", sortedCandidates.get(1).getId()); // Charlie has a different food preference (MEAT)
    }

    /**
     * Test to verify sorting when foodPreference < ageDifference && foodPreference < genderDiversity.
     */
    @Test
    public void testSortByFoodPrefLessAgeDiffAndGenderDiff() {
        Kitchen kitchen1 = new Kitchen(KitchenExists.YES, 1, 0.0, 0.0);
        Kitchen kitchen2 = new Kitchen(KitchenExists.YES, 2, 1.0, 1.0);
        Kitchen kitchen3 = new Kitchen(KitchenExists.YES, 3, 2.0, 2.0);
        // Create test participants
        Participant participant = new Participant("1", "Alice", FoodPreference.VEGAN, 25, Gender.FEMALE, kitchen1);
        List<Participant> candidates = Arrays.asList(
                new Participant("2", "Bob", FoodPreference.MEAT, 27, Gender.MALE, kitchen2),
                new Participant("3", "Charlie", FoodPreference.NONE, 22, Gender.MALE, kitchen3)
        );

        // Call the method under test
        List<Participant> sortedCandidates = PairAlgorithm.sortByBestCandidates(1, 2, 3, false, participant, candidates);

        // Assert that candidates are sorted correctly
        assertEquals("3", sortedCandidates.get(0).getId()); // Bob has different gender (MALE)
        assertEquals("2", sortedCandidates.get(1).getId()); // Charlie has different gender (MALE)
    }

    /**
     * Test to verify sorting when ageDifference < foodPreference && ageDifference < genderDiversity.
     */
    @Test
    public void testSortByAgeDiffLessFoodPrefAndGenderDiff() {
        Kitchen kitchen1 = new Kitchen(KitchenExists.YES, 1, 0.0, 0.0);
        Kitchen kitchen2 = new Kitchen(KitchenExists.YES, 2, 1.0, 1.0);
        Kitchen kitchen3 = new Kitchen(KitchenExists.YES, 3, 2.0, 2.0);

        // Create test participants
        Participant participant = new Participant("1", "Alice", FoodPreference.NONE, 30, Gender.FEMALE, kitchen1);
        List<Participant> candidates = Arrays.asList(
                new Participant("2", "Bob", FoodPreference.VEGAN, 32, Gender.MALE, kitchen2),
                new Participant("3", "Charlie", FoodPreference.NONE, 29, Gender.MALE, kitchen3)
        );

        // Call the method under test
        List<Participant> sortedCandidates = PairAlgorithm.sortByBestCandidates(2, 1, 3, false, participant, candidates);

        // Assert that candidates are sorted correctly
        assertEquals("3", sortedCandidates.get(0).getId()); // Charlie has same food preference (NONE)
        assertEquals("2", sortedCandidates.get(1).getId()); // Bob has different gender (MALE)
    }

    /**
     * Test to verify sorting when foodPreference < ageDifference.
     */
    @Test
    public void testSortByFoodPrefLessAgeDiff() {
        Kitchen kitchen1 = new Kitchen(KitchenExists.YES, 1, 0.0, 0.0);
        Kitchen kitchen2 = new Kitchen(KitchenExists.YES, 2, 1.0, 1.0);
        Kitchen kitchen3 = new Kitchen(KitchenExists.YES, 3, 2.0, 2.0);

        // Create test participants
        Participant participant = new Participant("1", "Alice", FoodPreference.MEAT, 25, Gender.FEMALE, kitchen1);
        List<Participant> candidates = Arrays.asList(
                new Participant("2", "Bob", FoodPreference.NONE, 27, Gender.MALE, kitchen2),
                new Participant("3", "Charlie", FoodPreference.VEGAN, 30, Gender.MALE,kitchen3)
        );

        // Call the method under test
        List<Participant> sortedCandidates = PairAlgorithm.sortByBestCandidates(1, 3, 2, false, participant, candidates);

        // Assert that candidates are sorted correctly
        assertEquals("3", sortedCandidates.get(1).getId()); // Charlie has same food preference (VEGAN)
        assertEquals("2", sortedCandidates.get(0).getId()); // Bob has different gender (MALE)
    }

    /**
     * Test to verify sorting in the default else block.
     */
    @Test
    public void testSortByDefault() {
        Kitchen kitchen1 = new Kitchen(KitchenExists.YES, 1, 0.0, 0.0);
        Kitchen kitchen2 = new Kitchen(KitchenExists.YES, 2, 1.0, 1.0);
        Kitchen kitchen3 = new Kitchen(KitchenExists.YES, 3, 2.0, 2.0);

        // Create test participants
        Participant participant = new Participant("1", "Alice", FoodPreference.VEGAN, 25, Gender.FEMALE, kitchen1);
        List<Participant> candidates = Arrays.asList(
                new Participant("2", "Bob", FoodPreference.NONE, 27, Gender.MALE, kitchen2),
                new Participant("3", "Charlie", FoodPreference.MEAT, 30, Gender.MALE, kitchen3)
        );

        // Call the method under test
        List<Participant> sortedCandidates = PairAlgorithm.sortByBestCandidates(3, 2, 1, false, participant, candidates);

        // Assert that candidates are sorted correctly
        assertEquals("3", sortedCandidates.get(1).getId()); // Charlie has different gender (MALE)
        assertEquals("2", sortedCandidates.get(0).getId()); // Bob has different gender (MALE)
    }
}
