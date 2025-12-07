package academy.tochkavhoda.competition.server;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import java.util.*;
import java.util.stream.*;

import academy.tochkavhoda.competition.service.*;

/**
 * Server class exposing methods as described in the TЗ.
 * Methods accept JSON strings and return ServerResponse objects.
 */
public class Server {
    private final Gson gson = new GsonBuilder().create();
    private final ParticipantService participantService = new academy.tochkavhoda.competition.service.impl.ParticipantServiceImpl();
    private final ExpertService expertService = new academy.tochkavhoda.competition.service.impl.ExpertServiceImpl();
    private final ApplicationService applicationService = new academy.tochkavhoda.competition.service.impl.ApplicationServiceImpl();
    private final ResultService resultService = new academy.tochkavhoda.competition.service.impl.ResultServiceImpl();

    // Registration
    public academy.tochkavhoda.competition.server.ServerResponse registerParticipant(String requestJsonString) {
        return participantService.registerParticipant(requestJsonString);
    }

    public academy.tochkavhoda.competition.server.ServerResponse registerExpert(String requestJsonString) {
        return expertService.registerExpert(requestJsonString);
    }

    // Вход (для участников и экспертов)
    public academy.tochkavhoda.competition.server.ServerResponse login(String requestJsonString) {
        ServerResponse sr = participantService.login(requestJsonString);
        if (sr.getResponseCode() == 200) return sr;
        return expertService.login(requestJsonString);
    }

    public academy.tochkavhoda.competition.server.ServerResponse logout(String token) {
        ServerResponse sr = participantService.logout(token);
        if (sr.getResponseCode() == 200) return sr;
        return expertService.logout(token);
    }

    // Операции участника
    public academy.tochkavhoda.competition.server.ServerResponse addApplication(String token, String requestJsonString) {
        return applicationService.addApplication(token, requestJsonString);
    }

    public academy.tochkavhoda.competition.server.ServerResponse cancelApplication(String token, String requestJsonString) {
        return applicationService.cancelApplication(token, requestJsonString);
    }

    // Экспертные операции
    public academy.tochkavhoda.competition.server.ServerResponse rateApplication(String token, String requestJsonString) {
        return applicationService.rateApplication(token, requestJsonString);
    }

    public academy.tochkavhoda.competition.server.ServerResponse removeRating(String token, String requestJsonString) {
        return applicationService.removeRating(token, requestJsonString);
    }

    public academy.tochkavhoda.competition.server.ServerResponse getApplicationsForExpert(String token, String requestJsonString) {
        return applicationService.getApplicationsForExpert(token, requestJsonString);
    }

    public academy.tochkavhoda.competition.server.ServerResponse getRatedApplications(String token, String requestJsonString) {
        return applicationService.getRatedApplications(token, requestJsonString);
    }

    // Результаты
    public academy.tochkavhoda.competition.server.ServerResponse computeResults(String token, String requestJsonString) {
        return resultService.computeResults(token, requestJsonString);
    }
}