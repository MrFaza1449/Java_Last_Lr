package academy.tochkavhoda.competition.service;

import academy.tochkavhoda.competition.server.ServerResponse;

public interface ApplicationService {
    ServerResponse addApplication(String token, String requestJsonString);
    ServerResponse cancelApplication(String token, String requestJsonString);
    ServerResponse rateApplication(String token, String requestJsonString);
    ServerResponse removeRating(String token, String requestJsonString);
    ServerResponse getApplicationsForExpert(String token, String requestJsonString);
    ServerResponse getRatedApplications(String token, String requestJsonString);
}
