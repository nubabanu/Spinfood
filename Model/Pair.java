import java.util.List;

public class Pair {
    private List<Participant> participants;

    public Pair(List<Participant> participants) {
        this.participants = participants;
    }

    public void setParticipants(List<Participant> participants) {
        this.participants = participants;
    }

    public List<Participant> getParticipants() {
        return participants;
    }
}
