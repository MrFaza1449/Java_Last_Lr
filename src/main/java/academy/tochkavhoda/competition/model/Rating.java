package academy.tochkavhoda.competition.model;

public class Rating {
    private final String id;
    private final String expertId;
    private final String applicationId;
    private int score; // 1..5

    public Rating(String id, String expertId, String applicationId, int score) {
        this.id = id; this.expertId = expertId; this.applicationId = applicationId; this.score = score;
    }
    public String getId() { return id; }
    public String getExpertId() { return expertId; }
    public String getApplicationId() { return applicationId; }
    public int getScore() { return score; }
    public void setScore(int score) { this.score = score; }
}
