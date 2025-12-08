package academy.tochkavhoda.competition.dao;

import academy.tochkavhoda.competition.model.Expert;

public interface ExpertDao {
    void insert(Expert e);
    Expert getByLogin(String login);
    Expert getById(String id);
    void remove(String id);
}
