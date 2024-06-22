package Model;

import java.io.BufferedWriter;
import java.io.FileWriter;
import java.io.IOException;
import java.util.*;
import java.util.stream.Collectors;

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

    public Location getAfterDinnerPartyLocation() {
        return afterDinnerPartyLocation;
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
     * Calculates the air distance between two locations.
     * @param location1 first given location
     * @param location2 second given location
     * @return euclidian distance between location1 and location2
     */
    protected static Double findDistance(Location location1, Location location2) {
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
        System.out.println("\n** start createPairs **");
        final List<Participant> participantsWithoutPartner = PairAlgorithm.findParticipantsWithoutPartner(this.participants, this.pairs);
        System.out.println("BEFORE Number of participants without partner: " + participantsWithoutPartner.size());

        // since a kitchen is essential for a pair, we start with classifying participants with/has maybe/without kitchen
        List<Participant> participantsWithYesKitchen = PairAlgorithm.findParticipantsWithSpecificKitchenExists(participantsWithoutPartner, KitchenExists.YES);
        List<Participant> participantsWithMaybeKitchen = PairAlgorithm.findParticipantsWithSpecificKitchenExists(participantsWithoutPartner, KitchenExists.MAYBE);
        List<Participant> participantsWithNoKitchen = PairAlgorithm.findParticipantsWithSpecificKitchenExists(participantsWithoutPartner, KitchenExists.NO);

        // criteria 6.3: avoid waste of kitchens => we match those who have kitchen with those who do not have kitchen, if possible
        PairAlgorithm.handlePairMatchingWithPreference(participantsWithYesKitchen, participantsWithNoKitchen, foodPreference, ageDifference, genderDiversity, true, this);
        PairAlgorithm.handlePairMatchingWithPreference(participantsWithYesKitchen, participantsWithMaybeKitchen, foodPreference, ageDifference, genderDiversity, true, this);
        PairAlgorithm.handlePairMatchingWithPreference(participantsWithYesKitchen, participantsWithYesKitchen, foodPreference, ageDifference, genderDiversity, true, this);
        PairAlgorithm.handlePairMatchingWithPreference(participantsWithMaybeKitchen, participantsWithNoKitchen, foodPreference, ageDifference, genderDiversity, true, this);
        PairAlgorithm.handlePairMatchingWithPreference(participantsWithMaybeKitchen, participantsWithMaybeKitchen, foodPreference, ageDifference, genderDiversity, true, this);

        PairAlgorithm.handlePairMatchingWithPreference(participantsWithYesKitchen, participantsWithNoKitchen, foodPreference, ageDifference, genderDiversity, false, this);
        PairAlgorithm.handlePairMatchingWithPreference(participantsWithYesKitchen, participantsWithMaybeKitchen, foodPreference, ageDifference, genderDiversity, false, this);
        PairAlgorithm.handlePairMatchingWithPreference(participantsWithYesKitchen, participantsWithYesKitchen, foodPreference, ageDifference, genderDiversity, false, this);
        PairAlgorithm.handlePairMatchingWithPreference(participantsWithMaybeKitchen, participantsWithNoKitchen, foodPreference, ageDifference, genderDiversity, false, this);
        PairAlgorithm.handlePairMatchingWithPreference(participantsWithMaybeKitchen, participantsWithMaybeKitchen, foodPreference, ageDifference, genderDiversity, false, this);

        System.out.println("AFTER Number of participants without partner: " + PairAlgorithm.findParticipantsWithoutPartner(this.participants, this.pairs).size());
        System.out.println("** end createPairs **");
        System.out.println();
    }


    /**
     * Displays the metrics of all the pairs (Pärchenkennzahlen).
     */
    public void showMetricsOfPairs() {
        System.out.println("\n====================Metrics of Pairs=====================");
        System.out.println(" Number of Pairs: " + this.pairs.size());
        System.out.println(" Number of Successors(Nachrückende): " + PairAlgorithm.findParticipantsWithoutPartner(this.participants, this.pairs).size());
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
                    if(group.getKitchenOwner() != null && group.getKitchenOwner().equals(pair)) content.append(GroupAlgorithm.findWhichCourse(pair, this.groups));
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
     * Numbers each group sequentially starting from 1.
     * This method assigns a unique number to each group in the main group list,
     * starting at 1 and incrementing by 1 for each subsequent group.
     */
    public void numberTheGroups() {
        for (int i = 0; i < this.groups.size(); i++) {
            this.groups.get(i).setNumber(i + 1);
        }
    }


    public void createGroups() {
        List<Group> result = new ArrayList<>();
        List<Pair> pairsWithoutGroups = GroupAlgorithm.findPairsWithoutGroups(this.pairs, this.groups);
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

        availablePairs = GroupAlgorithm.sortByPairFoodPreference(availablePairs);

        while (availablePairs.size() >= 9) {
            List<Pair> cluster = new ArrayList<>();
            Pair p = availablePairs.remove(0);
            cluster.add(p);

            List<Pair> validCandidates = GroupAlgorithm.findValidCandidatesForGroups(p, availablePairs, this.pairs);
            for (Pair pair : validCandidates) {
                if (cluster.size() < 9) {
                    boolean canAdd = true;
                    for (Pair p2 : cluster) {
                        if (!GroupAlgorithm.findValidCandidatesForGroups(p2, availablePairs, this.pairs).contains(pair)) {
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
                List<Pair> sortedPairs = cluster.stream()
                        .sorted((pair1, pair2) -> {
                            Double distance1 = findDistance(pair1.getKitchenLocation(), afterDinnerPartyLocation);
                            Double distance2 = findDistance(pair2.getKitchenLocation(), afterDinnerPartyLocation);
                            return distance1.compareTo(distance2);
                        })
                        .collect(Collectors.toList());

                result.add(GroupAlgorithm.handleCreateGroup(sortedPairs, Course.APPETIZER, 0, this.pairs, this.groups));
                result.add(GroupAlgorithm.handleCreateGroup(sortedPairs, Course.APPETIZER, 3, this.pairs, this.groups));
                result.add(GroupAlgorithm.handleCreateGroup(sortedPairs, Course.APPETIZER, 6, this.pairs, this.groups));
                result.add(GroupAlgorithm.handleCreateGroup(sortedPairs, Course.MAIN, 0, this.pairs, this.groups));
                result.add(GroupAlgorithm.handleCreateGroup(sortedPairs, Course.MAIN, 3, this.pairs, this.groups));
                result.add(GroupAlgorithm.handleCreateGroup(sortedPairs, Course.MAIN, 6, this.pairs, this.groups));
                result.add(GroupAlgorithm.handleCreateGroup(sortedPairs, Course.DESSERT, 0, this.pairs, this.groups));
                result.add(GroupAlgorithm.handleCreateGroup(sortedPairs, Course.DESSERT, 3, this.pairs, this.groups));
                result.add(GroupAlgorithm.handleCreateGroup(sortedPairs, Course.DESSERT, 6, this.pairs, this.groups));

                availablePairs.removeAll(cluster);
                this.groups.addAll(result);
                result.clear();
            } else {
                availablePairs.addAll(cluster);
            }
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

        int appetizerCount = 0;
        int mainCount = 0;
        int dessertCount = 0;
        double totalPathLength = 0;
        double totalAgeDifference = 0;
        double totalPreferenceDeviation = 0;
        double totalGenderDiversity = 0;

        for (Group group : this.groups) {
            if (group.getCourse().equals(Course.APPETIZER)) {
                appetizerCount++;
            } else if (group.getCourse().equals(Course.MAIN)) {
                mainCount++;
            } else if (group.getCourse().equals(Course.DESSERT)) {
                dessertCount++;
            }
            measureGroupsAgeDifference(group);
            totalAgeDifference += group.getAgeDifference();

            measureGroupsPreferenceDeviation(group);
            totalPreferenceDeviation += group.getPreferenceDeviation();

            measureGenderDiversityInGroup(group);
            totalGenderDiversity += group.getGenderDiversity();
        }

        System.out.println("Number of groups for appetizer: " + appetizerCount);
        System.out.println("Number of groups for main: " + mainCount);
        System.out.println("Number of groups for dessert: " + dessertCount);
        System.out.println("Number of groups: " + this.groups.size());
        System.out.println("Number of pairs without groups: " + GroupAlgorithm.findPairsWithoutGroups(this.pairs, this.groups).size());

        for (Pair pair : GroupAlgorithm.findPairsWithGroups(this.pairs, this.groups)) {
            measurePathLength(pair);
            totalPathLength += pair.getPathLength();
        }

        int totalPairsWithGroups = GroupAlgorithm.findPairsWithGroups(this.pairs, this.groups).size();
        double avgPathLength = totalPathLength / totalPairsWithGroups;
        System.out.println("Path length of all groups: " + totalPathLength);
        System.out.println("Average Path Length: " + avgPathLength);

        double sumOfSquares = 0;
        for (Pair pair : GroupAlgorithm.findPairsWithGroups(this.pairs, this.groups)) {
            double deviation = pair.getPathLength() - avgPathLength;
            sumOfSquares += deviation * deviation;
        }

        double variance = sumOfSquares / totalPairsWithGroups;
        double standardDeviation = Math.sqrt(variance);
        System.out.println("Standard Deviation Of Path Length: " + standardDeviation);

        int totalAgeDifferencePairs = 0;
        for (Pair pair : this.pairs) {
            measurePairsAgeDifference(pair);
            totalAgeDifferencePairs += pair.getAgeDifference();
        }
        System.out.println("Average Age Difference: " + totalAgeDifference / this.groups.size());

        int totalPreferenceDeviationPairs = 0;
        for (Pair pair : this.pairs) {
            measurePairsPreferenceDeviation(pair);
            totalPreferenceDeviationPairs += pair.getPreferenceDeviation();
        }
        System.out.println("Average Food Preference Deviation: " + totalPreferenceDeviationPairs / this.pairs.size());

        System.out.println("Average Gender Diversity: " + totalGenderDiversity / this.groups.size());
        System.out.println("=========================================================");
    }



}
