import java.util.List;

/**
 * Represents a group of participants, which consists of three pairs.
 */
public class Group {
    private List<Pair> pairs;

    public Group(List<Pair> pairs) {
        this.pairs = pairs;
    }

    public List<Pair> getPairs() {
        return pairs;
    }

    public void setPairs(List<Pair> pairs) {
        this.pairs = pairs;
    }
}
