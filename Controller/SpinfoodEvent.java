import java.io.BufferedWriter;
import java.io.FileWriter;
import java.io.IOException;
import java.util.*;
import java.util.stream.Collectors;
import java.util.stream.Stream;

/**
 * Represents the SpinFood Event where participants can be registered and organized into pairs and groups.
 * This class can read input data, process it to create Participant objects,
 * and organize them into pairs and groups.
 */

public class SpinfoodEvent {
    private List<Participant> participants;
    private List<Kitchen> kitchens;
    private List<Pair> pairs;
    private List<Group> groups;
    private final Location afterDinnerPartyLocation;

    public SpinfoodEvent(Location location) {
        this.participants = new ArrayList<>();
        this.kitchens = new ArrayList<>();
        this.pairs = new ArrayList<>();
        this.groups = new ArrayList<>();
        this.afterDinnerPartyLocation = location;
    }

    public List<Participant> getParticipants() {
        return participants;
    }

    public void setParticipants(List<Participant> participants) {
        this.participants = participants;
    }

    public List<Kitchen> getKitchens() {
        return kitchens;
    }

    public void setKitchens(List<Kitchen> kitchens) {
        this.kitchens = kitchens;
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
     * This function takes in parameters of a potential new kitchen and compares with the existing kitchens list.
     * If a kitchen with the same story, longitude and latitude exists already, the function returns this kitchen object.
     * @param story story of the potential new kitchen
     * @param longitude longitude of the potential new kitchen
     * @param latitude latitude of the potential new kitchen
     * @return the kitchen object if the same kitchen already exists; null if no kitchen is found
     */
    public Kitchen findExistingKitchen(Integer story, Double longitude, Double latitude) {
        Kitchen tempKitchen = null;
        for (Kitchen kitchen : kitchens) {
            if (kitchen.getStory().equals(story)
                    && kitchen.getLocation().getLongitude().equals(longitude)
                    && kitchen.getLocation().getLatitude().equals(latitude)) {
                tempKitchen = kitchen;
            }
        }
        return tempKitchen;
    }

    /**
     * This function reads strings from List<List<String>>, parse them into desired data objects
     * and create appropriate 'Participant' objects
     * as well as 'Pair' objects (if 2 participants are registered as a pair).
     * @param inputList is designated to be the output from function 'readCsv(String filepath)'.
     *                  The outer list should contain entries of all registrations.
     *                  The inner list should contain attribute values (stored as Strings) of each registration.
     */
    public void createInitialParticipantsAndPairs(List<List<String>> inputList) {
        for (List<String> sublist : inputList) {
            // each registration should at least contain the first 7 columns up to Kitchen (yes/no/maybe)
            // first column (index 0) contains only entry number, and is not needed
            String id = sublist.get(1);
            String name = sublist.get(2);
            FoodPreference foodPreference = FoodPreference.valueOf(sublist.get(3).toUpperCase());
            Integer age = (int) Double.parseDouble(sublist.get(4));
            Gender gender = Gender.valueOf(sublist.get(5).toUpperCase());
            KitchenExists kitchenExists = KitchenExists.valueOf(sublist.get(6).toUpperCase());
            Integer kitchenStory = null;
            Double kitchenLongitude = null;
            Double kitchenLatitude = null;

            // if the registration only contains the first 7 columns, create participant with the provided attributes only
            // if there are more attributs to read, continue reading more columns
            if (sublist.size() > 7) {
                if (sublist.get(7).isEmpty())
                    kitchenStory = 0;
                else
                    kitchenStory = (int) Double.parseDouble(sublist.get(7));
            }
            if (sublist.size() > 8) {
                kitchenLongitude = Double.parseDouble(sublist.get(8));
                kitchenLatitude = Double.parseDouble(sublist.get(9));
            }

            // create the first participant object with all the available attributes
            Participant participant1 = new Participant(id, name, foodPreference, age, gender, null);

            // if the participant defines the registered kitchen as unavailable ("NO"), the kitchen object of the participant stays null.
            if (!kitchenExists.equals(KitchenExists.NO)) {
                // if the kitchen is available ("YES"/"MAYBE"), find if a duplicated kitchen already exists.
                // use the same kitchen object if duplication is found
                Kitchen kitchen = findExistingKitchen(kitchenStory, kitchenLongitude, kitchenLatitude);
                if (kitchen == null){
                    kitchen = new Kitchen(kitchenExists, kitchenStory, kitchenLongitude, kitchenLatitude);
                    this.kitchens.add(kitchen);
                }
                participant1.setKitchen(kitchen);
            }
            this.participants.add(participant1);

            // read the attributes of the 2nd participant, if available
            if (sublist.size() == 14) {
                String id2 = sublist.get(10);
                String name2 = sublist.get(11);
                Integer age2 = (int) Double.parseDouble(sublist.get(12));
                Gender gender2 = Gender.valueOf(sublist.get(13).toUpperCase());
                Participant participant2 = new Participant(id2, name2, foodPreference, age2, gender2, null); // registered kitchen will be only linked to the first participant
                this.participants.add(participant2);
                // the 2 participants form a pair upon registration
                // & participant 1 owns the kitchen (Spezifikation Seite 5: die Küche nur der ersten Person zugeordnet)
                Pair pair = new Pair(participant1, participant2, foodPreference, false);
                pair.setRegisteredAsPair(true);
                this.pairs.add(pair);
            }
        }
    }

    /**
     * Finds participants who do not belong to any pair.
     * @return the list of all participants in the event who are not found in this.pairs yet.
     */
    public List<Participant> findParticipantsWithoutPartner() {
        List<Participant> participantsWithoutPartner = new ArrayList<>();
        for (Participant participant : this.participants) {
            boolean found = false;
            for (Pair pair : this.pairs) {
                if ((pair.getParticipants().get(0).equals(participant))
                        || (pair.getParticipants().get(1).equals(participant)) ){
                    found = true;
                    continue;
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
    public List<Participant> findParticipantsWithPartner() {
        List<Participant> participantsWithPartner = new ArrayList<>();
        for (Participant participant : this.participants) {
            boolean found = false;
            for (Pair pair : this.pairs) {
                if ((pair.getParticipants().get(0).equals(participant))
                        || (pair.getParticipants().get(1).equals(participant)) ) {
                    found = true;
                    continue;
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
    private List<Participant> findParticipantsWithSpecificKitchenExists(List<Participant> participants, KitchenExists kitchenExists) {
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
    private List<Participant> removeMatchedParticipants(List<Participant> inputList) {
        for (Participant participant : this.findParticipantsWithPartner())
            if (inputList.contains(participant))
                inputList.remove(participant);
        return inputList;
    }

    /**
     * Find a list of valid candidates for a given participant. Valid means the potential matching is not forbidden in the specification.
     * Forbidden matching includes
     * - matching with oneself,
     * - MEAT with VEGGIE/VEGAN,
     * - same address/house upon registration.
     * @param participant an input participant who is looking for candidates as partner
     * @param listOfParticipants an input list of participants - potential candidates for the input participant
     * @return an extracted list of participants, which contain only valid candidates for the input participant
     */
    private List<Participant> findValidCandidates(Participant participant, List<Participant> listOfParticipants) {
        List<Participant> result = new ArrayList<>();
        for (Participant p : listOfParticipants) {
            if (participant.equals(p)) // a participant should not be paired with himself
                continue;
            boolean valid = true;
            if (((participant.getFoodPreference().equals(FoodPreference.MEAT)) // criteria 6.1
                    && ((p.getFoodPreference().equals(FoodPreference.VEGAN)) || (p.getFoodPreference().equals(FoodPreference.VEGGIE))))
                    || ((p.getFoodPreference().equals(FoodPreference.MEAT))
                    && ((participant.getFoodPreference().equals(FoodPreference.VEGAN)) || (participant.getFoodPreference().equals(FoodPreference.VEGGIE)))))
                valid = false;
            if ((participant.getKitchen() != null) && (p.getKitchen() != null)
                    && (participant.getKitchen().equals(p.getKitchen()))) // criteria 6.5 same address (kitchen) is not allowed
                valid = false;
            if (valid)
                result.add(p);
        }
        return result;
    }

    /**
     * Find participants who have the specified food preference.
     * @param participants an input list of participants
     * @param foodPreference a given food preference
     * @return filtered input list which contains participants who have the given food preference only.
     */
    private List<Participant> findParticipantsWithSameFoodPreference(List<Participant> participants, FoodPreference foodPreference) {
        List<Participant> result = new ArrayList<>();
        for (Participant p : participants) {
            if (p.getFoodPreference() == foodPreference)
                result.add(p);
        }
        return result;
    }

    /**
     * Find participants who have the specified age group.
     * @param participants an input list of participants
     * @param ageGroup a given age group
     * @return filtered input list which contains participants who have the given age group only.
     */
    private List<Participant> findParticipantsWithSameAgeGroup(List<Participant> participants, int ageGroup) {
        List<Participant> result = new ArrayList<>();
        for (Participant p : participants) {
            if (p.getAgeGroup() == ageGroup)
                result.add(p);
        }
        return result;
    }

    /**
     * Find participants who have the specified gender.
     * @param participants an input list of participants
     * @param gender a given gender
     * @return filtered input list which contains participants who have the given gender only.
     */
    private List<Participant> findParticipantsWithSameGender(List<Participant> participants, Gender gender) {
        List<Participant> result = new ArrayList<>();
        for (Participant p : participants) {
            if (p.getGender() == gender)
                result.add(p);
        }
        return result;
    }


    /**
     * For a given participant, sort the candidates according to food preference.
     * @param participant an input participant
     * @param candidates the list of candidates for the participant
     * @return a sorted list of candidates with favourable food preference first.
     */
    private List<Participant> sortParticipantsBySameFoodPreferenceFirst(Participant participant, List<Participant> candidates) {
        FoodPreference participantPreference = participant.getFoodPreference();
        Comparator<Participant> comparator = (p1, p2) -> {
            int priority1 = getFoodPreferencePriority(participantPreference, p1.getFoodPreference());
            int priority2 = getFoodPreferencePriority(participantPreference, p2.getFoodPreference());
            return Integer.compare(priority1, priority2);
        };
        return candidates.stream()
                .sorted(comparator)
                .collect(Collectors.toList());
    }

    /**
     * Assists the method sortParticipantsBySameFoodPreferenceFirst to assign the priority of food preferences
     * @param participantPreference the food preference of the participant
     * @param candidatePreference the food preference of
     * @return the priority of the candidate (1/2/3/4) based on the participant's and the candidate's food preference.
     */
    private int getFoodPreferencePriority(FoodPreference participantPreference, FoodPreference candidatePreference) {
        Map<FoodPreference, Integer> priorityMap = new HashMap<>();
        switch (participantPreference) {
            case MEAT:
                priorityMap.put(FoodPreference.MEAT, 1);
                priorityMap.put(FoodPreference.NONE, 2);
                priorityMap.put(FoodPreference.VEGGIE, 3);
                priorityMap.put(FoodPreference.VEGAN, 4);
                break;
            case NONE:
                priorityMap.put(FoodPreference.NONE, 1);
                priorityMap.put(FoodPreference.MEAT, 2);
                priorityMap.put(FoodPreference.VEGGIE, 3);
                priorityMap.put(FoodPreference.VEGAN, 4);
                break;
            case VEGGIE:
                priorityMap.put(FoodPreference.VEGGIE, 1);
                priorityMap.put(FoodPreference.VEGAN, 2);
                priorityMap.put(FoodPreference.NONE, 3);
                priorityMap.put(FoodPreference.MEAT, 4);
                break;
            case VEGAN:
                priorityMap.put(FoodPreference.VEGAN, 1);
                priorityMap.put(FoodPreference.VEGGIE, 2);
                priorityMap.put(FoodPreference.NONE, 3);
                priorityMap.put(FoodPreference.MEAT, 4);
                break;
        }
        return priorityMap.getOrDefault(candidatePreference, Integer.MAX_VALUE);
    }

    /**
     * For a given participant, sort the candidates according to age group.
     * @param participant an input participant
     * @param listOfParticipants the list of candidates for the participant
     * @return a sorted list of candidates with favourable age group first.
     */
    private List<Participant> sortParticipantsBySameAgeGroupFirst(Participant participant, List<Participant> listOfParticipants) {
        List<Participant> result = new ArrayList<>(listOfParticipants);
        result.sort(Comparator.comparingInt(p -> Math.abs(p.getAgeGroup() - participant.getAgeGroup())));
        return result;
    }

    /**
     * For a given participant, sort the candidates according to gender.
     * @param participant an input participant
     * @param listOfParticipants the list of candidates for the participant
     * @return a sorted list of candidates with different gender first.
     */
    private List<Participant> sortParticipantsByDifferentGenderFirst(Participant participant, List<Participant> listOfParticipants) {
        List<Participant> sameGender = new ArrayList<>();
        List<Participant> differentGender = new ArrayList<>();
        for (Participant p : listOfParticipants) {
            if (participant.getGender().equals(p.getGender()))
                sameGender.add(p);
            else
                differentGender.add(p);
        }
        return Stream.concat(differentGender.stream(), sameGender.stream()).collect(Collectors.toList());
    }


    /**
     * Find the food preference of the pair when two participants are matched together based on criteria 6.1 in specification.
     * @param participant1 the first participant
     * @param participant2 the second participant
     * @return food preference for the pair
     */
    private FoodPreference findPairFoodPreference(Participant participant1, Participant participant2) {
        if (participant1.getFoodPreference().equals(participant2.getFoodPreference()))
            return participant1.getFoodPreference();
        else if ((participant1.getFoodPreference().equals(FoodPreference.MEAT)) || (participant2.getFoodPreference().equals(FoodPreference.MEAT))) {
            return FoodPreference.MEAT;
        } else if ((participant1.getFoodPreference().equals(FoodPreference.NONE)) || (participant2.getFoodPreference().equals(FoodPreference.NONE)))  {
            return FoodPreference.NONE;
        } else
            return FoodPreference.VEGAN;
    }

    /**
     * Calculates the air distance between two locations.
     * @param location1 first given location
     * @param location2 second given location
     * @return euclidian distance between location1 and location2
     */
    private Double findDistance(Location location1, Location location2) {
        return Math.sqrt((location2.getLatitude() - location1.getLatitude()) * (location2.getLatitude() - location1.getLatitude())
                + (location2.getLongitude() - location1.getLongitude()) * (location2.getLongitude() - location1.getLongitude()));
    }

    /**
     * The dominant method to start creating pairs for the event, which extracts all participants without partner
     * and classifies the participants into groups depending on the existence of kitchen.
     * There should be only 1 parameter for each priority (1/2/3).
     * @param foodPreference the priority for food preference
     * @param ageDifference the priority for age difference
     * @param genderDiversity the priority for gender diversity
     */
    public void createPairs(int foodPreference, int ageDifference, int genderDiversity) {
        final List<Participant> participantsWithoutPartner = this.findParticipantsWithoutPartner();
        System.out.println("Number of participants without partner: " + participantsWithoutPartner.size());

        // since a kitchen is essential for a pair, we start with classifying participants with/has maybe/without kitchen
        List<Participant> participantsWithYesKitchen = findParticipantsWithSpecificKitchenExists(participantsWithoutPartner, KitchenExists.YES);
        List<Participant> participantsWithMaybeKitchen = findParticipantsWithSpecificKitchenExists(participantsWithoutPartner, KitchenExists.MAYBE);
        List<Participant> participantsWithNoKitchen = findParticipantsWithSpecificKitchenExists(participantsWithoutPartner, KitchenExists.NO);

        if (foodPreference == 1) {
            System.out.println("\nPRIORITY 1: FOOD PREFERENCE");
        } else if (ageDifference == 1) {
            System.out.println("\nPRIORITY 1: AGE DIFFERENCE FIRST");
        } else if (genderDiversity == 1) {
            System.out.println("\nPRIORITY 1: GENDER DIVERSITY FIRST");
        }

        // criteria 6.3: avoid waste of kitchens => we match those who have kitchen with those who do not have kitchen, if possible
        System.out.println("\nYes kitchen with No kitchen (Must meet priority 1 preference):");
        handlePairMatchingWithPreference(participantsWithYesKitchen, participantsWithNoKitchen, foodPreference, ageDifference, genderDiversity, true);

        System.out.println("\nYes kitchen with Maybe kitchen (Must meet priority 1 preference):");
        handlePairMatchingWithPreference(participantsWithYesKitchen, participantsWithMaybeKitchen, foodPreference, ageDifference, genderDiversity, true);

        System.out.println("\nYes kitchen with Yes kitchen (Must meet priority 1 preference):");
        handlePairMatchingWithPreference(participantsWithYesKitchen, participantsWithYesKitchen, foodPreference, ageDifference, genderDiversity, true);

        System.out.println("\nMaybe kitchen with NO kitchen (Must meet priority 1 preference):");
        handlePairMatchingWithPreference(participantsWithMaybeKitchen, participantsWithNoKitchen, foodPreference, ageDifference, genderDiversity, true);

        System.out.println("\nMaybe kitchen with Maybe kitchen (Must meet priority 1 preference):");
        handlePairMatchingWithPreference(participantsWithMaybeKitchen, participantsWithMaybeKitchen, foodPreference, ageDifference, genderDiversity, true);

        System.out.println("\nYes kitchen with NO kitchen:");
        handlePairMatchingWithPreference(participantsWithYesKitchen, participantsWithNoKitchen, foodPreference, ageDifference, genderDiversity, false);

        System.out.println("\nYes kitchen with Maybe kitchen:");
        handlePairMatchingWithPreference(participantsWithYesKitchen, participantsWithMaybeKitchen, foodPreference, ageDifference, genderDiversity, false);

        System.out.println("\nYes kitchen with Yes kitchen:");
        handlePairMatchingWithPreference(participantsWithYesKitchen, participantsWithYesKitchen, foodPreference, ageDifference, genderDiversity, false);

        System.out.println("\nMaybe kitchen with NO kitchen:");
        handlePairMatchingWithPreference(participantsWithMaybeKitchen, participantsWithNoKitchen, foodPreference, ageDifference, genderDiversity, false);

        System.out.println("\nMaybe kitchen with Maybe kitchen:");
        handlePairMatchingWithPreference(participantsWithMaybeKitchen, participantsWithMaybeKitchen, foodPreference, ageDifference, genderDiversity, false);

        System.out.println("\nNumber of participants with partner: " + this.findParticipantsWithPartner().size());
        System.out.println("Number of participants without partner: " + this.findParticipantsWithoutPartner().size());
        System.out.println();
    }

    /**
     * An assisting method for the method createPairs, which forms pairs from participant lists 1 & 2 based on grouping and sorting.
     * @param participantList1 the first list of participants
     * @param participantList2 the second list of participants
     * @param foodPreference the priority for food preference
     * @param ageDifference the priority for age difference
     * @param genderDiversity the priority for gender diversity
     * @param restrictedToPriorityOnePreference if the matching is strictly restricted to the priority-1-preference
     */
    private void handlePairMatchingWithPreference(List<Participant> participantList1, List<Participant> participantList2,
                                                  int foodPreference,  int ageDifference, int genderDiversity, boolean restrictedToPriorityOnePreference) {
        participantList1 = removeMatchedParticipants(participantList1);
        participantList2 = removeMatchedParticipants(participantList2);
        List<List<Participant>> groups1 = new ArrayList<>();
        List<List<Participant>> groups2 = new ArrayList<>();

        if (restrictedToPriorityOnePreference) { // strict matching which priority 1 must be fulfilled
            if (foodPreference == 1) // criteria 6.1 & 6.6: we classify the groups further with food preference
                for (FoodPreference preference : FoodPreference.values()) {
                    groups1.add(findParticipantsWithSameFoodPreference(participantList1, preference));
                    groups2.add(findParticipantsWithSameFoodPreference(participantList2, preference));
                }
            if (ageDifference == 1) // criteria 6.7
                for (int i = 0; i < 9; i++) {
                    groups1.add(findParticipantsWithSameAgeGroup(participantList1, i));
                    groups2.add(findParticipantsWithSameAgeGroup(participantList2, i));
                }
            if (genderDiversity == 1) {// criteria 6.8
                groups1.add(findParticipantsWithSameGender(participantList1, Gender.FEMALE));
                groups2.add(Stream.concat(
                                findParticipantsWithSameGender(participantList2, Gender.MALE).stream(),
                                findParticipantsWithSameGender(participantList2, Gender.OTHER).stream())
                        .toList());
                groups1.add(Stream.concat(
                        findParticipantsWithSameGender(participantList1, Gender.MALE).stream(),
                        findParticipantsWithSameGender(participantList1, Gender.OTHER).stream())
                        .toList());
                groups2.add(findParticipantsWithSameGender(participantList2, Gender.FEMALE));
            }
        } else { // relaxed matching which priority 1 can be violated
            groups1.add(participantList1);
            groups2.add(participantList2);
        }

        for (int j = 0; j < groups1.size(); j++) {
            for (Participant participant : groups1.get(j)) {
                if (this.findParticipantsWithPartner().contains(participant)) // skip if participant belongs to a pair already
                    continue;
                Integer kitchenOwner = 1;
                List<Participant> candidates = findValidCandidates(participant, groups2.get(j));
                candidates = removeMatchedParticipants(candidates);
                for (int i = 0; i < Math.min(candidates.size(),5); i++) {
                    System.out.println("Candidate "+ (i+1) + ": "
                            + candidates.get(i).getName() + " "
                            + candidates.get(i).getFoodPreference() + " "
                            + candidates.get(i).getAge() + " "
                            + candidates.get(i).getGender());
                }
                if (foodPreference < ageDifference && foodPreference < genderDiversity) {
                    if (ageDifference < genderDiversity) {
                        candidates = sortParticipantsByDifferentGenderFirst(participant, candidates);
                        candidates = sortParticipantsBySameAgeGroupFirst(participant, candidates);
                    } else {
                        candidates = sortParticipantsBySameAgeGroupFirst(participant, candidates);
                        candidates = sortParticipantsByDifferentGenderFirst(participant, candidates);
                    }
                    if (!restrictedToPriorityOnePreference) // if restricted, the candidates would already contain those with same food preference only, no need to sort
                        candidates = sortParticipantsBySameFoodPreferenceFirst(participant, candidates);

                } else if (ageDifference < foodPreference && ageDifference < genderDiversity) {
                    if (foodPreference < genderDiversity) {
                        candidates = sortParticipantsByDifferentGenderFirst(participant, candidates);
                        candidates = sortParticipantsBySameFoodPreferenceFirst(participant, candidates);
                    } else {
                        candidates = sortParticipantsBySameFoodPreferenceFirst(participant, candidates);
                        candidates = sortParticipantsByDifferentGenderFirst(participant, candidates);
                    }
                    if (!restrictedToPriorityOnePreference)
                        candidates = sortParticipantsBySameAgeGroupFirst(participant, candidates);

                } else {
                    if (foodPreference < ageDifference) {
                        candidates = sortParticipantsBySameAgeGroupFirst(participant, candidates);
                        candidates = sortParticipantsBySameFoodPreferenceFirst(participant, candidates);
                    } else {
                        candidates = sortParticipantsBySameFoodPreferenceFirst(participant, candidates);
                        candidates = sortParticipantsBySameAgeGroupFirst(participant, candidates);
                    }
                    if (!restrictedToPriorityOnePreference)
                        candidates = sortParticipantsByDifferentGenderFirst(participant, candidates);
                }

                Participant partner = null;
                if (candidates.size() > 0) partner = candidates.get(0);

                if (partner != null) {
                    if (partner.getKitchen() != null) // criteria 6.3
                        if (findDistance(partner.getKitchen().getLocation(), afterDinnerPartyLocation)
                                < findDistance(participant.getKitchen().getLocation(), afterDinnerPartyLocation))
                            kitchenOwner = 2;
                    System.out.println("participant : " + participant.getName() + " " + participant.getFoodPreference() + " " + participant.getAge() + " " + participant.getGender() + " " + participant.getKitchen().getExists());
                    System.out.println("matched with: " + partner.getName() + " " + partner.getFoodPreference() + " " + partner.getAge() + " " + partner.getGender() + " " + partner.getKitchen());
                    System.out.println();
                    this.pairs.add(new Pair(participant, partner, findPairFoodPreference(participant, partner), kitchenOwner==2));
                }

            }
        }

    }

    /**
     * Displays the metrics of all the pairs (Pärchenkennzahlen).
     */
    public void showMetricsOfPairs() {
        System.out.println("\n====================Metrics of Pairs=====================");
        System.out.println(" Number of Pairs: " + this.pairs.size());
        System.out.println(" Number of Successors(Nachrückende): " + this.findParticipantsWithoutPartner().size());
        double sumFemaleProportion = 0.0;
        int sumAgeDifference = 0;
        int sumFoodPreferenceDifference = 0;
        for (Pair pair : this.pairs) {
            int countFemale = 0;
            if (pair.getParticipant1().getGender() == Gender.FEMALE) countFemale++;
            if (pair.getParticipant2().getGender() == Gender.FEMALE) countFemale++;
            sumFemaleProportion += (double) countFemale/2;
            sumAgeDifference += Math.abs(pair.getParticipant1().getAgeGroup() - pair.getParticipant2().getAgeGroup());
            sumFoodPreferenceDifference += Math.abs(pair.getParticipant1().getFoodPreferenceValue() - pair.getParticipant2().getFoodPreferenceValue());
        }
        System.out.println(" Average Gender Diversity: " + (double) sumFemaleProportion/this.pairs.size());
        System.out.println(" Average Age Difference: " + (double) sumAgeDifference/this.pairs.size());
        System.out.println(" Average Food Preference deviation: " + (double) sumFoodPreferenceDifference/this.pairs.size());

        System.out.println("\n ---Only those created by algorithm---");
        List<Pair> pairList = new ArrayList<>();
        for (Pair pair : this.pairs)
            if (!pair.isRegisteredAsPair())
                pairList.add(pair);
        System.out.println(" Number of Pairs created by algorithm: " + pairList.size());

        sumFemaleProportion = 0.0;
        sumAgeDifference = 0;
        sumFoodPreferenceDifference = 0;
        for (Pair pair : pairList) {
            int countFemale = 0;
            if (pair.getParticipant1().getGender() == Gender.FEMALE) countFemale++;
            if (pair.getParticipant2().getGender() == Gender.FEMALE) countFemale++;
            sumFemaleProportion += (double) countFemale/2;
            sumAgeDifference += Math.abs(pair.getParticipant1().getAgeGroup() - pair.getParticipant2().getAgeGroup());
            sumFoodPreferenceDifference += Math.abs(pair.getParticipant1().getFoodPreferenceValue() - pair.getParticipant2().getFoodPreferenceValue());
        }
        System.out.println(" Average Gender Diversity: " + (double) sumFemaleProportion/pairList.size());
        System.out.println(" Average Age Difference: " + (double) sumAgeDifference/pairList.size());
        System.out.println(" Average Food Preference deviation: " + (double) sumFoodPreferenceDifference/pairList.size());
        System.out.println("=========================================================\n");
    }

    /**
     * Assigns numbers for the pairs.
     */
    public void numberThePairs() {
        for (int i = 0; i < this.pairs.size(); i++) {
            pairs.get(i).setNumber(i+1);
        }
    }

    /**
     * Writes the results to a csv file for milestone 2.
     * @param filepath the given filepath to write the file.
     */
    public void writeCsvMilestone2(String filepath) {
        try {
            BufferedWriter bw = new BufferedWriter(new FileWriter(filepath));
            StringBuilder content = new StringBuilder();
            for (Pair pair:this.pairs) {
                content.append(pair.getParticipant1().getName()).append(",");
//                content.append(pair.getParticipant1().getFoodPreferenceValue()).append(","); // for checking only
//                content.append(pair.getParticipant1().getAgeGroup()).append(","); // for checking only
//                content.append(pair.getParticipant1().getGender()).append(","); // for checking only
                content.append(pair.getParticipant2().getName()).append(",");
//                content.append(pair.getParticipant2().getFoodPreferenceValue()).append(","); // for checking only
//                content.append(pair.getParticipant2().getAgeGroup()).append(","); // for checking only
//                content.append(pair.getParticipant2().getGender()).append(","); // for checking only
                content.append(pair.isRegisteredAsPair()).append(",");
                content.append(pair.getKitchenLocation().getLongitude()).append(",");
                content.append(pair.getKitchenLocation().getLatitude()).append(",");
                content.append(pair.getFoodPreference()).append(",");
                content.append(pair.getNumber()).append(",");
                // TODO: add group numbers for appetizer, main & dessert
                content.append(pair.getKitchenOwner()).append("\n");
            }
            bw.write(content.toString());
            bw.flush();
        } catch (IOException e) {
            throw new RuntimeException("IO Exception.");
        }
    }
    public Integer getKitchenUsage(Kitchen kitchen) {
        Integer result = 0;
        for (Pair pair : this.pairs) {
            if (kitchen.equals(pair.getKitchen()))
                result = result + 1;
        }
        return result;
    }

    public List<Pair> findPairsWithGroupsForAppetizer() {
        List<Pair> pairsWithGroupsForAppetizer = new ArrayList<>();
        for (Pair pair : this.pairs) {
            boolean found = false;
            for (Group group : this.groups) {
                if(group.getCourse() == Course.APPETIZER){
                    if ((group.getPairs().get(0).equals(pair))
                        || (group.getPairs().get(1).equals(pair))
                            || (group.getPairs().get(2).equals(pair))) {
                        found = true;
                        continue;
                    }
                }
            }
            if (found) pairsWithGroupsForAppetizer.add(pair);
        }
        return pairsWithGroupsForAppetizer;
    }
    public List<Pair> findPairsWithGroupsForMainCourse() {
        List<Pair> pairsWithGroupsForMainCourse = new ArrayList<>();
        for (Pair pair : this.pairs) {
            boolean found = false;
            for (Group group : this.groups) {
                if(group.getCourse() == Course.MAIN){
                    if ((group.getPairs().get(0).equals(pair))
                            || (group.getPairs().get(1).equals(pair))
                                || (group.getPairs().get(2).equals(pair))) {
                        found = true;
                        continue;
                    }
                }
            }
            if (found) pairsWithGroupsForMainCourse.add(pair);
        }
        return pairsWithGroupsForMainCourse;
    }
    public List<Pair> findPairsWithGroupsForDessert() {
        List<Pair> pairsWithGroupsForDessert = new ArrayList<>();
        for (Pair pair : this.pairs) {
            boolean found = false;
            for (Group group : this.groups) {
                if(group.getCourse() == Course.DESSERT){
                    if ((group.getPairs().get(0).equals(pair))
                            || (group.getPairs().get(1).equals(pair))
                                || (group.getPairs().get(2).equals(pair))) {
                        found = true;
                        continue;
                    }
                }
            }
            if (found) pairsWithGroupsForDessert.add(pair);
        }
        return pairsWithGroupsForDessert;
    }
    public List<Pair> findPairsWithoutGroupsForAppetizer() {
        List<Pair> pairsWithoutGroupsForAppetizer = new ArrayList<>();
        for (Pair pair : this.pairs) {
            boolean found = false;
            for (Group group : this.groups) {
                if(group.getCourse() == Course.APPETIZER){
                    if ((group.getPairs().get(0).equals(pair))
                            || (group.getPairs().get(1).equals(pair))
                                || (group.getPairs().get(2).equals(pair))) {
                        found = true;
                        continue;
                    }
                }
            }
            if (!found) pairsWithoutGroupsForAppetizer.add(pair);
        }
        return pairsWithoutGroupsForAppetizer;
    }
    public List<Pair> findPairsWithoutGroupsForMainCourse() {
        List<Pair> pairsWithoutGroupsForMainCourse = new ArrayList<>();
        for (Pair pair : this.pairs) {
            boolean found = false;
            for (Group group : this.groups) {
                if(group.getCourse() == Course.MAIN){
                    if ((group.getPairs().get(0).equals(pair))
                            || (group.getPairs().get(1).equals(pair))
                                || (group.getPairs().get(2).equals(pair))) {
                        found = true;
                        continue;
                    }
                }
            }
            if (!found) pairsWithoutGroupsForMainCourse.add(pair);
        }
        return pairsWithoutGroupsForMainCourse;
    }
    public List<Pair> findPairsWithoutGroupsForDessert() {
        List<Pair> pairsWithoutGroupsForDessert = new ArrayList<>();
        for (Pair pair : this.pairs) {
            boolean found = false;
            for (Group group : this.groups) {
                if(group.getCourse() == Course.DESSERT) {
                    if (group.getPairs().contains(pair)) {
                        found = true;
                        continue;
                    }
                }
            }
            if (!found) pairsWithoutGroupsForDessert.add(pair);
        }
        return pairsWithoutGroupsForDessert;
    }

    public List<Pair> alreadySaw(Pair pair) {
        List<Pair> alreadySaw = new ArrayList<>();
        for (Group group : this.groups) {
            if(group.getPair1().equals(pair)){
                alreadySaw.add(group.getPair2());
                alreadySaw.add(group.getPair3());
            }
            if(group.getPair2().equals(pair)){
                alreadySaw.add(group.getPair3());
                alreadySaw.add(group.getPair1());
            }
            if(group.getPair3().equals(pair)){
                alreadySaw.add(group.getPair1());
                alreadySaw.add(group.getPair2());
            }
        }
        return alreadySaw;
    }
    private List<Pair> findValidCandidatesForGroups(Pair pair, List<Pair> listOfPairs) {
        List<Pair> result = new ArrayList<>();
        for (Pair p : listOfPairs) {
            if (pair.equals(p))
                continue;
            boolean valid = true;
            if (((pair.getFoodPreference().equals(FoodPreference.MEAT)) // criteria 6.1
                    && ((p.getFoodPreference().equals(FoodPreference.VEGAN)) || (p.getFoodPreference().equals(FoodPreference.VEGGIE))))
                    || ((p.getFoodPreference().equals(FoodPreference.MEAT))
                    && ((pair.getFoodPreference().equals(FoodPreference.VEGAN)) || (pair.getFoodPreference().equals(FoodPreference.VEGGIE)))))
                valid = false;
            if(alreadySaw(pair).contains(p)) {
                valid = false;
            }
            if(getKitchenUsage(pair.getKitchen()) >= 3) {
                valid = false;
            }
            if (valid)
                result.add(p);
        }
        return result;
    }
    private List<Pair> findPairsWithSameFoodPreference(List<Pair> pairs, FoodPreference foodPreference) {
        List<Pair> result = new ArrayList<>();
        for (Pair p : pairs) {
            if (p.getFoodPreference() == foodPreference)
                result.add(p);
        }
        return result;
    }
    private List<Pair> sortPairsBySameFoodPreferenceFirst(Pair pair, List<Pair> candidates) {
        FoodPreference pairFoodPreference = pair.getFoodPreference();
        Comparator<Pair> comparator = (p1, p2) -> {
            int priority1 = getFoodPreferencePriority(pairFoodPreference, p1.getFoodPreference());
            int priority2 = getFoodPreferencePriority(pairFoodPreference, p2.getFoodPreference());
            return Integer.compare(priority1, priority2);
        };
        return candidates.stream()
                .sorted(comparator)
                .collect(Collectors.toList());
    }
    private FoodPreference findGroupFoodPreference(Pair pair1, Pair pair2, Pair pair3) {
        if (pair1.getFoodPreference().equals(pair2.getFoodPreference()) && pair2.getFoodPreference().equals(pair3.getFoodPreference()))
            return pair1.getFoodPreference();
        else if ((pair1.getFoodPreference().equals(FoodPreference.MEAT)) || (pair2.getFoodPreference().equals(FoodPreference.MEAT)) || (pair3.getFoodPreference().equals(FoodPreference.MEAT))) {
            return FoodPreference.MEAT;
        } else if ((pair1.getFoodPreference().equals(FoodPreference.NONE)) || (pair2.getFoodPreference().equals(FoodPreference.NONE)) || (pair3.getFoodPreference().equals(FoodPreference.NONE)))  {
            return FoodPreference.NONE;
        } else
            return FoodPreference.VEGAN;
    }

    private List<Pair> createVeganPairsList() {
        List<Pair> veganPairs = new ArrayList<>();
        for(Pair pair : this.pairs) {
            if(pair.getFoodPreference().equals(FoodPreference.VEGAN)) {
                    veganPairs.add(pair);
            }
        }
        return veganPairs;
    }
    private List<Pair> createVeggiePairsList() {
        List<Pair> veggiePairs = new ArrayList<>();
        for(Pair pair : this.pairs) {
            if(pair.getFoodPreference().equals(FoodPreference.VEGGIE)) {
                veggiePairs.add(pair);
            }
        }
        return veggiePairs;
    }
    private List<Pair> createMeatPairsList() {
        List<Pair> meatPairs = new ArrayList<>();
        for(Pair pair : this.pairs) {
            if(pair.getFoodPreference().equals(FoodPreference.MEAT)) {
                meatPairs.add(pair);
            }
        }
        return meatPairs;
    }
    private List<Pair> createNonePairsList() {
        List<Pair> nonePairs = new ArrayList<>();
        for(Pair pair : this.pairs) {
            if(pair.getFoodPreference().equals(FoodPreference.NONE)) {
                nonePairs.add(pair);
            }
        }
        return nonePairs;
    }
    private List<List<Pair>> createVeganClusters() {
        List<List<Pair>> veganClusters = new ArrayList<>();
        int chunkSize = 9;
        for (int i = 0; i < createVeganPairsList().size(); i += chunkSize) {
            veganClusters.add(createVeganPairsList().subList(i, Math.min(i + chunkSize, createVeganPairsList().size())));
        }
        return veganClusters;
    }
    private List<List<Pair>> createVeggieClusters() {
        List<List<Pair>> veggieClusters = new ArrayList<>();
        int chunkSize = 9;
        for (int i = 0; i < createVeggiePairsList().size(); i += chunkSize) {
            veggieClusters.add(createVeggiePairsList().subList(i, Math.min(i + chunkSize, createVeggiePairsList().size())));
        }
        return veggieClusters;
    }
    private List<List<Pair>> createMeatClusters() {
        List<List<Pair>> meatClusters = new ArrayList<>();
        int chunkSize = 9;
        for (int i = 0; i < createMeatPairsList().size(); i += chunkSize) {
            meatClusters.add(createMeatPairsList().subList(i, Math.min(i + chunkSize, createMeatPairsList().size())));
        }
        return meatClusters;
    }
    public List<Group> createGroupsForAppetizer(List<Pair> pairs) {
        List<Group> appetizerGroups = new ArrayList<>();
        List<Pair> availablePairs = findPairsWithoutGroupsForAppetizer();
        while (!availablePairs.isEmpty()) {
            Group group = new Group(null, null, null, null, Course.APPETIZER);
            Pair firstPair = availablePairs.remove(0);
            group.getPairs().add(firstPair);


            List<Pair> validCandidates = findValidCandidatesForGroups(firstPair, availablePairs);

            for (Pair nextPair : new ArrayList<>(validCandidates)) {
                if (group.getPairs().size() < 3) {
                    group.getPairs().add(nextPair);
                    availablePairs.remove(nextPair);
                    validCandidates = findValidCandidatesForGroups(nextPair, validCandidates);
                }
            }
            if (group.getPairs().size() == 3) {
                groups.add(group);
                appetizerGroups.add(group);
            }

        }
        return appetizerGroups;
    }
    public List<Group> createGroupsForMainCourse(List<Pair> pairs) {
        List<Group> mainCourseGroups = new ArrayList<>();
        List<Pair> availablePairs = findPairsWithoutGroupsForMainCourse();
        while (!availablePairs.isEmpty()) {
            Group group = new Group(null, null, null, null, Course.MAIN);
            Pair firstPair = availablePairs.remove(0);
            group.getPairs().add(firstPair);


            List<Pair> validCandidates = findValidCandidatesForGroups(firstPair, availablePairs);

            for (Pair nextPair : new ArrayList<>(validCandidates)) {
                if (group.getPairs().size() < 3) {
                    group.getPairs().add(nextPair);
                    availablePairs.remove(nextPair);
                    validCandidates = findValidCandidatesForGroups(nextPair, validCandidates);
                }
            }
            if (group.getPairs().size() == 3) {
                groups.add(group);
                mainCourseGroups.add(group);
            }

        }
        return mainCourseGroups;
    }
    public List<Group> createGroupsForDessert(List<Pair> pairs) {
        List<Group> dessertGroups = new ArrayList<>();
        List<Pair> availablePairs = findPairsWithoutGroupsForDessert();
        while (!availablePairs.isEmpty()) {
            Group group = new Group(null, null, null, null, Course.DESSERT);
            Pair firstPair = availablePairs.remove(0);
            group.getPairs().add(firstPair);


            List<Pair> validCandidates = findValidCandidatesForGroups(firstPair, availablePairs);

            for (Pair nextPair : new ArrayList<>(validCandidates)) {
                if (group.getPairs().size() < 3) {
                    group.getPairs().add(nextPair);
                    availablePairs.remove(nextPair);
                    validCandidates = findValidCandidatesForGroups(nextPair, validCandidates);
                }
            }
            if (group.getPairs().size() == 3) {
                groups.add(group);
                dessertGroups.add(group);
            }

        }
        return dessertGroups;
    }



}
