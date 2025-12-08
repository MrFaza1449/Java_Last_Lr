package academy.tochkavhoda.competition.service;

import academy.tochkavhoda.competition.server.ServerResponse;
public interface ExpertService {
    ServerResponse registerExpert(String requestJsonString);
    ServerResponse login(String requestJsonString); // internal
    ServerResponse logout(String token);
    // вспомогательная проверка
    boolean isValidTokenAsExpert(String token);
}
