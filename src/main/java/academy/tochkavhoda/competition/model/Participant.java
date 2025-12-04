package academy.tochkavhoda.competition.model;

import java.util.Objects;

public class Participant {
    private final String id;
    private final String firstName;
    private final String lastName;
    private final String companyName;
    private final String login;
    private final String password;

    public Participant(String id, String firstName, String lastName, String companyName, String login, String password) {
        this.id = id; this.firstName = firstName; this.lastName = lastName;
        this.companyName = companyName; this.login = login; this.password = password;
    }
    public String getId() { return id; }
    public String getFirstName() { return firstName; }
    public String getLastName() { return lastName; }
    public String getCompanyName() { return companyName; }
    public String getLogin() { return login; }
    public String getPassword() { return password; }

    @Override
    public boolean equals(Object o) { return this == o || (o instanceof Participant && Objects.equals(id, ((Participant)o).id)); }
    @Override
    public int hashCode() { return Objects.hash(id); }
}
