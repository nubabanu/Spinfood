package Model;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.util.*;

import static org.junit.jupiter.api.Assertions.*;

public class GroupAlgorithmTest {
    GroupAlgorithm groupAlgorithm = new GroupAlgorithm();
    private SpinfoodEvent spinfoodEvent;
    private Participant Alice, Bob, Jane, Joe, Zuhal, Numan, Dilek, Ali;
    private Pair pair1, pair2, pair3, pair4, pair5, pair6, pair7, pair8, pair9, pair10;
    private Group group1, group2;
    List<Pair> pairs = new ArrayList<>();
    List<Group> groups = new ArrayList<>();
    private Map<Pair, Course> pairCourseMap;
    private Map<Pair, Course> courseAssignments;


    @BeforeEach
    public void setUp() {
        spinfoodEvent = new SpinfoodEvent(new Location(0.0, 0.0));
        Alice = new Participant("1", "Alice", FoodPreference.MEAT, 25, Gender.FEMALE, new Kitchen(KitchenExists.MAYBE, 3, 8.673368271555807, 50.5941282715558));
        Bob = new Participant("2", "Bob", FoodPreference.MEAT, 30, Gender.MALE, new Kitchen(KitchenExists.YES, 1, 8.718914539788807, 50.590899839788804));
        Jane = new Participant("3", "Jane", FoodPreference.MEAT, 25, Gender.FEMALE, new Kitchen(KitchenExists.MAYBE, 3, 8.673368271555807, 50.5941282715558));
        Joe = new Participant("4", "Joe", FoodPreference.VEGAN, 25, Gender.MALE, new Kitchen(KitchenExists.MAYBE, 3, 8.673368271555808, 50.5941282715559));
        Zuhal = new Participant("5", "Zuhal", FoodPreference.MEAT, 25, Gender.FEMALE, new Kitchen(KitchenExists.MAYBE, 3, 8.673368271555831, 50.5941282715531));
        Numan = new Participant("6", "Numan", FoodPreference.MEAT, 25, Gender.MALE, new Kitchen(KitchenExists.MAYBE, 3, 8.673368271555862, 50.5941282715562));
        Dilek = new Participant("7", "Dilek", FoodPreference.MEAT, 25, Gender.FEMALE, new Kitchen(KitchenExists.MAYBE, 3, 8.123456789, 8.123456789));
        Ali = new Participant("8", "Ali", FoodPreference.MEAT, 25, Gender.MALE, new Kitchen(KitchenExists.MAYBE, 3, 8.123456789, 8.123456789));


        pair1 = new Pair(Alice, Bob, FoodPreference.MEAT, false);
        pair2 = new Pair(Jane, Joe, FoodPreference.VEGAN, false);
        pair3 = new Pair(Zuhal, Numan, FoodPreference.MEAT, false);
        pair4 = new Pair(Dilek, Ali, FoodPreference.MEAT, false);
        pair5 = new Pair(Alice, Bob, FoodPreference.MEAT, false);
        pair6 = new Pair(Jane, Joe, FoodPreference.MEAT, false);
        pair7 = new Pair(Zuhal, Numan, FoodPreference.MEAT, false);
        pair8 = new Pair(Dilek, Ali, FoodPreference.MEAT, false);
        pair9 = new Pair(Alice, Bob, FoodPreference.MEAT, false);
        pair10 = new Pair(Jane, Joe, FoodPreference.MEAT, false);

        group1 = new Group(Arrays.asList(pair1, pair2, pair3), FoodPreference.MEAT, Course.APPETIZER, pair2);
        group2 = new Group(Arrays.asList(pair1, pair2, pair4), FoodPreference.MEAT, Course.APPETIZER, pair4);

        group1.setGroupPairs(Arrays.asList(pair1, pair2, pair3));
        group2.setGroupPairs(Arrays.asList(pair1, pair2, pair4));

        pairs = spinfoodEvent.getPairs();
        groups = spinfoodEvent.getGroups();

        pairCourseMap = new HashMap<>();

    }

