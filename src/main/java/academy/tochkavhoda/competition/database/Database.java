package academy.tochkavhoda.competition.database;

import academy.tochkavhoda.competition.model.Application;
import academy.tochkavhoda.competition.model.Expert;
import academy.tochkavhoda.competition.model.Participant;
import academy.tochkavhoda.competition.model.Rating;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class Database {
    private static Database instance = null;
    private final Map<String, Participant> participants = new HashMap<>();
    private final Map<String, Expert> experts = new HashMap<>();
    private final Map<String, Application> applications = new HashMap<>();
    private final Map<String, Rating> ratings = new HashMap<>();
    private final Map<String, String> tokenToUserId = new HashMap<>(); // token -> userId (participant or expert)
    private final Map<String, String> loginToId = new HashMap<>(); // login -> id (participants+experts, prefixed)

    private Database() {}

    public static synchronized Database getInstance() {
        if (instance == null) instance = new Database();
        return instance;
    }

    // участник
    public void insertParticipant(Participant p) { participants.put(p.getId(), p); loginToId.put("P:"+p.getLogin(), p.getId()); }
    public Participant getParticipantByLogin(String login) { return participants.values().stream().filter(p->p.getLogin().equals(login)).findFirst().orElse(null); }
    public Participant getParticipantById(String id) { return participants.get(id); }
    public void removeParticipant(String id) {
        // удаление участника и его заявки и рейтинги
        participants.remove(id);
        List<String> apps = new ArrayList<>();
        for (Application a: applications.values()) if (a.getParticipantId().equals(id)) apps.add(a.getId());
        for (String aid: apps) {
            // удаление оценок
            List<String> rids = new ArrayList<>();
            for (Rating r: ratings.values()) if (r.getApplicationId().equals(aid)) rids.add(r.getId());
            for (String rid: rids) ratings.remove(rid);
            applications.remove(aid);
        }
    }

    // Эксперт
    public void insertExpert(Expert e) { experts.put(e.getId(), e); loginToId.put("E:"+e.getLogin(), e.getId()); }
    public Expert getExpertByLogin(String login) { return experts.values().stream().filter(e->e.getLogin().equals(login)).findFirst().orElse(null); }
    public Expert getExpertById(String id) { return experts.get(id); }
    public void removeExpert(String id) {
        experts.remove(id);
        // удалить оценки, выставленные этим экспертом
        List<String> rids = new ArrayList<>();
        for (Rating r: ratings.values()) if (r.getExpertId().equals(id)) rids.add(r.getId());
        for (String rid: rids) ratings.remove(rid);
    }

    // Приложения
    public void insertApplication(Application a) { applications.put(a.getId(), a); }
    public Application getApplicationById(String id) { return applications.get(id); }
    public List<Application> getAllApplications() { return new ArrayList<>(applications.values()); }

    // Рейтинг
    public void insertRating(Rating r) { ratings.put(r.getId(), r); }
    public Rating getRatingByExpertAndApplication(String expertId, String appId) {
        return ratings.values().stream().filter(rr->rr.getExpertId().equals(expertId) && rr.getApplicationId().equals(appId)).findFirst().orElse(null);
    }
    public List<Rating> getRatingsForApplication(String appId) {
        List<Rating> out = new ArrayList<>();
        for (Rating r: ratings.values()) if (r.getApplicationId().equals(appId)) out.add(r);
        return out;
    }

    // Токены
    public void putToken(String token, String userId) { tokenToUserId.put(token, userId); }
    public String getUserIdByToken(String token) { return tokenToUserId.get(token); }
    public void removeToken(String token) { tokenToUserId.remove(token); }

    // помощник
    public boolean loginExists(String login, boolean isExpert) {
        return loginToId.containsKey((isExpert?"E:":"P:")+login);
    }
}
