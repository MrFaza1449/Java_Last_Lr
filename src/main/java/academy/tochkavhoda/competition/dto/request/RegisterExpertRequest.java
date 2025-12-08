package academy.tochkavhoda.competition.dto.request;

import java.util.List;
public class RegisterExpertRequest {
    public String firstName;
    public String lastName;
    public List<String> topics;
    public String login;
    public String password;
    public RegisterExpertRequest() {}
}