    private void configurePairsForCooking(Pair cookablePair) {
        // Reset cooking status
        for (Pair pair : Arrays.asList(pair1, pair2, pair3, pair4)) {
            pair.setHasCooked(false);
        }
        // Enable only the specified pair to cook
        if (cookablePair != null) {
            cookablePair.setHasCooked(true);
        }
    }

    /**
     * Tests the getKitchenUsage method.
     * Verifies that the kitchen usage count is correct after pairs have cooked.
     */
    @Test
    public void testGetKitchenUsage() {
        Kitchen kitchen1 = new Kitchen(KitchenExists.YES, 1, 0.0, 0.0);
        Kitchen kitchen2 = new Kitchen(KitchenExists.YES, 2, 1.0, 1.0);

        Participant participant1 = new Participant("1", "Person1", FoodPreference.MEAT, 25, Gender.MALE, kitchen1);
        Participant participant2 = new Participant("2", "Person2", FoodPreference.VEGAN, 30, Gender.FEMALE, kitchen1);
        Participant participant3 = new Participant("3", "Person3", FoodPreference.VEGGIE, 28, Gender.MALE, kitchen2);

        Pair pair1 = new Pair(participant1, participant2, FoodPreference.VEGAN, false);
        Pair pair2 = new Pair(participant3, participant2, FoodPreference.VEGGIE, false);//
        pair1.setHasCooked(true);
        pair2.setHasCooked(true);

        spinfoodEvent.getPairs().add(pair1);
        spinfoodEvent.getPairs().add(pair2);

        assertEquals(1, groupAlgorithm.getKitchenUsage(kitchen1, spinfoodEvent.getPairs()));
        assertEquals(1, groupAlgorithm.getKitchenUsage(kitchen2, spinfoodEvent.getPairs()));
    }

    /**
     * Tests the findPairsWithoutGroups method with no pairs and no groups.
     * Verifies that the method returns an empty list under these conditions.
     */
    @Test
    public void testFindPairsWithoutGroups_NoPairsNoGroups() {
        assertTrue(groupAlgorithm.findPairsWithoutGroups(new ArrayList<>(), new ArrayList<>()).isEmpty());
    }

    /**
     * Tests the findPairsWithoutGroups method with pairs but no groups.
     * Verifies that the method returns all pairs, as none are in groups.
     */
    @Test
    public void testFindPairsWithoutGroups_PairsNoGroups() {
        pairs.addAll(Arrays.asList(pair1, pair2, pair3));
        List<Pair> result = groupAlgorithm.findPairsWithoutGroups(pairs, new ArrayList<>());
        assertEquals(3, result.size());
        assertTrue(result.containsAll(Arrays.asList(pair1, pair2, pair3)));
    }

    /**
     * Tests the findPairsWithoutGroups method with no pairs but some groups exist.
     * Verifies that the method returns an empty list since there are no pairs to evaluate.
     */
    @Test
    public void testFindPairsWithoutGroups_NoPairsSomeGroups() {
        assertTrue(groupAlgorithm.findPairsWithoutGroups(new ArrayList<>(), Arrays.asList(group1, group2)).isEmpty());
    }

    /**
     * Tests the findPairsWithoutGroups method with some pairs in groups.
     * Verifies that the method returns pairs that are not part of any group.
     */
    @Test
    public void testFindPairsWithoutGroups_PairsInGroups() {
        pairs.addAll(Arrays.asList(pair1, pair2, pair3, pair4));
        groups.add(group1);
        List<Pair> result = groupAlgorithm.findPairsWithoutGroups(pairs, groups);
        assertEquals(1, result.size());
        assertTrue(result.contains(pair4));
    }

