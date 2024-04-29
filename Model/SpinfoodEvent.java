import java.util.ArrayList;
import java.util.List;

public class SpinfoodEvent {
    private List<Participant> participants;
    private List<Pair> pairs;
    private List<Group> groups;

    public SpinfoodEvent(List<Participant> participants) {
        this.participants = participants;
        this.pairs = new ArrayList<>();
        this.groups = new ArrayList<>();
    }



    // Methode to Create Pairs
    /** das brauchen wir nicht, einfach Konstruktur nutzen*/
//    public void createPairs() {
//        for (int i = 0; i < participants.size(); i++) {
//            Participant participant1 = participants.get(i);
//            for (int j = i + 1; j < participants.size(); j++) {
//                Participant participant2 = participants.get(j);
//                if (isValidPair(participant1, participant2)) {
//                    pairs.add(new Pair(participant1, participant2));
//                }
//            }
//        }
//    }
// isgültigPair : überprüft alles//////////////////****************

    // Methode zur Überprüfung, ob ein Paar gültig ist
//    private boolean isValidPair(Participant participant1, Participant participant2) {
//        // Überprüfung der Essensvorlieben
//        if (participant1.getFoodPreference() == FoodPreference.MEAT && participant2.getFoodPreference() == FoodPreference.VEGAN) {
//            // Fleischliebhaber und Veganer sollten kein Paar bilden
//            return false;
//        }
//        if (participant1.getFoodPreference() == FoodPreference.VEGAN && participant2.getFoodPreference() == FoodPreference.MEAT) {
//            // Fleischliebhaber und Veganer sollten kein Paar bilden
//            return false;
//        }
//
//        // Überprüfung des Wohnorts
//        if (participant1.getKitchenStory().equals(participant2.getKitchenStory())) {
//            // Teilnehmer sollten nicht im selben Haus wohnen
//            return false;
//        }
//
//        // Wenn alle Bedingungen erfüllt sind, ist das Paar gültig
//        return true;
//    }




    // Methode to createGroups
//    public void createGroups() {
//        // Annahme: wie have created our pairs
//        int numPairs = pairs.size();
//        for (int i = 0; i < numPairs; i += 3) {
//            List<Pair> groupPairs = new ArrayList<>();
//            for (int j = i; j < i + 3 && j < numPairs; j++) {
//                groupPairs.add(pairs.get(j));
//            }
//            groups.add(new Group(groupPairs));
//        }
//    }
}
