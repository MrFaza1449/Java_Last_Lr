package academy.tochkavhoda.competition.model;

import java.util.List;

public class Application {
    private final String id;
    private final String participantId;
    private final String title;
    private final String description;
    private final List<String> directions;
    private final long requestedAmount;
    private boolean canceled = false;
    // рейтинги хранятся в бд как отдельные объекты рейтинга
    public Application(String id, String participantId, String title, String description, List<String> directions, long requestedAmount) {
        this.id = id; this.participantId = participantId; this.title = title; this.description = description; this.directions = directions; this.requestedAmount = requestedAmount;
    }
    public String getId() { return id; }
    public String getParticipantId() { return participantId; }
    public String getTitle() { return title; }
    public String getDescription() { return description; }
    public List<String> getDirections() { return directions; }
    public long getRequestedAmount() { return requestedAmount; }
    public boolean isCanceled() { return canceled; }
    public void setCanceled(boolean canceled) { this.canceled = canceled; }
}