    /**
     * Tests the findPairsWithoutGroups method where all pairs are included in groups.
     * Verifies that the method returns an empty list, as all pairs are part of groups.
     */
    @Test
    public void testFindPairsWithoutGroups_AllPairsInGroups() {
        pairs.addAll(Arrays.asList(pair1, pair2, pair3));
        groups.addAll(Arrays.asList(group1));
        List<Pair> result = groupAlgorithm.findPairsWithoutGroups(pairs, groups);
        assertTrue(result.isEmpty());
    }

    /**
     * Tests the findPairsWithGroups method with no pairs.
     * Verifies that the method returns an empty list as there are no pairs to check.
     */
    @Test
    public void testFindPairsWithGroups_NoPairs() {
        List<Pair> result = GroupAlgorithm.findPairsWithGroups(new ArrayList<>(), groups);
        assertTrue(result.isEmpty(), "No pairs should result in an empty return");
    }

    /**
     * Tests the findPairsWithGroups method with no groups.
     * Verifies that the method returns an empty list as there are no groups to check pair membership.
     */
    @Test
    public void testFindPairsWithGroups_NoGroups() {
        List<Pair> result = GroupAlgorithm.findPairsWithGroups(pairs, new ArrayList<>());
        assertTrue(result.isEmpty(), "No groups should result in an empty return");
    }

    /**
     * Tests the findPairsWithGroups method where all pairs are part of at least one group.
     * Verifies that all pairs are returned since they meet the criteria of being in a group.
     */
    @Test
    public void testFindPairsWithGroups_AllPairsInGroups() {
        pairs.add(pair1);
        pairs.add(pair2);
        pairs.add(pair3);
        groups.add(group1);
        List<Pair> result = GroupAlgorithm.findPairsWithGroups(pairs, groups);
        assertEquals(3, result.size(), "All pairs should be returned");
    }

    /**
     * Tests the findPairsWithGroups method with some pairs not in any groups.
     * Verifies that only the pairs which are part of groups are returned.
     */
    @Test
    public void testFindPairsWithGroups_PartiallyInGroups() {
        pairs.add(pair1);
        pairs.add(pair2);
        pairs.add(pair3);
        pairs.add(pair4);
        groups.add(group1);
        List<Pair> result = GroupAlgorithm.findPairsWithGroups(pairs, groups);
        assertEquals(3, result.size(), "Only pairs in groups should be returned");
        assertTrue(result.containsAll(Arrays.asList(pair1, pair2, pair3)), "Pairs in groups should be returned");
        assertFalse(result.contains(pair4));
    }

    /**
     * Tests the findPairsWithGroups method where none of the pairs are in groups.
     * Verifies that an empty list is returned since no pairs meet the criteria of being in a group.
     */
    @Test
    public void testFindPairsWithGroups_NoneInGroups() {
        pairs.add(pair4);
        groups.add(group1);
        List<Pair> result = GroupAlgorithm.findPairsWithGroups(pairs, groups);
        assertTrue(result.isEmpty(), "No pairs in groups should result in an empty return");
    }


    /**
     * Tests the exclusion of the same pair being considered as a candidate for grouping.
     * Ensures that a pair does not include itself as a valid candidate.
     */
    @Test
    public void testFindValidCandidatesForGroups_SelfComparisonExclusion() {
        List<Pair> candidates = GroupAlgorithm.findValidCandidatesForGroups(pair1, Arrays.asList(pair1, pair2, pair3, pair4), pairs);
        assertFalse(candidates.contains(pair1), "The method should exclude the same pair from the results.");
    }

    /**
     * Tests the exclusion of pairs with conflicting food preferences.
     * Verifies that pairs with incompatible food preferences are not considered valid candidates.
     */
    @Test
    public void testFindValidCandidatesForGroups_FoodPreferenceIncompatibility() {
        pair2.setFoodPreference(FoodPreference.VEGAN);
        List<Pair> candidates = GroupAlgorithm.findValidCandidatesForGroups(pair1, Arrays.asList(pair2), pairs);
        assertTrue(candidates.isEmpty(), "Pairs with conflicting food preferences should be excluded.");
    }

