package academy.tochkavhoda.competition.model;

import java.util.List;
import java.util.Objects;

public class Expert {
    private final String id;
    private final String firstName;
    private final String lastName;
    private final List<String> topics;
    private final String login;
    private final String password;

    public Expert(String id, String firstName, String lastName, List<String> topics, String login, String password) {
        this.id = id; this.firstName = firstName; this.lastName = lastName; this.topics = topics; this.login = login; this.password = password;
    }
    public String getId() { return id; }
    public String getFirstName() { return firstName; }
    public String getLastName() { return lastName; }
    public List<String> getTopics() { return topics; }
    public String getLogin() { return login; }
    public String getPassword() { return password; }

    @Override
    public boolean equals(Object o) { return this == o || (o instanceof Expert && Objects.equals(id, ((Expert)o).id)); }
    @Override
    public int hashCode() { return Objects.hash(id); }
}
