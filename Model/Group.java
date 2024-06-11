import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/**
 * Represents a group of participants, which consists of three pairs.
 */
public class Group {
    private Course course;
    private FoodPreference foodPreference;// 6.1 "Für die Wahl des Gerichts einer Gruppe ist die Hauptessensvorliebe der Gruppe entscheidend."
    private List<Pair> groupPairs;
    private Integer number;
    private Pair kitchenOwner;

    public Group(List<Pair> groupPairs, FoodPreference foodPreference, Course course, Pair kitchenOwner) {
        this.groupPairs = new ArrayList<>(3);
        this.foodPreference = foodPreference;
        this.course = course;
        this.kitchenOwner = kitchenOwner;
    }

    public List<Pair> getGroupPairs() {return groupPairs;}
    public void setGroupPairs(List<Pair> groupPairs) {this.groupPairs = groupPairs;}

    public Integer getNumber() {
        return number;
    }

    public void setNumber(Integer number) {
        this.number = number;
    }

    public FoodPreference getFoodPreference() {
        return foodPreference;
    }
    public void setFoodPreference(FoodPreference foodPreference) {
        this.foodPreference = foodPreference;
    }

    public Course getCourse() {return course;}
    public void setCourse(Course course) {this.course = course;}

    public Pair getKitchenOwner() { return kitchenOwner; }
    public void setKitchenOwner(Pair kitchenOwner) { this.kitchenOwner = kitchenOwner; }




}
