import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/**
 * Represents the SpinFood Event where participants can be registered and organized into pairs and groups.
 * This class can read input data, process it to create Participant objects,
 * and organize them into pairs and groups.
 */

public class SpinfoodEvent {
    private List<Participant> participants;
    private List<Pair> pairs;
    private List<Group> groups;
    // afterDinnerPartyLocation: Klasse "Location" erstellen?

    public SpinfoodEvent() {
        this.participants = new ArrayList<>();
        this.pairs = new ArrayList<>();
        this.groups = new ArrayList<>();
    }

    public List<Participant> getParticipants() {
        return participants;
    }

    public void setParticipants(List<Participant> participants) {
        this.participants = participants;
    }

    public List<Pair> getPairs() {
        return pairs;
    }

    public void setPairs(List<Pair> pairs) {
        this.pairs = pairs;
    }

    public List<Group> getGroups() {
        return groups;
    }

    public void setGroups(List<Group> groups) {
        this.groups = groups;
    }

    /**
     * This function reads strings from List<List<String>>, parse them into desired data objects
     * and create appropriate 'Participant' objects
     * as well as 'Pair' objects (if 2 participants are registered as a pair).
     * @param inputList is designated to be the output from function 'readCsv(String filepath)'.
     *                  The outer list should contain entries of all registrations.
     *                  The inner list should contain attribute values (stored as Strings) of each registration.
     */
    public void start(List<List<String>> inputList) {
        for (List<String> sublist:inputList) {
            // each registration should at least contain the first 7 columns up to Kitchen (yes/no/maybe)
            // first column (index 0) contains only entry number, and is not needed
            String id1 = sublist.get(1);
            String name1 = sublist.get(2);
            FoodPreference foodPreference = FoodPreference.valueOf(sublist.get(3).toUpperCase());
            Integer age1 = (int) Double.parseDouble(sublist.get(4));
            Gender gender1 = Gender.valueOf(sublist.get(5).toUpperCase());
            KitchenExists kitchenExists = KitchenExists.valueOf(sublist.get(6).toUpperCase());

            // if the registration only contains the first 7 columns, create participant with the provided attributes only
            if (sublist.size() <= 7) {
                this.participants.add(new Participant(id1,name1,foodPreference,age1,gender1,kitchenExists,null,null,null));
            } else {

                // if the registration contains more than 7 attributes, continue to read, then create participant
                Integer kitchenStory = null;
                if (!sublist.get(7).isEmpty()) kitchenStory = (int) Double.parseDouble(sublist.get(7));
                if (sublist.size() == 8) {
                    this.participants.add(new Participant(id1,name1,foodPreference,age1,gender1,kitchenExists,kitchenStory,null,null));
                } else {

                    // if the registration contains more than 8 attributes, continue to read, then create participant
                    Double kitchenLongitude = Double.parseDouble(sublist.get(8));
                    Double kitchenLatitude = Double.parseDouble(sublist.get(9));
                    if (sublist.size() <= 10) {
                        this.participants.add(new Participant(id1,name1,foodPreference,age1,gender1,kitchenExists,kitchenStory,kitchenLongitude,kitchenLatitude));
                    } else if (sublist.size() == 14) {

                        // if the registration contains 14 attributes, a pair is registered, continue to read information of the 2nd participant in the registration
                        String id2 = sublist.get(10);
                        String name2 = sublist.get(11);
                        Integer age2 = (int) Double.parseDouble(sublist.get(12));
                        Gender gender2 = Gender.valueOf(sublist.get(13).toUpperCase());
                        // create the two participants separately, add them to participant list and add them as a pair
                        Participant participant1 = new Participant(id1,name1,foodPreference,age1,gender1,kitchenExists,kitchenStory,kitchenLongitude,kitchenLatitude);
                        Participant participant2 = new Participant(id2,name2,foodPreference,age2,gender2,KitchenExists.NO,null,null,null);
                        this.participants.add(participant1);
                        this.participants.add(participant2);
                        this.pairs.add(new Pair(Arrays.asList(participant1,participant2)));
                    }
                }
            }

        }
    }

    // Methode to Create Pairs
    // das brauchen wir nicht, einfach Konstruktur nutzen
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
