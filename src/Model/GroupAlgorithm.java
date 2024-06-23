package Model;

import java.util.*;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import static Model.SpinfoodEvent.findDistance;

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
//            if (Math.abs(pair.getAverageAgeGroup() - p.getAverageAgeGroup()) > 1) {
//                valid = false;
//            }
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

    protected static void handleCreateGroup(List<Group> result, Map<Pair, Course> pairCourseMap, Pair p1, Pair p2, Pair p3, Course course, List<Pair> eventPairs, List<Group> eventGroups) {
        Group group = new Group(null, null, course, null);
        group.getGroupPairs().add(p1);
        group.getGroupPairs().add(p2);
        group.getGroupPairs().add(p3);

        findGroupFoodPreference(p1, p2, p3);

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

        result.add(group);
    }

    protected static Map<Pair, Course> assignCourses(List<Pair> sortedPairs) {
        Map<Pair, Course> pairCourseMap = new HashMap<>();
        pairCourseMap.put(sortedPairs.get(0), Course.DESSERT);
        pairCourseMap.put(sortedPairs.get(1), Course.DESSERT);
        pairCourseMap.put(sortedPairs.get(2), Course.DESSERT);
        pairCourseMap.put(sortedPairs.get(3), Course.MAIN);
        pairCourseMap.put(sortedPairs.get(4), Course.MAIN);
        pairCourseMap.put(sortedPairs.get(5), Course.MAIN);
        pairCourseMap.put(sortedPairs.get(6), Course.APPETIZER);
        pairCourseMap.put(sortedPairs.get(7), Course.APPETIZER);
        pairCourseMap.put(sortedPairs.get(8), Course.APPETIZER);
        return pairCourseMap;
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

    private static double clusterAverageFoodPreferenceValue(List<Pair> cluster) {
        double sum = 0.0;
        for (Pair pair : cluster)
            sum += pair.getAverageFoodPreferenceValue();
        return sum / cluster.size();
    }

    private static double clusterAverageAgeGroup(List<Pair> cluster) {
        double sum = 0.0;
        for (Pair pair : cluster)
            sum += pair.getAverageAgeGroup();
        return sum / cluster.size();
    }

    private static double clusterFemaleProportion(List<Pair> cluster) {
        double sum = 0.0;
        for (Pair pair : cluster)
            sum += Metrics.measurePairFemaleProportion(pair);
        return sum / cluster.size();
    }

    private static double clusterMaxDistance(List<Pair> cluster, Location partyLocation) {
        double maxDistance = 0.0;
        for (Pair pair : cluster) {
            double pairDistance = findDistance(pair.getKitchenLocation(), partyLocation);
            if (pairDistance > maxDistance)
                maxDistance = pairDistance;
        }
        return maxDistance;
    }

    private static double getPathLengthScore(List<Pair> oldCluster, List<Pair> newCluster, Location partyLocation) {
        double newDistance = clusterMaxDistance(newCluster, partyLocation);
        double oldDistance = clusterMaxDistance(oldCluster, partyLocation);
        if (newDistance <= oldDistance) // no increase in distance
            return 1.0;
        else if ((newDistance - oldDistance) > oldDistance) // more than double the old distance
            return 0.0;
        else return 1 - (newDistance - oldDistance) / oldDistance;
    }

    private static double getWeighting(int givenPriority) {
        //   1st criteria * 60%
        // + 2nd criteria * 25%
        // + 3rd criteria * 10%
        // + 4th criteria *  5% = overall score between 0 and 1
        switch (givenPriority) {
            case 1: return 0.6;
            case 2: return 0.25;
            case 3: return 0.1;
            case 4: return 0.05;
            default: return 0;
        }
    }

    private static double calculatePairScore(Pair newPairCandidate, List<Pair> cluster,
                                             int foodPreference, int ageDifference, int genderDiversity, int pathLength, int numberOfElements, Location partyLocation) {

        // calculate point between 0 and 1 for each criteria (We take 4 criteria: foodPreference, ageDifference, genderDiversity, pathLength)
        double foodPreferenceScore = 1 - Math.abs(clusterAverageFoodPreferenceValue(cluster) - newPairCandidate.getAverageFoodPreferenceValue()) / 3; // maximum deviation is 3
        double ageDifferenceScore = 1 - Math.abs(clusterAverageAgeGroup(cluster) - newPairCandidate.getAverageAgeGroup()) / 8; // maximum deviation is 8
        List<Pair> newCluster = Stream.concat(cluster.stream(), Stream.of(newPairCandidate)).collect(Collectors.toList());
        double genderDiversityScore = 1 - 2 * Math.abs(0.5 - clusterFemaleProportion(newCluster)); // maximum deviation is 0.5
        double pathLengthScore = getPathLengthScore(cluster, newCluster, partyLocation);
        double numberOfElementsScore = 1.0;

        return getWeighting(foodPreference) * foodPreferenceScore
                + getWeighting(ageDifference) * ageDifferenceScore
                + getWeighting(genderDiversity) * genderDiversityScore
                + getWeighting(pathLength) * pathLengthScore
                + getWeighting(numberOfElements) * numberOfElementsScore;
//        return 0.0; // to remove optimization from algorithm
    }

    protected static void findPairsForCluster(List<Pair> validCandidates, List<Pair> cluster, List<Pair> availablePairs, List<Pair> eventPairs,
                                              int foodPreference, int ageDifference, int genderDiversity, int pathLength, int numberOfElements,
                                              Location partyLocation) {
        while (cluster.size() < 9 && !validCandidates.isEmpty()) {
            // shuffle the list to allow more flexibility in finding possible pairs
            Collections.shuffle(validCandidates);

            // Sort validCandidates based on the scoring method
            validCandidates.sort(Comparator.comparingDouble((Pair pair)
                    -> calculatePairScore(pair, cluster, foodPreference, ageDifference, genderDiversity, pathLength, numberOfElements, partyLocation)).reversed());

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
