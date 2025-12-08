package academy.tochkavhoda.competition.daoimpl;

import academy.tochkavhoda.competition.dao.ApplicationDao;
import academy.tochkavhoda.competition.database.Database;
import academy.tochkavhoda.competition.model.Application;
import academy.tochkavhoda.competition.model.Rating;

import java.util.List;

public class ApplicationDaoImpl implements ApplicationDao {
    private final Database db = Database.getInstance();
    @Override public void insert(Application a) { db.insertApplication(a); }
    @Override public Application getById(String id) { return db.getApplicationById(id); }
    @Override public List<Application> getAll() { return db.getAllApplications(); }
    @Override public void insertRating(Rating r) { db.insertRating(r); }
    @Override public Rating getRatingByExpertAndApplication(String expertId, String appId) { return db.getRatingByExpertAndApplication(expertId, appId); }
    @Override public List<Rating> getRatingsForApplication(String appId) { return db.getRatingsForApplication(appId); }
    @Override public void removeRating(String ratingId) { db.getRatingsForApplication(""); /* no-op placeholder, ratings removed by id in db map */ }
}