    /**
     * Tests the exclusion of pairs that share the same kitchen.
     * Ensures that pairs using the same kitchen are not considered valid candidates to avoid resource conflicts.
     */
    @Test
    public void testFindValidCandidatesForGroups_SameKitchenExclusion() {
        pair2.getParticipants().get(0).setKitchen(pair1.getParticipants().get(0).getKitchen());
        List<Pair> candidates = GroupAlgorithm.findValidCandidatesForGroups(pair1, Arrays.asList(pair2), pairs);
        assertTrue(candidates.isEmpty(), "Pairs with the same kitchen should be excluded.");
    }

    /**
     * Tests the exclusion of pairs that are located in the same kitchen location.
     * Verifies that pairs from the same kitchen location are not considered valid candidates to ensure diversity and resource distribution.
     */
    @Test
    public void testFindValidCandidatesForGroups_SameKitchenLocationExclusion() {
        pair2.getParticipants().get(0).getKitchen().setLocation(pair1.getParticipants().get(0).getKitchen().getLocation());
        List<Pair> candidates = GroupAlgorithm.findValidCandidatesForGroups(pair1, Arrays.asList(pair2), pairs);
        assertTrue(candidates.isEmpty(), "Pairs with the same kitchen location should be excluded.");
    }

    /**
     * Tests the exclusion of pairs from kitchens that have been used beyond a certain limit.
     * Ensures that pairs from overly utilized kitchens are not considered to maintain fair resource usage.
     */
    @Test
    public void testFindValidCandidatesForGroups_KitchenUsageLimitExclusion() {
        // Simulate the scenario where pair2's kitchen has been used 3 times
        for (int i = 0; i < 3; i++) pairs.add(pair2);
        List<Pair> candidates = GroupAlgorithm.findValidCandidatesForGroups(pair1, Arrays.asList(pair2), pairs);
        assertTrue(candidates.isEmpty(), "Pairs from an overused kitchen should be excluded.");
    }

    /**
     * Tests the exclusion of pairs from kitchens that have already exceeded a count limit within the event.
     * Ensures that resource constraints are adhered to by not considering pairs from frequently counted kitchens.
     */
    @Test
    public void testFindValidCandidatesForGroups_KitchenCountLimitExclusion() {
        // Simulate the scenario where the kitchen count for pair2's kitchen exceeds the limit
        for (int i = 0; i < 3; i++) pairs.add(pair2);
        List<Pair> candidates = GroupAlgorithm.findValidCandidatesForGroups(pair1, Arrays.asList(pair2), pairs);
        assertTrue(candidates.isEmpty(), "Pairs from a kitchen counted too many times should be excluded.");
    }

    /**
     * Tests the inclusion of valid candidates that meet all criteria for forming a group.
     * Verifies that pairs meeting all specified criteria are correctly identified as valid candidates.
     */
    @Test
    public void testFindValidCandidatesForGroups_ValidCandidateIncluded() {
        // Assuming all conditions are met for pair4 to be a valid candidate
        List<Pair> candidates = GroupAlgorithm.findValidCandidatesForGroups(pair1, Arrays.asList(pair4), pairs);
        assertTrue(candidates.contains(pair4), "Valid pairs meeting all criteria should be included.");
    }


