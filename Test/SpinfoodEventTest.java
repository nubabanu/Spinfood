import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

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
        inputList.add(Arrays.asList("0", "004670cb-47f5-40a4-87d8-5276c18616ec", "Person1", "veggie", "21", "male", "maybe", "3.0", "8.673368271555807", "50.5941282715558"));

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
        inputList.add(Arrays.asList("0", "004670cb-47f5-40a4-87d8-5276c18616ec", "Person1", "veggie", "21", "male", "maybe", "3.0", "8.673368271555807", "50.5941282715558"));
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
        inputList.add(Arrays.asList("0", "004670cb-47f5-40a4-87d8-5276c18616ec", "Person1", "veggie", "21", "male", "maybe", "3.0", "8.673368271555807", "50.5941282715558"));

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
}