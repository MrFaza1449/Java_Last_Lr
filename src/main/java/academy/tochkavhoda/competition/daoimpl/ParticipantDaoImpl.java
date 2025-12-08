package academy.tochkavhoda.competition.daoimpl;

import academy.tochkavhoda.competition.dao.ParticipantDao;
import academy.tochkavhoda.competition.database.Database;
import academy.tochkavhoda.competition.model.Participant;

public class ParticipantDaoImpl implements ParticipantDao {
    private final Database db = Database.getInstance();
    @Override public void insert(Participant p) { db.insertParticipant(p); }
    @Override public Participant getByLogin(String login) { return db.getParticipantByLogin(login); }
    @Override public Participant getById(String id) { return db.getParticipantById(id); }
    @Override public void remove(String id) { db.removeParticipant(id); }
}