    /**
     * Tests the numberTheGroups method.
     * Verifies that groups are correctly numbered.
     */
    @Test
    public void testNumberTheGroups() {
        Kitchen kitchen1 = new Kitchen(KitchenExists.YES, 1, 0.0, 0.0);
        Kitchen kitchen2 = new Kitchen(KitchenExists.YES, 2, 1.0, 1.0);
        Kitchen kitchen3 = new Kitchen(KitchenExists.YES, 3, 2.0, 2.0);

        Participant participant1 = new Participant("1", "Person1", FoodPreference.MEAT, 25, Gender.MALE, kitchen1);
        Participant participant2 = new Participant("2", "Person2", FoodPreference.VEGAN, 30, Gender.FEMALE, kitchen1);
        Participant participant3 = new Participant("3", "Person3", FoodPreference.VEGGIE, 28, Gender.MALE, kitchen2);
        Participant participant4 = new Participant("4", "Person4", FoodPreference.NONE, 26, Gender.MALE, kitchen3);
        Participant participant5 = new Participant("5", "Person5", FoodPreference.NONE, 29, Gender.MALE, kitchen3);
        Participant participant6 = new Participant("6", "Person6", FoodPreference.NONE, 27, Gender.FEMALE, kitchen3);

        Pair pair1 = new Pair(participant1, participant2, FoodPreference.VEGAN, false);
        Pair pair2 = new Pair(participant3, participant4, FoodPreference.NONE, false);
        Pair pair3 = new Pair(participant5, participant6, FoodPreference.NONE, false);

        Group group1 = new Group(Arrays.asList(pair1, pair2, pair3), FoodPreference.NONE, Course.APPETIZER, pair1);
        Group group2 = new Group(Arrays.asList(pair1, pair2, pair3), FoodPreference.NONE, Course.MAIN, pair2);
        Group group3 = new Group(Arrays.asList(pair1, pair2, pair3), FoodPreference.NONE, Course.DESSERT, pair3);

        spinfoodEvent.getGroups().add(group1);
        spinfoodEvent.getGroups().add(group2);
        spinfoodEvent.getGroups().add(group3);

        spinfoodEvent.numberTheGroups();
        assertEquals(1, spinfoodEvent.getGroups().get(0).getNumber());
        assertEquals(2, spinfoodEvent.getGroups().get(1).getNumber());
        assertEquals(3, spinfoodEvent.getGroups().get(2).getNumber());
    }


    /**
     * Tests the findGroupFoodPreference method when at least one pair prefers VEGAN.
     * Verifies that VEGAN is returned if any pair in the group prefers it.
     */
    @Test
    public void testFindGroupFoodPreference_WithVeganPreference() {
        Pair veganPair = new Pair(Alice, Joe, FoodPreference.VEGAN, false);
        Pair meatPair1 = new Pair(Bob, Jane, FoodPreference.MEAT, false);
        Pair meatPair2 = new Pair(Zuhal, Numan, FoodPreference.MEAT, false);
        assertEquals(FoodPreference.VEGAN, GroupAlgorithm.findGroupFoodPreference(veganPair, meatPair1, meatPair2),
                "VEGAN should be returned when at least one pair prefers VEGAN.");
    }

    /**
     * Tests the findGroupFoodPreference method when no pairs prefer VEGAN but at least one prefers VEGGIE.
     * Verifies that VEGGIE is returned if any pair in the group prefers it and none prefer VEGAN.
     */
    @Test
    public void testFindGroupFoodPreference_WithVeggiePreference() {
        Pair veggiePair = new Pair(Alice, Jane, FoodPreference.VEGGIE, false);
        Pair meatPair1 = new Pair(Bob, Zuhal, FoodPreference.MEAT, false);
        Pair meatPair2 = new Pair(Numan, Dilek, FoodPreference.MEAT, false);
        assertEquals(FoodPreference.VEGGIE, GroupAlgorithm.findGroupFoodPreference(meatPair1, veggiePair, meatPair2),
                "VEGGIE should be returned when no pair prefers VEGAN but at least one prefers VEGGIE.");
    }

    /**
     * Tests the findGroupFoodPreference method when all pairs prefer MEAT.
     * Verifies that MEAT is returned when no pairs prefer VEGAN or VEGGIE.
     */
    @Test
    public void testFindGroupFoodPreference_WithAllMeatPreference() {
        Pair meatPair1 = new Pair(Alice, Bob, FoodPreference.MEAT, false);
        Pair meatPair2 = new Pair(Jane, Joe, FoodPreference.MEAT, false);
        Pair meatPair3 = new Pair(Zuhal, Numan, FoodPreference.MEAT, false);
        assertEquals(FoodPreference.MEAT, GroupAlgorithm.findGroupFoodPreference(meatPair1, meatPair2, meatPair3),
                "MEAT should be returned when all pairs prefer MEAT.");
    }

