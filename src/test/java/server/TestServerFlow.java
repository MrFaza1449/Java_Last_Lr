package server;

import academy.tochkavhoda.competition.dto.request.*;
import academy.tochkavhoda.competition.dto.response.AddApplicationResponse;
import academy.tochkavhoda.competition.dto.response.LoginResponse;
import academy.tochkavhoda.competition.server.Server;
import academy.tochkavhoda.competition.server.ServerResponse;
import com.google.gson.Gson;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

public class TestServerFlow {
    private final Gson gson = new Gson();
    @Test
    public void testFullFlow() {
        Server server = new Server();
        // регистрируем участника
        RegisterParticipantRequest p = new RegisterParticipantRequest();
        p.firstName = "Ivan"; p.lastName = "Ivanov"; p.companyName = "StartupInc"; p.login = "p1"; p.password = "pass";
        ServerResponse r1 = server.registerParticipant(gson.toJson(p));
        assertEquals(200, r1.getResponseCode());

        // регистрируем эксперта
        RegisterExpertRequest ex = new RegisterExpertRequest();
        ex.firstName = "E1"; ex.lastName = "Expert"; ex.topics = java.util.Arrays.asList("mathematics","informatics"); ex.login = "e1"; ex.password = "pass";
        ServerResponse r2 = server.registerExpert(gson.toJson(ex));
        assertEquals(200, r2.getResponseCode());

        // вход участника
        LoginRequest lp = new LoginRequest(); lp.login = "p1"; lp.password = "pass";
        ServerResponse r3 = server.login(gson.toJson(lp));
        assertEquals(200, r3.getResponseCode());
        LoginResponse lr = gson.fromJson(r3.getResponseData(), LoginResponse.class);
        assertNotNull(lr.token);

        // добавляем приложение
        AddApplicationRequest app = new AddApplicationRequest();
        app.title = "Project X"; app.description = "Cool"; app.directions = java.util.Arrays.asList("mathematics"); app.requestedAmount = 1000;
        ServerResponse r4 = server.addApplication(lr.token, gson.toJson(app));
        assertEquals(200, r4.getResponseCode());
        AddApplicationResponse ar = gson.fromJson(r4.getResponseData(), AddApplicationResponse.class);
        assertNotNull(ar.applicationId);

        // вход эксперта в систему
        LoginRequest le = new LoginRequest(); le.login = "e1"; le.password = "pass";
        ServerResponse r5 = server.login(gson.toJson(le));
        assertEquals(200, r5.getResponseCode());
        LoginResponse er = gson.fromJson(r5.getResponseData(), LoginResponse.class);
        assertNotNull(er.token);

        // применение ставки
        RateApplicationRequest rate = new RateApplicationRequest(); rate.applicationId = ar.applicationId; rate.score = 5;
        ServerResponse r6 = server.rateApplication(er.token, gson.toJson(rate));
        assertEquals(200, r6.getResponseCode());

        // вычислить результаты с фондом 2000
        ServerResponse r7 = server.computeResults(er.token, "{\"fund\":2000, \"threshold\":0.0}");
        assertEquals(200, r7.getResponseCode());
        // успех, если награды возвращены
    }
}
