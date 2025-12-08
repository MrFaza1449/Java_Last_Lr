package academy.tochkavhoda.competition.service;

import academy.tochkavhoda.competition.server.ServerResponse;
public interface ParticipantService {
    ServerResponse registerParticipant(String requestJsonString);
    ServerResponse login(String requestJsonString); // internal use
    ServerResponse logout(String token);
}