    /**
     * Tests if a pair can cook when the pair has not cooked, kitchen usage is below threshold,
     * and the kitchen is available.
     */
    @Test
    public void testPairCanCook_AllConditionsMet() {
        pair1.setHasCooked(false);
        // Assume getKitchenUsage returns less than 3 and kitchen is available
        assertTrue(GroupAlgorithm.checkIfPairCanCook(pair1, Course.APPETIZER, pairs, groups));
    }

    /**
     * Tests if a pair cannot cook because the pair has already cooked.
     */
    @Test
    public void testPairCannotCook_AlreadyCooked() {
        pair1.setHasCooked(true);
        assertFalse(GroupAlgorithm.checkIfPairCanCook(pair1, Course.APPETIZER, pairs, groups));
    }

    /**
     * Tests if a pair cannot cook because the kitchen usage exceeds the allowed limit.
     */
    @Test
    public void testPairCannotCook_KitchenOverLimit() {
        pair1.setHasCooked(false);
        pair2.getParticipant1().setKitchen(pair1.getKitchen());
        pair2.setHasCooked(true);
        for (int i = 0; i < 3; i++) pairs.add(pair2);
        assertFalse(GroupAlgorithm.checkIfPairCanCook(pair1, Course.APPETIZER, pairs, groups));
    }

    /**
     * Tests if a pair cannot cook because their kitchen is not available for the course.
     */
    @Test
    public void testPairCannotCook_KitchenUnavailable() {
        pair4.setHasCooked(false);
        pair2.getParticipant1().setKitchen(pair4.getKitchen());
        pair2.setHasCooked(true);
        group1.setCourse(Course.APPETIZER);
        group1.setKitchenOwner(pair2);
        groups.add(group1);

        assertFalse(GroupAlgorithm.checkIfPairCanCook(pair4, Course.APPETIZER, pairs, groups));
    }

    /**
     * Tests that a kitchen is not available if another group has already booked it for the same course at the same location.
     */
    @Test
    public void testKitchenNotAvailable_SameCourseAndLocation() {
        pair4.getParticipant1().setKitchen(pair2.getKitchen());
        groups.addAll(Arrays.asList(group1, group2));
        assertFalse(GroupAlgorithm.checkIfPairsKitchenAvailable(pair2, Course.APPETIZER, groups),
                "Kitchen should not be available as it is booked for the same course and location.");
    }

    /**
     * Tests that a kitchen is available if no group has booked it for the same course at the same location.
     */
    @Test
    public void testKitchenAvailable_DifferentLocation() {
        Participant newParticipant = new Participant("9", "New Person", FoodPreference.MEAT, 26, Gender.FEMALE, new Kitchen(KitchenExists.YES, 4, 10.0, 10.0));
        Pair newPair = new Pair(newParticipant, Ali, FoodPreference.MEAT, false);
        assertTrue(GroupAlgorithm.checkIfPairsKitchenAvailable(newPair, Course.APPETIZER, groups),
                "Kitchen should be available as no group has booked it at this new location.");
    }

    /**
     * Tests that a kitchen is available if it is booked for a different course even though the location is the same.
     */
    @Test
    public void testKitchenAvailable_DifferentCourse() {
        assertTrue(GroupAlgorithm.checkIfPairsKitchenAvailable(pair1, Course.MAIN, groups),
                "Kitchen should be available as it is booked for a different course.");
    }

    /**
     * Tests that a kitchen is available if there are no groups with a kitchen owner.
     */
    @Test
    public void testKitchenAvailable_NoKitchenOwner() {
        groups.clear();
        assertTrue(GroupAlgorithm.checkIfPairsKitchenAvailable(pair1, Course.APPETIZER, groups),
                "Kitchen should be available as there are no kitchen owners in any group.");
    }


