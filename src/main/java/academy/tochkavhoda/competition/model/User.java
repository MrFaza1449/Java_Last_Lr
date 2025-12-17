package academy.tochkavhoda.competition.model;

import java.util.Objects;

public abstract class User {

    protected final String id;
    protected final String firstName;
    protected final String lastName;
    protected final String login;
    protected final String password;

    protected User(String id, String firstName, String lastName, String login, String password) {
        this.id = id;
        this.firstName = firstName;
        this.lastName = lastName;
        this.login = login;
        this.password = password;
    }

    public String getId() {
        return id;
    }

    public String getFirstName() {
        return firstName;
    }

    public String getLastName() {
        return lastName;
    }

    public String getLogin() {
        return login;
    }

    public String getPassword() {
        return password;
    }

    @Override
    public boolean equals(Object o) {
        return this == o || (o instanceof User && Objects.equals(id, ((User) o).id));
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }
}

