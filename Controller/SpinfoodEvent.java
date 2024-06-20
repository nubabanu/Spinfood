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
    private List<Pair> nachrueckende;
    private final Location afterDinnerPartyLocation;

    public SpinfoodEvent(Location location) {
        this.participants = new ArrayList<>();
        this.kitchens = new ArrayList<>();
        this.pairs = new ArrayList<>();
        this.groups = new ArrayList<>();
        this.nachrueckende = new ArrayList<>();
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

    public List<Pair> getNachrueckende () { return nachrueckende;}
    public void setNachrueckende (List<Pair> nachrueckende) { this.nachrueckende = nachrueckende; }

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
    public void  createPairs(int foodPreference, int ageDifference, int genderDiversity) {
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
                content.append(pair.getParticipant1().getName()).append(";");
//                content.append(pair.getParticipant1().getFoodPreferenceValue()).append(","); // for checking only
//                content.append(pair.getParticipant1().getAgeGroup()).append(","); // for checking only
//                content.append(pair.getParticipant1().getGender()).append(","); // for checking only
                content.append(pair.getParticipant2().getName()).append(";");
//                content.append(pair.getParticipant2().getFoodPreferenceValue()).append(","); // for checking only
//                content.append(pair.getParticipant2().getAgeGroup()).append(","); // for checking only
//                content.append(pair.getParticipant2().getGender()).append(","); // for checking only
                content.append(pair.isRegisteredAsPair()).append(";");
                content.append(pair.getKitchenLocation().getLongitude()).append(";");
                content.append(pair.getKitchenLocation().getLatitude()).append(";");
                content.append(pair.getFoodPreference()).append(";");
                content.append(pair.getNumber()).append(";");
                Integer appetizerGroupNumber = null;
                Integer mainGroupNumber = null;
                Integer dessertGroupNumber = null;

                for (Group group : this.groups) {
                    if (group.getGroupPairs().contains(pair)) {
                        if (group.getCourse() == Course.APPETIZER) {
                            appetizerGroupNumber = group.getNumber();
                        } else if (group.getCourse() == Course.MAIN) {
                            mainGroupNumber = group.getNumber();
                        } else if (group.getCourse() == Course.DESSERT) {
                            dessertGroupNumber = group.getNumber();
                        }
                    }
                }

                content.append(appetizerGroupNumber != null ? appetizerGroupNumber : "").append(";");
                content.append(mainGroupNumber != null ? mainGroupNumber : "").append(";");
                content.append(dessertGroupNumber != null ? dessertGroupNumber : "").append(";");
                content.append(pair.getKitchenOwner()).append(";");


                for(Group group : groups) {
                    if(group.getKitchenOwner() != null && group.getKitchenOwner().equals(pair)) content.append(findWhichCourse(pair));
                }


                content.append("\n");
            }


            bw.write(content.toString());
            bw.flush();
        } catch (IOException e) {
            throw new RuntimeException("IO Exception.");
        }
    }


    /**
     * Calculates the number of times a specific kitchen is used by pairs.
     *
     * @param kitchen The kitchen to check usage for.
     * @return The number of times the specified kitchen is used.
     */
    public Integer getKitchenUsage(Kitchen kitchen) {
        Integer result = 0;
        for(Pair pair : pairs) {
            if(pair.hasCooked() && pair.getKitchen().equals(kitchen)) {
                result++;
            }
        }
        return result;
    }

    /**
     * Finds all pairs associated with the given course that are not part of any group.
     *
     *
     * @return A list of pairs that are not in any group but are taking the specified course.
     */
    public List<Pair> findPairsWithoutGroups() {
        List<Pair> pairsWithoutGroups = new ArrayList<>();
        for (Pair pair : this.pairs) {
            boolean found = false;
            for (Group group : this.groups) {
                    if ((group.getGroupPairs().contains(pair))){
                        found = true;
                    }
            }
            if (!found) pairsWithoutGroups.add(pair);
        }
        return pairsWithoutGroups;
    }

    public List<Pair> findPairsWithGroups() {
        List<Pair> pairsWithoutGroups = new ArrayList<>();
        for (Pair pair : this.pairs) {
            boolean found = false;
            for (Group group : this.groups) {
                if ((group.getGroupPairs().contains(pair))){
                    found = true;
                }
            }
            if (found) pairsWithoutGroups.add(pair);
        }
        return pairsWithoutGroups;
    }


    /**
     *  * Finds valid candidates for forming groups based on several criteria, including food preferences and kitchen usage.
     *
     * @param pair The pair to find candidates for.
     * @param listOfPairs A list of other pairs to consider as candidates.
     * @return A list of pairs that are valid candidates to form a group with the specified pair.
     */
    public List<Pair> findValidCandidatesForGroups(Pair pair, List<Pair> listOfPairs) {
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
            if (pair.getKitchen().equals(p.getKitchen())) {
                valid = false;
            }
            if (pair.getKitchenLocation().equals(p.getKitchenLocation())) {
                valid = false;
            }
            if (getKitchenUsage(p.getKitchen()) > 2) {
                valid = false;
            }
            if (kitchenCount(p.getKitchen()) > 2) {
                valid = false;
            }
            if (pair.getAgeGroup() - p.getAgeGroup() > 1) {
                valid = false;
            }
            if (valid)
                result.add(p);
        }
        return result;
    }


    public int kitchenCount(Kitchen kitchen) {
      int result = 0;
      for(Pair pair : pairs) {
          if(pair.getKitchen().getLocation().equals(kitchen.getLocation())) {
              result++;
          }
      }
      return result;
    }

    /**
     * Numbers each group sequentially starting from 1.
     * This method assigns a unique number to each group in the main group list,
     * starting at 1 and incrementing by 1 for each subsequent group.
     */
    public void numberTheGroups() {
        for (int i = 0; i < this.groups.size(); i++) {
            this.groups.get(i).setNumber(i + 1);
        }
    }

    /**
     * Determines the collective food preference for a group based on the food preferences of individual pairs.
     * The method checks the food preferences of three pairs and determines the group's food preference.
     * The precedence for determining the group preference is as follows:
     * - If any pair prefers vegan food, the group preference is set to VEGAN.
     * - If no pair prefers vegan but any pair prefers vegetarian food, the group preference is set to VEGGIE.
     * - Otherwise, the group preference defaults to MEAT.
     *
     * @param pair1 The first pair in the group.
     * @param pair2 The second pair in the group.
     * @param pair3 The third pair in the group.
     * @return The determined food preference for the group (VEGAN, VEGGIE, or MEAT).
     */
    public FoodPreference findGroupFoodPreference(Pair pair1, Pair pair2, Pair pair3) {
        if ((pair1.getFoodPreference().equals(FoodPreference.VEGAN)) || (pair2.getFoodPreference().equals(FoodPreference.VEGAN)) || (pair3.getFoodPreference().equals(FoodPreference.VEGAN))) {
            return FoodPreference.VEGAN;
        } else if ((pair1.getFoodPreference().equals(FoodPreference.VEGGIE)) || (pair2.getFoodPreference().equals(FoodPreference.VEGGIE)) || (pair3.getFoodPreference().equals(FoodPreference.VEGGIE)))  {
            return FoodPreference.VEGGIE;
        } else
            return FoodPreference.MEAT;
    }


    public boolean checkIfPairCanCook(Pair pair, Course course) {
        if(!pair.hasCooked() && !(getKitchenUsage(pair.getKitchen()) >= 3)
                && checkIfPairsKitchenAvailable(pair, course)) {
            return true;
        }
        return false;
    }

    /**
     * Checks if there is any available kitchen for the specified course.
     *
     * This method iterates over all pairs and groups to find a kitchen owner pair in a group
     * that matches a pair and has the same course. If such a pair is found, it returns false,
     * indicating that there is no available kitchen for the course. Otherwise, it returns true.
     *
     * @param course the course to check for available kitchen
     * @return true if an available kitchen exists, false otherwise
     */

    public boolean checkIfPairsKitchenAvailable(Pair pair, Course course) {
        for(Group group : groups) {
            if(group.getKitchenOwner() != null && group.getKitchenOwner().getKitchenLocation().equals(pair.getKitchenLocation()) && group.getCourse() == course) {
                return false;
            }
        }
        return true;
    }

    /**
     * Finds which course a specific pair is responsible for.
     *
     * This method iterates over all groups to find the kitchen owner pair in each group.
     * If the kitchen owner pair matches the specified pair, it returns the course they are
     * responsible for. The return value is 1 for APPETIZER, 2 for MAIN, and 3 for DESSERT.
     * If the pair is not found, it returns 0.
     *
     * @param pair the pair to check for course responsibility
     * @return 1 for APPETIZER, 2 for MAIN, 3 for DESSERT, or 0 if the pair is not found
     */
    public int findWhichCourse(Pair pair) {
            for (Group group : groups) {
                Pair kitchenOwner = group.getKitchenOwner();
                if (kitchenOwner != null) {
                    if(kitchenOwner.equals(pair)) {
                        Course course = group.getCourse();
                        switch (course) {
                            case APPETIZER:
                                return 1;
                            case MAIN:
                                return 2;
                            case DESSERT:
                                return 3;
                        }
                    }
                }
            }
        return 0;
    }


    public void createGroups() {
        List<Group> result = new ArrayList<>();
        List<Pair> pairsWithoutGroups = findPairsWithoutGroups();
        List<Pair> availablePairs = new ArrayList<>();
        Map<Kitchen, Integer> kitchenCounter = new HashMap<>();
        for (Pair p : pairsWithoutGroups) {
            Kitchen kitchen = p.getKitchen();
            kitchenCounter.putIfAbsent(kitchen, 0);

            if (kitchenCounter.get(kitchen) < 2) {
                availablePairs.add(p);
                kitchenCounter.put(kitchen, kitchenCounter.get(kitchen) + 1);
            }
        }


        while (availablePairs.size() >= 9) {
            List<Pair> cluster = new ArrayList<>();

            Pair p = availablePairs.remove(0);
            cluster.add(p);

            List<Pair> validCandidates = findValidCandidatesForGroups(p, availablePairs);
            for (Pair pair : validCandidates) {
                if (cluster.size() < 9) {
                    boolean canAdd = true;
                    List<Pair> clusterCopy = new ArrayList<>(cluster);
                    for (Pair p2 : clusterCopy) {
                        if (!findValidCandidatesForGroups(p2, availablePairs).contains(pair)) {
                            canAdd = false;
                            break;
                        }
                    }
                    if (canAdd) {
                        cluster.add(pair);
                    }
                }
            }
            if (cluster.size() == 9) {
                Map<Pair, Double> pairDistanceMap = new HashMap<>();
                for (Pair pair : cluster) {
                    Location loc = pair.getKitchenLocation();
                    Double distance = findDistance(loc, afterDinnerPartyLocation);
                    pairDistanceMap.put(pair, distance);
                }

                List<Map.Entry<Pair, Double>> sortedPairs = pairDistanceMap.entrySet().stream()
                        .sorted(Map.Entry.comparingByValue())
                        .collect(Collectors.toList());


                Map<Pair, Course> pairCourseMap = new HashMap<>();
                Pair p1 = sortedPairs.get(0).getKey();
                pairCourseMap.put(p1, Course.DESSERT);
                Pair p2 = sortedPairs.get(1).getKey();
                pairCourseMap.put(p2, Course.DESSERT);
                Pair p3 = sortedPairs.get(2).getKey();
                pairCourseMap.put(p3, Course.DESSERT);

                Pair p4 = sortedPairs.get(3).getKey();
                pairCourseMap.put(p4, Course.MAIN);
                Pair p5 = sortedPairs.get(4).getKey();
                pairCourseMap.put(p5, Course.MAIN);
                Pair p6 = sortedPairs.get(5).getKey();
                pairCourseMap.put(p6, Course.MAIN);

                Pair p7 = sortedPairs.get(6).getKey();
                pairCourseMap.put(p7, Course.APPETIZER);
                Pair p8 = sortedPairs.get(7).getKey();
                pairCourseMap.put(p8, Course.APPETIZER);
                Pair p9 = sortedPairs.get(8).getKey();
                pairCourseMap.put(p9, Course.APPETIZER);



                Group group1 = new Group(null,null,Course.APPETIZER,null);
                findGroupFoodPreference(p7, p1, p4);
                group1.getGroupPairs().add(p7);
                group1.getGroupPairs().add(p1);
                group1.getGroupPairs().add(p4);
                if(checkIfPairCanCook(p7, Course.APPETIZER)) {
                    group1.setKitchenOwner(p7);
                    p7.setHasCooked(true);
                } else if(checkIfPairCanCook(p4, Course.APPETIZER)) {
                    group1.setKitchenOwner(p4);
                    p4.setHasCooked(true);
                } else if(checkIfPairCanCook(p1, Course.APPETIZER)) {
                    group1.setKitchenOwner(p1);
                    p1.setHasCooked(true);
                }



                Group group2 = new Group(null,null,Course.APPETIZER,null);
                findGroupFoodPreference(p8, p2, p5);
                group2.getGroupPairs().add(p8);
                group2.getGroupPairs().add(p2);
                group2.getGroupPairs().add(p5);
                if(checkIfPairCanCook(p8, Course.APPETIZER)) {
                    group2.setKitchenOwner(p8);
                    p8.setHasCooked(true);
                } else if(checkIfPairCanCook(p5, Course.APPETIZER)) {
                    group2.setKitchenOwner(p5);
                    p5.setHasCooked(true);
                } else if(checkIfPairCanCook(p2, Course.APPETIZER)) {
                    group2.setKitchenOwner(p2);
                    p2.setHasCooked(true);
                }



                Group group3 = new Group(null,null,Course.APPETIZER,null);
                findGroupFoodPreference(p3, p6, p9);
                group3.getGroupPairs().add(p3);
                group3.getGroupPairs().add(p6);
                group3.getGroupPairs().add(p9);
                if(checkIfPairCanCook(p9, Course.APPETIZER)) {
                    group3.setKitchenOwner(p9);
                    p9.setHasCooked(true);
                } else if(checkIfPairCanCook(p6, Course.APPETIZER)) {
                    group3.setKitchenOwner(p6);
                    p6.setHasCooked(true);
                } else if(checkIfPairCanCook(p3, Course.APPETIZER)) {
                    group3.setKitchenOwner(p3);
                    p3.setHasCooked(true);
                }


                Group group4 = new Group(null,null,Course.MAIN,null);
                findGroupFoodPreference(p4, p2, p9);
                group4.getGroupPairs().add(p4);
                group4.getGroupPairs().add(p2);
                group4.getGroupPairs().add(p9);
                if(checkIfPairCanCook(p4, Course.MAIN)) {
                    group4.setKitchenOwner(p4);
                    p4.setHasCooked(true);
                } else if(checkIfPairCanCook(p2, Course.MAIN)) {
                    group4.setKitchenOwner(p2);
                    p2.setHasCooked(true);
                } else if(checkIfPairCanCook(p9, Course.MAIN)) {
                    group4.setKitchenOwner(p9);
                    p9.setHasCooked(true);
                }

                Group group5 = new Group(null,null,Course.MAIN,null);
                findGroupFoodPreference(p5, p3, p7);
                group5.getGroupPairs().add(p5);
                group5.getGroupPairs().add(p3);
                group5.getGroupPairs().add(p7);
                if(checkIfPairCanCook(p5, Course.MAIN)) {
                    group5.setKitchenOwner(p5);
                    p5.setHasCooked(true);
                } else if(checkIfPairCanCook(p3, Course.MAIN)) {
                    group5.setKitchenOwner(p3);
                    p3.setHasCooked(true);
                } else if(checkIfPairCanCook(p7, Course.MAIN)) {
                    group5.setKitchenOwner(p7);
                    p7.setHasCooked(true);
                }

                Group group6 = new Group(null,null,Course.MAIN,null);
                findGroupFoodPreference(p6, p1, p8);
                group6.getGroupPairs().add(p6);
                group6.getGroupPairs().add(p1);
                group6.getGroupPairs().add(p8);
                if(checkIfPairCanCook(p6, Course.MAIN)) {
                    group6.setKitchenOwner(p6);
                    p6.setHasCooked(true);
                } else if(checkIfPairCanCook(p1, Course.MAIN)) {
                    group6.setKitchenOwner(p1);
                    p1.setHasCooked(true);
                } else if(checkIfPairCanCook(p8, Course.MAIN)) {
                    group6.setKitchenOwner(p8);
                    p8.setHasCooked(true);
                }

                Group group7 = new Group(null,null,Course.DESSERT,null);
                findGroupFoodPreference(p1, p5, p9);
                group7.getGroupPairs().add(p1);
                group7.getGroupPairs().add(p5);
                group7.getGroupPairs().add(p9);
                if(checkIfPairCanCook(p1, Course.DESSERT)) {
                    group7.setKitchenOwner(p1);
                    p1.setHasCooked(true);
                } else if(checkIfPairCanCook(p5, Course.DESSERT)) {
                    group7.setKitchenOwner(p5);
                    p5.setHasCooked(true);
                } else if(checkIfPairCanCook(p9, Course.DESSERT)) {
                    group7.setKitchenOwner(p9);
                    p9.setHasCooked(true);
                }

                Group group8 = new Group(null,null,Course.DESSERT,null);
                findGroupFoodPreference(p2, p7, p6);
                group8.getGroupPairs().add(p2);
                group8.getGroupPairs().add(p7);
                group8.getGroupPairs().add(p6);
                if(checkIfPairCanCook(p2, Course.DESSERT)) {
                    group8.setKitchenOwner(p2);
                    p2.setHasCooked(true);
                } else if(checkIfPairCanCook(p6, Course.DESSERT)) {
                    group8.setKitchenOwner(p6);
                    p6.setHasCooked(true);
                } else if(checkIfPairCanCook(p7, Course.DESSERT)) {
                    group8.setKitchenOwner(p7);
                    p7.setHasCooked(true);
                }

                Group group9 = new Group(null,null,Course.DESSERT,null);
                findGroupFoodPreference(p3, p4, p8);
                group9.getGroupPairs().add(p3);
                group9.getGroupPairs().add(p4);
                group9.getGroupPairs().add(p8);
                if(checkIfPairCanCook(p3, Course.DESSERT)) {
                    group9.setKitchenOwner(p3);
                    p3.setHasCooked(true);
                } else if(checkIfPairCanCook(p4, Course.DESSERT)) {
                    group9.setKitchenOwner(p4);
                    p4.setHasCooked(true);
                } else if(checkIfPairCanCook(p8, Course.DESSERT)) {
                    group9.setKitchenOwner(p8);
                    p8.setHasCooked(true);
                }

                result.add(group1);
                result.add(group2);
                result.add(group3);
                result.add(group4);
                result.add(group5);
                result.add(group6);
                result.add(group7);
                result.add(group8);
                result.add(group9);

                availablePairs.removeAll(cluster);
                this.groups.addAll(result);


            } else {
                availablePairs.addAll(cluster);
                nachrueckende.addAll(cluster);
            }

            result.clear();
        }
    }

    public void measurePathLength(Pair pair) {
        double pathLength = 0;

        double length1 = 0;
        double length2 = 0;
        double length3 = 0;

        Location loc1 = null;
        Location loc2 = null;
        Location loc3 = null;

        for(Group group : this.groups) {
            if(group.getGroupPairs().contains(pair)) {
                Course course = group.getCourse();
                switch (course) {
                    case APPETIZER:
                        loc1 = group.getKitchenOwner().getKitchenLocation();

                    case MAIN:
                        loc2 = group.getKitchenOwner().getKitchenLocation();

                    case DESSERT:
                        loc3 = group.getKitchenOwner().getKitchenLocation();

                }
            }
        }
        length1 = findDistance(loc1, loc2);
        length2 = findDistance(loc2, loc3);
        length3 = findDistance(loc3, afterDinnerPartyLocation);

        pathLength = length1 + length2 + length3;

        pair.setPathLength(pathLength);
    }


    public void measurePairsAgeDifference(Pair pair) {
        int ageDifference = Math.abs(pair.getParticipant1().getAgeGroup() - pair.getParticipant2().getAgeGroup());
        pair.setAgeDifference(ageDifference);
    }

    public void measureGroupsAgeDifference(Group group) {
        int ageDiff1 = group.getGroupPairs().get(0).getAgeDifference();
        int ageDiff2 = group.getGroupPairs().get(1).getAgeDifference();
        int ageDiff3 = group.getGroupPairs().get(2).getAgeDifference();
        int sum = ageDiff1 + ageDiff2 + ageDiff3;
        group.setAgeDifference(sum / 3);
    }

    public void measurePairsPreferenceDeviation(Pair pair) {
        int foodPreferenceDeviation = pair.getParticipant1().getFoodPreferenceValue() - pair.getParticipant2().getFoodPreferenceValue();
        pair.setPreferenceDeviation(foodPreferenceDeviation);
    }

    public void measureGroupsPreferenceDeviation(Group group) {
        int foodPreferenceDeviation1 = group.getGroupPairs().get(0).getPreferenceDeviation();
        int foodPreferenceDeviation2 = group.getGroupPairs().get(1).getPreferenceDeviation();
        int foodPreferenceDeviation3 = group.getGroupPairs().get(2).getPreferenceDeviation();
        int sum = foodPreferenceDeviation1 + foodPreferenceDeviation2 + foodPreferenceDeviation3;
        group.setPreferenceDeviation(sum / 3);
    }

    public void measureGenderDiversityInGroup(Group group) {
        double countFemale = 0;
        for(Pair pair : group.getGroupPairs()) {
            for(Participant p : pair.getParticipants()) {
                if(p.getGender().equals(Gender.FEMALE)) countFemale++;
            }
        }
        double genderDiversity = countFemale / 6;
        group.setGenderDiversity(genderDiversity);
        //System.out.println("Number of Females In Group: " + countFemale);
    }

    /*
    public void measureGenderDiversityInGroupList() {
        int countMale = 0;
        int countFemale = 0;
        int countOther = 0;

        for (Pair pair : findPairsWithGroups()) {
            for (Participant p : pair.getParticipants()) {
                Gender gender = p.getGender();
                switch (gender) {
                    case MALE -> countMale++;
                    case FEMALE -> countFemale++;
                    case OTHER -> countOther++;
                }
            }
        }

        //System.out.println("Number of Females In All Groups: " + countFemale);
        //System.out.println("Number of Males In All Groups: " + countMale);
        //System.out.println("Number of Others In All Groups: " + countOther);


    }

     */

    public void showMetricsOfGroups() {
        System.out.println("====================Metrics of Groups=====================");

        int a = 0;
        int b = 0;
        int c = 0;
        for(Group group : this.groups) {
            if(group.getCourse().equals(Course.APPETIZER)) {
                a++;
            }
        }
        for(Group group : this.groups) {
            if(group.getCourse().equals(Course.MAIN)) {
                b++;
            }
        }
        for(Group group : this.groups) {
            if(group.getCourse().equals(Course.DESSERT)) {
                c++;
            }
        }

        System.out.println("Number of groups for appetizer: " + a);
        System.out.println("Number of groups for main: " + b);
        System.out.println("Number of groups for dessert: " + c);

        System.out.println("Number of groups: " + this.groups.size());
        System.out.println("Number of pairs without groups: " + findPairsWithoutGroups().size());


        double sum = 0;
        for(Pair pair : findPairsWithGroups()) {
            measurePathLength(pair);
            sum = sum + pair.getPathLength();
        }
        double avg = sum / findPairsWithGroups().size();
        System.out.println("Path length of all groups: " + sum);
        System.out.println("Average Path Length: " + avg);

        double sumOfSquares = 0;
        for(Pair pair : findPairsWithGroups()) {
            double deviation = Math.abs(pair.getPathLength() - avg);
            sumOfSquares += deviation * deviation;
        }

        double variance = sumOfSquares / findPairsWithGroups().size();
        double standardDeviation = Math.sqrt(variance);
        System.out.println("Standard Deviation Of Path Length: " + standardDeviation);

        int sum2 = 0;
        for(Pair pair : getPairs()) {
            measurePairsAgeDifference(pair);
            sum2 = sum2 + pair.getAgeDifference();
        }
        //System.out.println("All pairs age difference : " + sum2 / getPairs().size());

        double sum3 = 0;
        for(Group group : getGroups()) {
            measureGroupsAgeDifference(group);
            sum3 = sum3 + group.getAgeDifference();
        }
        System.out.println("Average Age Difference: " + sum3 / getGroups().size());

        int sum4 = 0;
        for(Pair pair : this.pairs) {
            measurePairsPreferenceDeviation(pair);
            sum4 = sum4 + pair.getPreferenceDeviation();
        }
        System.out.println("Average Food Preference Deviation : " + sum4 / this.pairs.size());

        double sum5 = 0;
        for(Group group : this.groups) {
            measureGroupsPreferenceDeviation(group);
            sum5 = sum5 + group.getPreferenceDeviation();
        }

        double sum6 = 0;
        for(Group group : this.groups) {
            measureGenderDiversityInGroup(group);
            //System.out.println(group.getGenderDiversity());
            sum6 = sum6 + group.getGenderDiversity();
        }
        System.out.println("Average Gender Diversity: " + sum6 / this.groups.size());

        //measureGenderDiversityInGroupList();

        System.out.println("=========================================================");
    }


}