    /**
     * Test to ensure the correct course number is returned when the pair is the kitchen owner for an appetizer.
     */
    @Test
    public void testFindWhichCourse_Appetizer() {
        groups.add(group1);
        int courseNumber = GroupAlgorithm.findWhichCourse(pair2, groups);
        assertEquals(1, courseNumber, "Expected course number for appetizer is 1");
    }

    /**
     * Test to ensure the correct course number is returned when the pair is the kitchen owner for a main course.
     */
    @Test
    public void testFindWhichCourse_MainCourse() {
        group1.setCourse(Course.MAIN);
        groups.add(group1);
        int courseNumber = GroupAlgorithm.findWhichCourse(pair2, groups);
        assertEquals(2, courseNumber, "Expected course number for main course is 2");
    }

    /**
     * Test to ensure the correct course number is returned when the pair is the kitchen owner for a dessert.
     */
    @Test
    public void testFindWhichCourse_Dessert() {
        group1.setCourse(Course.DESSERT);
        groups.add(group1);
        int courseNumber = GroupAlgorithm.findWhichCourse(pair2, groups);
        assertEquals(3, courseNumber, "Expected course number for dessert is 3");
    }

    /**
     * Test to ensure the method returns 0 when the pair does not match any kitchen owner in any group.
     */
    @Test
    public void testFindWhichCourse_NoMatch() {
        Pair unmatchedPair = new Pair(new Participant("5", "New", FoodPreference.VEGAN, 30, Gender.FEMALE, new Kitchen(KitchenExists.YES, 0,8.673368271555807, 50.5941282715558)), new Participant("6", "Another", FoodPreference.VEGAN, 35, Gender.MALE,new Kitchen(KitchenExists.YES, 0,8.673368271555807, 50.5941282715558)), FoodPreference.MEAT, false);
        int courseNumber = GroupAlgorithm.findWhichCourse(unmatchedPair, groups);
        assertEquals(0, courseNumber, "Expected course number when no match is found should be 0");
    }

    /**
     * Tests creating a group where the first pair can cook and becomes the kitchen owner.
     */
    @Test
    public void testHandleCreateGroup_FirstPairCanCook() {
        configurePairsForCooking(pair1);
        List<Group> result = new ArrayList<>();
        groupAlgorithm.handleCreateGroup(result, pairCourseMap, pair1, pair2, pair3, Course.APPETIZER, pairs, groups);
        assertEquals(1, result.size());
        assertEquals(pair1, result.get(0).getKitchenOwner());
    }

    /**
     * Tests creating a group where the second pair can cook and becomes the kitchen owner.
     */
    @Test
    public void testHandleCreateGroup_SecondPairCanCook() {
        configurePairsForCooking(pair2);
        List<Group> result = new ArrayList<>();
        groupAlgorithm.handleCreateGroup(result, pairCourseMap, pair1, pair2, pair3, Course.APPETIZER, pairs, groups);
        assertEquals(pair2, result.get(0).getKitchenOwner());
    }

    /**
     * Tests creating a group where the third pair can cook and becomes the kitchen owner.
     */
    @Test
    public void testHandleCreateGroup_ThirdPairCanCook() {
        configurePairsForCooking(pair3);
        List<Group> result = new ArrayList<>();
        groupAlgorithm.handleCreateGroup(result, pairCourseMap, pair1, pair2, pair3, Course.APPETIZER, pairs, groups);
        assertEquals(pair3, result.get(0).getKitchenOwner());
    }

    /**
     * Tests creating a group where no pairs can cook, resulting in no kitchen owner being set.
     */
    @Test
    public void testHandleCreateGroup_NoPairCanCook() {
        configurePairsForCooking(null); // No pair can cook
        List<Group> result = new ArrayList<>();
        groupAlgorithm.handleCreateGroup(result, pairCourseMap, pair1, pair2, pair3, Course.APPETIZER, pairs, groups);
        assertNull(result.get(0).getKitchenOwner());
    }

