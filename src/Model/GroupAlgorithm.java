package Model;

import java.util.*;

public class GroupAlgorithm {

    /**
     * Calculates the number of times a specific kitchen is used by pairs.
     *
     * @param kitchen The kitchen to check usage for.
     * @return The number of times the specified kitchen is used.
     */
    protected static Integer getKitchenUsage(Kitchen kitchen, List<Pair> eventPairs) {
        Integer result = 0;
        for(Pair pair : eventPairs) {
            if(pair.hasCooked() && pair.getKitchen().equals(kitchen)) {
                result++;
            }
        }
        return result;
    }


    /**
     * Finds all pairs associated with the given course that are not part of any group.
     *
     * @return A list of pairs that are not in any group but are taking the specified course.
     */
    protected static List<Pair> findPairsWithoutGroups(List<Pair> eventPairs, List<Group> eventGroups) {
        List<Pair> pairsWithoutGroups = new ArrayList<>();
        for (Pair pair : eventPairs) {
            boolean found = false;
            for (Group group : eventGroups) {
                if ((group.getGroupPairs().contains(pair))){
                    found = true;
                }
            }
            if (!found) pairsWithoutGroups.add(pair);
        }
        return pairsWithoutGroups;
    }

    protected static List<Pair> findPairsWithGroups(List<Pair> eventPairs, List<Group> eventGroups) {
        List<Pair> pairsWithoutGroups = new ArrayList<>();
        for (Pair pair : eventPairs) {
            boolean found = false;
            for (Group group : eventGroups) {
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
    protected static List<Pair> findValidCandidatesForGroups(Pair pair, List<Pair> listOfPairs, List<Pair> eventPairs) {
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
            if (getKitchenUsage(p.getKitchen(), eventPairs) > 2) {
                valid = false;
            }
            if (kitchenCount(p.getKitchen(), eventPairs) > 2) {
                valid = false;
            }
            if (Math.abs(pair.getAverageAgeGroup() - p.getAverageAgeGroup()) > 1) {
                valid = false;
            }
            if (valid)
                result.add(p);
        }
        return result;
    }


    private static int kitchenCount(Kitchen kitchen, List<Pair> eventPairs) {
        int result = 0;
        for(Pair pair : eventPairs) {
            if(pair.getKitchen().getLocation().equals(kitchen.getLocation())) {
                result++;
            }
        }
        return result;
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
    protected static FoodPreference findGroupFoodPreference(Pair pair1, Pair pair2, Pair pair3) {
        if ((pair1.getFoodPreference().equals(FoodPreference.VEGAN)) || (pair2.getFoodPreference().equals(FoodPreference.VEGAN)) || (pair3.getFoodPreference().equals(FoodPreference.VEGAN))) {
            return FoodPreference.VEGAN;
        } else if ((pair1.getFoodPreference().equals(FoodPreference.VEGGIE)) || (pair2.getFoodPreference().equals(FoodPreference.VEGGIE)) || (pair3.getFoodPreference().equals(FoodPreference.VEGGIE)))  {
            return FoodPreference.VEGGIE;
        } else
            return FoodPreference.MEAT;
    }

    protected static boolean checkIfPairCanCook(Pair pair, Course course, List<Pair> eventPairs, List<Group> eventGroups) {
        if(!pair.hasCooked() && !(GroupAlgorithm.getKitchenUsage(pair.getKitchen(), eventPairs) >= 3)
                && checkIfPairsKitchenAvailable(pair, course, eventGroups)) {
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

    private static boolean checkIfPairsKitchenAvailable(Pair pair, Course course, List<Group> eventGroups) {
        for(Group group : eventGroups) {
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
    protected static int findWhichCourse(Pair pair, List<Group> eventGroups) {
        for (Group group : eventGroups) {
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

    protected static Group handleCreateGroup(List<Pair> sortedPairs, Course course, int startIndex, List<Pair> eventPairs, List<Group> eventGroups) {
        Group group = new Group(null, null, course, null);
        Pair p1 = sortedPairs.get(startIndex);
        Pair p2 = sortedPairs.get(startIndex + 1);
        Pair p3 = sortedPairs.get(startIndex + 2);

        GroupAlgorithm.findGroupFoodPreference(p1, p2, p3);
        group.getGroupPairs().add(p1);
        group.getGroupPairs().add(p2);
        group.getGroupPairs().add(p3);

        if (checkIfPairCanCook(p1, course, eventPairs, eventGroups)) {
            group.setKitchenOwner(p1);
            p1.setHasCooked(true);
        } else if (checkIfPairCanCook(p2, course, eventPairs, eventGroups)) {
            group.setKitchenOwner(p2);
            p2.setHasCooked(true);
        } else if (checkIfPairCanCook(p3, course, eventPairs, eventGroups)) {
            group.setKitchenOwner(p3);
            p3.setHasCooked(true);
        }
        return group;
    }

    protected static List<Pair> sortByPairFoodPreference(List<Pair> pairs) {
        Comparator<Pair> foodPreferenceComparator = (pair1, pair2) -> {
            int rank1 = getFoodPreferenceRank(pair1.getFoodPreference());
            int rank2 = getFoodPreferenceRank(pair2.getFoodPreference());
            return Integer.compare(rank1, rank2);
        };

        Collections.sort(pairs, foodPreferenceComparator);
        return pairs;
    }

    private static int getFoodPreferenceRank(FoodPreference foodPreference) {
        switch (foodPreference) {
            case MEAT:
                return 1;
            case NONE:
                return 2;
            case VEGGIE:
                return 3;
            default: // VEGAN
                return 4;
        }
    }

    protected static List<Pair> sortByAverageAgeGroup(List<Pair> pairs) {
        Comparator<Pair> ageGroupComparator = Comparator.comparingDouble(Pair::getAverageAgeGroup);
        Collections.sort(pairs, ageGroupComparator);
        return pairs;
    }

    private static int calculatePairScore(Pair pair, List<Pair> cluster, int foodPreference, int ageDifference, int genderDiversity, int pathLength, int numberOfElements) {
        int score = 0;

//        // Score based on food preference
//        score += foodPreference * getFoodPreferenceRank(pair.getFoodPreference());
//
//        // Score based on age difference
//        double averageAgeGroup = cluster.stream().mapToDouble(Pair::getAverageAgeGroup).average().orElse(0);
//        score += ageDifference * Math.abs(pair.getAverageAgeGroup() - averageAgeGroup);
//
//        // Score based on gender diversity
//        double averageFemaleProportion = cluster.stream().mapToDouble(Pair::getFemaleProportion).average().orElse(0);
//        score += genderDiversity * Math.abs(pair.getFemaleProportion() - averageFemaleProportion);

        // You can add scoring for pathLength and numberOfElements if required

        return score;
    }

    protected static void findPairsForCluster(List<Pair> validCandidates, List<Pair> cluster, List<Pair> availablePairs, List<Pair> eventPairs, int foodPreference, int ageDifference, int genderDiversity, int pathLength, int numberOfElements) {
        while (cluster.size() < 9 && !validCandidates.isEmpty()) {
            // Sort validCandidates based on the scoring method
            validCandidates.sort(Comparator.comparingInt(pair -> calculatePairScore(pair, cluster, foodPreference, ageDifference, genderDiversity, pathLength, numberOfElements)));

            // Use an iterator to safely remove elements during iteration
            Iterator<Pair> iterator = validCandidates.iterator();

            while (cluster.size() < 9 && iterator.hasNext()) {
                Pair bestPair = iterator.next();
                boolean canAdd = true;

                // Check if the best pair can be added to the cluster
                for (Pair existingPair : cluster) {
                    if (!GroupAlgorithm.findValidCandidatesForGroups(existingPair, availablePairs, eventPairs).contains(bestPair)) {
                        canAdd = false;
                        break;
                    }
                }

                if (canAdd) {
                    cluster.add(bestPair);
                    iterator.remove();
                    break; // Exit the while loop to sort and iterate again
                } else {
                    // If the pair cannot be added, just remove it from the iterator
                    iterator.remove();
                }
            }
        }
    }

}
