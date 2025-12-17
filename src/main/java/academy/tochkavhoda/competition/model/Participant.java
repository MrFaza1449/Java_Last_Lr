package academy.tochkavhoda.competition.model;

public class Participant extends User {

    private final String companyName;

    public Participant(
            String id,
            String firstName,
            String lastName,
            String companyName,
            String login,
            String password
    ) {
        super(id, firstName, lastName, login, password);
        this.companyName = companyName;
    }

    public String getCompanyName() {
        return companyName;
    }
}
