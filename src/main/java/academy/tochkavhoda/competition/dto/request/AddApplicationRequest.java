package academy.tochkavhoda.competition.dto.request;

import java.util.List;
public class AddApplicationRequest {
    public String title;
    public String description;
    public List<String> directions;
    public long requestedAmount;
    public AddApplicationRequest() {}
}
