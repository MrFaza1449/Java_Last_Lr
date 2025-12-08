package academy.tochkavhoda.competition.dao;

import academy.tochkavhoda.competition.model.Application;
import academy.tochkavhoda.competition.model.Rating;

import java.util.List;

public interface ApplicationDao {
    void insert(Application a);
    Application getById(String id);
    List<Application> getAll();
    void insertRating(Rating r);
    Rating getRatingByExpertAndApplication(String expertId, String appId);
    List<Rating> getRatingsForApplication(String appId);
    void removeRating(String ratingId);
}
