import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/**
 * Represents a group of participants, which consists of three pairs.
 */
public class Group {
    // TODO: may need to label each group as appetizer/main/dessert
    private List<Pair> pairs;
    private Integer number;

    public Group(Pair pair1, Pair pair2, Pair pair3) {
        this.pairs = Arrays.asList(pair1, pair2, pair3);
    }

    public List<Pair> getPairs() {
        return pairs;
    }

    public void setPairs(List<Pair> pairs) {
        this.pairs = pairs;
    }

    public Integer getNumber() {
        return number;
    }

    public void setNumber(Integer number) {
        this.number = number;
    }
}
