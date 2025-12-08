package academy.tochkavhoda.competition.service;

import academy.tochkavhoda.competition.server.ServerResponse;
public interface ResultService {
    ServerResponse computeResults(String token, String requestJsonString);
}
