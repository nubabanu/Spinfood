import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/**
 * Represents a group of participants, which consists of three pairs.
 */
public class Group {
    private Course course;
    private FoodPreference foodPreference; // 6.1 "Für die Wahl des Gerichts einer Gruppe ist die Hauptessensvorliebe der Gruppe entscheidend."
    private Pair pair1;
    private Pair pair2;
    private Pair pair3;
    private Integer number;

    public Group(Pair pair1, Pair pair2, Pair pair3, FoodPreference foodPreference, Course course) {
        this.pair1 = pair1;
        this.pair2 = pair2;
        this.pair3 = pair3;
        this.foodPreference = foodPreference;
        this.course = course;
    }

    public Pair getPair1() {
        return pair1;
    }
    public Pair getPair2() {
        return pair2;
    }
    public Pair getPair3() {
        return pair3;
    }

    public List<Pair> getPairs() {return Arrays.asList(pair1,pair2,pair3);}

    public void setPair1(Pair pair1) {this.pair1 = pair1;}
    public void setPair2(Pair pair2) {this.pair2 = pair2;}
    public void setPair3(Pair pair3) {this.pair3 = pair3;}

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



}
