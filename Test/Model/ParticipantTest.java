package Model;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ParticipantTest {

    @Test
    void setCancelledStoresTheFlag() {
        Participant participant = new Participant("1", "Ada", FoodPreference.NONE, 30, Gender.FEMALE, null);
        assertFalse(participant.isCancelled());
        participant.setCancelled(true);
        assertTrue(participant.isCancelled());
        participant.setCancelled(false);
        assertFalse(participant.isCancelled());
    }
}
