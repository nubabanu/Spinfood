import java.util.ArrayList;
import java.util.List;

/**
 * Jedes Pärchen sollte 2 Teilnehmer enthalten...
 */
public class Pärchen {
    private List<Teilnehmer> teilnehmende;

    public Pärchen(Teilnehmer person1, Teilnehmer person2) {
        teilnehmende = new ArrayList<>(2);
        teilnehmende.add(person1);
        teilnehmende.add(person2);
    }

    /**
     *
     * @return
     */
    public List<Teilnehmer> getTeilnehmende() {
        return teilnehmende;
    }

    /**
     *
     * @param teilnehmende
     */
    public void setTeilnehmende(List<Teilnehmer> teilnehmende) {
        this.teilnehmende = teilnehmende;
    }
}
