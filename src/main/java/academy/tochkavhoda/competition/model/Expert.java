package academy.tochkavhoda.competition.model;

import java.util.List;

public class Expert extends User {

    private final List<String> topics;

    public Expert(
            String id,
            String firstName,
            String lastName,
            List<String> topics,
            String login,
            String password
    ) {
        super(id, firstName, lastName, login, password);
        this.topics = topics;
    }

    public List<String> getTopics() {
        return topics;
    }
}
