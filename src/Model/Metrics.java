package Model;

public class Metrics {

    protected static int measurePairAgeGroupDifference(Pair pair) {
        int ageDifference = Math.abs(pair.getParticipant1().getAgeGroup() - pair.getParticipant2().getAgeGroup());
        pair.setAgeDifference(ageDifference);
        return pair.getAgeDifference();
    }

    protected static int measurePairPreferenceDeviation(Pair pair) {
        int foodPreferenceDeviation = pair.getParticipant1().getFoodPreferenceValue() - pair.getParticipant2().getFoodPreferenceValue();
        pair.setPreferenceDeviation(foodPreferenceDeviation);
        return pair.getPreferenceDeviation();
    }

    protected static double measurePairFemaleProportion(Pair pair) {
        int countFemale = 0;
        if (pair.getParticipant1().getGender() == Gender.FEMALE) countFemale++;
        if (pair.getParticipant2().getGender() == Gender.FEMALE) countFemale++;
        pair.setFemaleProportion((double) countFemale/2);
        return pair.getFemaleProportion();
    }
}
