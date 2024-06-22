package Model;

import java.util.ArrayList;
import java.util.List;

public class PairAlgorithm {

    /**
     * Finds participants who do not belong to any pair.
     * @return the list of all participants in the event who are not found in this.pairs yet.
     */
    public static List<Participant> findParticipantsWithoutPartner(List<Participant> participants, List<Pair> pairs) {
        List<Participant> participantsWithoutPartner = new ArrayList<>();
        for (Participant participant : participants) {
            boolean found = false;
            for (Pair pair : pairs) {
                if ((pair.getParticipants().get(0).equals(participant))
                        || (pair.getParticipants().get(1).equals(participant))) {
                    found = true;
                    break;
                }
            }
            if (!found) participantsWithoutPartner.add(participant);
        }
        return participantsWithoutPartner;
    }

    /**
     * Finds participants who belong to a pair already.
     * @return the list of all participants in the event who are found in this.pairs.
     */
    public static List<Participant> findParticipantsWithPartner(List<Participant> participants, List<Pair> pairs) {
        List<Participant> participantsWithPartner = new ArrayList<>();
        for (Participant participant : participants) {
            boolean found = false;
            for (Pair pair : pairs) {
                if ((pair.getParticipants().get(0).equals(participant))
                        || (pair.getParticipants().get(1).equals(participant))) {
                    found = true;
                    break;
                }
            }
            if (found) participantsWithPartner.add(participant);
        }
        return participantsWithPartner;
    }

    /**
     * Find all participants from a given list who registered in the event with specified KitchenExists.
     * @param participants an input list of participants
     * @return filtered input list, with only those participants who match the input KitchenExists remaining.
     */
    public static List<Participant> findParticipantsWithSpecificKitchenExists(List<Participant> participants, KitchenExists kitchenExists) {
        List<Participant> result = new ArrayList<>();
        for (Participant participant : participants) {
            if (kitchenExists == KitchenExists.YES || kitchenExists == KitchenExists.MAYBE) {
                if (participant.getKitchen() != null && participant.getKitchen().getExists() == kitchenExists)
                    result.add(participant);
            } else {
                if (participant.getKitchen() == null)
                    result.add(participant);
            }
        }
        return result;
    }

    /**
     * Find all participants from a given list who do not have a partner yet.
     * @param inputList an input list of participants
     * @return filtered input list, with participants who already have a partner removed.
     */
    public static List<Participant> removeMatchedParticipants(List<Participant> inputList, List<Pair> pairs) {
        List<Participant> participantsWithPartner = findParticipantsWithPartner(inputList, pairs);
        inputList.removeAll(participantsWithPartner);
        return inputList;
    }
}
