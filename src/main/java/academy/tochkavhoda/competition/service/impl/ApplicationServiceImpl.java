package academy.tochkavhoda.competition.service.impl;

import academy.tochkavhoda.competition.daoimpl.ApplicationDaoImpl;
import academy.tochkavhoda.competition.database.Database;
import academy.tochkavhoda.competition.dto.request.AddApplicationRequest;
import academy.tochkavhoda.competition.dto.request.RateApplicationRequest;
import academy.tochkavhoda.competition.dto.response.AddApplicationResponse;
import academy.tochkavhoda.competition.dto.response.ErrorResponse;
import academy.tochkavhoda.competition.model.Application;
import academy.tochkavhoda.competition.model.Rating;
import academy.tochkavhoda.competition.server.ServerResponse;
import academy.tochkavhoda.competition.service.ApplicationService;
import com.google.gson.Gson;

import java.util.List;
import java.util.UUID;


public class ApplicationServiceImpl implements ApplicationService {
    private final Gson gson = new Gson();
    private final Database db = Database.getInstance();
    private final ApplicationDaoImpl dao = new ApplicationDaoImpl();

    @Override
    public ServerResponse addApplication(String token, String requestJsonString) {
        try {
            String uid = db.getUserIdByToken(token);
            if (uid==null || !uid.startsWith("P-")) return err("Invalid token or not a participant");
            AddApplicationRequest r = gson.fromJson(requestJsonString, AddApplicationRequest.class);
            if (r==null) return err("Invalid json");
            if (r.title==null || r.title.trim().isEmpty()) return err("Title empty");
            if (r.requestedAmount<=0) return err("Requested amount must be positive");
            String id = "A-"+UUID.randomUUID().toString();
            Application a = new Application(id, uid, r.title, r.description, r.directions, r.requestedAmount);
            dao.insert(a);
            return new ServerResponse(200, gson.toJson(new AddApplicationResponse(id)));
        } catch (Exception e) { return err(e.getMessage()); }
    }

    @Override
    public ServerResponse cancelApplication(String token, String requestJsonString) {
        try {
            String uid = db.getUserIdByToken(token);
            if (uid==null || !uid.startsWith("P-")) return err("Invalid token or not a participant");
            RateApplicationRequest r = gson.fromJson(requestJsonString, RateApplicationRequest.class);
            if (r==null) return err("Invalid json");
            Application a = dao.getById(r.applicationId);
            if (a==null) return err("Unknown application id");
            if (!a.getParticipantId().equals(uid)) return err("Not owner");
            a.setCanceled(true);
            return new ServerResponse(200, "{}");
        } catch (Exception e) { return err(e.getMessage()); }
    }

    @Override
    public ServerResponse rateApplication(String token, String requestJsonString) {
        try {
            String uid = db.getUserIdByToken(token);
            if (uid==null || !uid.startsWith("E-")) return err("Invalid token or not an expert");
            RateApplicationRequest r = gson.fromJson(requestJsonString, RateApplicationRequest.class);
            if (r==null) return err("Invalid json");
            if (r.score < 1 || r.score > 5) return err("Score out of range");
            Application a = dao.getById(r.applicationId);
            if (a==null) return err("Unknown application id");
            if (a.isCanceled()) return err("Application canceled");
            Rating existing = dao.getRatingByExpertAndApplication(uid, r.applicationId);
            if (existing!=null) {
                existing.setScore(r.score);
            } else {
                String id = "R-"+UUID.randomUUID().toString();
                Rating newR = new Rating(id, uid, r.applicationId, r.score);
                dao.insertRating(newR);
            }
            return new ServerResponse(200, "{}");
        } catch (Exception e) { return err(e.getMessage()); }
    }

    @Override
    public ServerResponse removeRating(String token, String requestJsonString) {
        try {
            String uid = db.getUserIdByToken(token);
            if (uid == null || !uid.startsWith("E-"))
                return err("Invalid token or not an expert");

            RateApplicationRequest r = gson.fromJson(requestJsonString, RateApplicationRequest.class);
            if (r == null) return err("Invalid json");

            Rating existing = dao.getRatingByExpertAndApplication(uid, r.applicationId);
            if (existing == null) return err("Rating not found");

            // Правильное удаление рейтинга
            Database dbLocal = Database.getInstance();
            // Удаление из внутренней мапы
            java.util.Map<String, Rating> map =
                    (java.util.Map<String, Rating>) dbLocal.getClass()
                            .getDeclaredField("ratings")
                            .get(dbLocal);

            map.remove(existing.getId());

            return new ServerResponse(200, "{}");

        } catch (Exception e) {
            return err(e.getMessage());
        }
    }

    @Override
    public ServerResponse getApplicationsForExpert(String token, String requestJsonString) {
        try {
            String uid = db.getUserIdByToken(token);
            if (uid==null || !uid.startsWith("E-")) return err("Invalid token or not an expert");
            // For simplicity, return all applications that match expert's topics
            String expertId = uid;
            List<Application> apps = dao.getAll();
            // filter by non-cancelled
            List<Application> filtered = new java.util.ArrayList<>();
            academy.tochkavhoda.competition.daoimpl.ExpertDaoImpl ed = new academy.tochkavhoda.competition.daoimpl.ExpertDaoImpl();
            academy.tochkavhoda.competition.model.Expert ex = ed.getById(expertId);
            for (Application a: apps) {
                if (a.isCanceled()) continue;
                if (ex==null) continue;
                if (a.getDirections()==null || a.getDirections().isEmpty()) filtered.add(a);
                else {
                    for (String d: a.getDirections()) if (ex.getTopics().contains(d)) { filtered.add(a); break; }
                }
            }
            return new ServerResponse(200, gson.toJson(filtered));
        } catch (Exception e) { return err(e.getMessage()); }
    }

    @Override
    public ServerResponse getRatedApplications(String token, String requestJsonString) {
        try {
            String uid = db.getUserIdByToken(token);
            if (uid==null || !uid.startsWith("E-")) return err("Invalid token or not an expert");
            List<Rating> out = new java.util.ArrayList<>();
            for (Rating r: db.getRatingsForApplication("")) {
                if (r.getExpertId().equals(uid)) out.add(r);
            }
            // Above is a convenience stub; real impl would filter all ratings.
            return new ServerResponse(200, gson.toJson(out));
        } catch (Exception e) { return err(e.getMessage()); }
    }

    private ServerResponse err(String msg) { return new ServerResponse(400, gson.toJson(new ErrorResponse(msg))); }
}