    /**
     * Tests that the correct courses are assigned to exactly nine pairs.
     */
    @Test
    public void testAssignCourses_ExactNinePairs() {
        pairs = Arrays.asList(pair1, pair2, pair3, pair4, pair5, pair6, pair7, pair8, pair9);
        courseAssignments = GroupAlgorithm.assignCourses(pairs);
        assertEquals(Course.DESSERT, courseAssignments.get(pair1));
        assertEquals(Course.DESSERT, courseAssignments.get(pair2));
        assertEquals(Course.DESSERT, courseAssignments.get(pair3));
        assertEquals(Course.MAIN, courseAssignments.get(pair4));
        assertEquals(Course.MAIN, courseAssignments.get(pair5));
        assertEquals(Course.MAIN, courseAssignments.get(pair6));
        assertEquals(Course.APPETIZER, courseAssignments.get(pair7));
        assertEquals(Course.APPETIZER, courseAssignments.get(pair8));
        assertEquals(Course.APPETIZER, courseAssignments.get(pair9));
    }

    /**
     * Tests that no exceptions are thrown and the method behaves correctly with fewer than nine pairs.
     */
    @Test
    public void testAssignCourses_LessThanNinePairs() {
        pairs = Arrays.asList(pair1, pair2, pair3); // Only three pairs
        courseAssignments = GroupAlgorithm.assignCourses(pairs);
        assertNull(courseAssignments);
    }

    /**
     * Tests that extra pairs beyond the ninth are not assigned courses.
     */
    @Test
    public void testAssignCourses_MoreThanNinePairs() {
        pairs = Arrays.asList(pair1, pair2, pair3, pair4, pair5, pair6, pair7, pair8, pair9, pair10); // Ten pairs
        courseAssignments = GroupAlgorithm.assignCourses(pairs);
        assertEquals(9, courseAssignments.size());
        assertTrue(!courseAssignments.containsKey(pair10));
    }

    /**
     * Tests the behavior when an empty list of pairs is provided.
     */
    @Test
    public void testAssignCourses_EmptyList() {
        pairs = Collections.emptyList();
        courseAssignments = GroupAlgorithm.assignCourses(pairs);
        assertNull(courseAssignments);
    }

    /**
     * Tests sorting with an empty list of pairs.
     */
    @Test
    public void testSortByPairFoodPreference_EmptyList() {
        List<Pair> emptyList = Collections.emptyList();
        assertTrue(GroupAlgorithm.sortByPairFoodPreference(emptyList).isEmpty(), "Sorted list should be empty.");
    }

    /**
     * Tests sorting when there is only one pair.
     */
    @Test
    public void testSortByPairFoodPreference_SingleElement() {
        List<Pair> singleList = Collections.singletonList(pair1);
        assertEquals(singleList, GroupAlgorithm.sortByPairFoodPreference(singleList), "Sorted list should be the same as input.");
    }

    /**
     * Tests sorting of pairs with identical food preferences.
     */
    @Test
    public void testSortByPairFoodPreference_IdenticalPreferences() {
        List<Pair> identicalList = Arrays.asList(pair2, pair4); // Both have MEAT preference
        List<Pair> sortedList = GroupAlgorithm.sortByPairFoodPreference(identicalList);
        assertEquals(Arrays.asList(pair2, pair4), sortedList, "Sorted list should maintain the order of pairs.");
    }

    /**
     * Tests sorting of pairs with different food preferences.
     */
    @Test
    public void testSortByPairFoodPreference_DifferentPreferences() {
        pairs.add(pair1);
        pairs.add(pair2);
        pairs.add(pair3);
        pairs.add(pair4);
        pair2.setFoodPreference(FoodPreference.VEGAN);
        pair4.setFoodPreference(FoodPreference.VEGGIE);
        List<Pair> sortedList = GroupAlgorithm.sortByPairFoodPreference(pairs);
        assertEquals(Arrays.asList(pair1, pair3, pair4, pair2), sortedList, "Pairs should be sorted by food preference assuming an inherent order.");
    }


}