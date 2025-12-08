package academy.tochkavhoda.competition.service.impl;

import academy.tochkavhoda.competition.daoimpl.ParticipantDaoImpl;
import academy.tochkavhoda.competition.database.Database;
import academy.tochkavhoda.competition.dto.request.LoginRequest;
import academy.tochkavhoda.competition.dto.request.RegisterParticipantRequest;
import academy.tochkavhoda.competition.dto.response.ErrorResponse;
import academy.tochkavhoda.competition.dto.response.LoginResponse;
import academy.tochkavhoda.competition.model.Participant;
import academy.tochkavhoda.competition.server.ServerResponse;
import academy.tochkavhoda.competition.service.ParticipantService;
import com.google.gson.Gson;

import java.util.UUID;

public class ParticipantServiceImpl implements ParticipantService {
    private final Gson gson = new Gson();
    private final ParticipantDaoImpl dao = new ParticipantDaoImpl();
    private final Database db = Database.getInstance();

    @Override
    public ServerResponse registerParticipant(String requestJsonString) {
        try {
            RegisterParticipantRequest r = gson.fromJson(requestJsonString, RegisterParticipantRequest.class);
            if (r==null) return err("Invalid json");
            if (r.login==null || r.login.trim().isEmpty()) return err("Login is empty");
            if (r.password==null || r.password.length()<4) return err("Password too short");
            if (db.loginExists(r.login, false)) return err("Login already used by participant");
            String id = "P-"+UUID.randomUUID().toString();
            Participant p = new Participant(id, r.firstName, r.lastName, r.companyName, r.login, r.password);
            dao.insert(p);
            return new ServerResponse(200, "{}");
        } catch (Exception e) {
            return err(e.getMessage());
        }
    }

    @Override
    public ServerResponse login(String requestJsonString) {
        try {
            LoginRequest r = gson.fromJson(requestJsonString, LoginRequest.class);
            if (r==null) return err("Invalid json");
            Participant p = dao.getByLogin(r.login);
            if (p==null) return err("Unknown login");
            if (!p.getPassword().equals(r.password)) return err("Bad password");
            String token = UUID.randomUUID().toString();
            db.putToken(token, p.getId());
            LoginResponse lr = new LoginResponse(token);
            return new ServerResponse(200, gson.toJson(lr));
        } catch (Exception e) { return err(e.getMessage()); }
    }

    @Override
    public ServerResponse logout(String token) {
        if (token==null) return err("Token is null");
        db.removeToken(token);
        return new ServerResponse(200, "{}");
    }

    private ServerResponse err(String msg) {
        return new ServerResponse(400, gson.toJson(new ErrorResponse(msg)));
    }

    // Дополнительный помощник, используемый Server.login для определения, должен ли участник или эксперт войти в систему
    public ServerResponse login(String requestJsonString, academy.tochkavhoda.competition.service.ExpertService expertService) {
        // первая попытка участник, затем эксперт
        ServerResponse sr = this.login(requestJsonString);
        if (sr.getResponseCode()==200) return sr;
        // пробует эксперт
        ServerResponse er = expertService.login(requestJsonString);
        return er;
    }
}
