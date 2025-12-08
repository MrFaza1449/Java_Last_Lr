package academy.tochkavhoda.competition.service.impl;

import academy.tochkavhoda.competition.daoimpl.ExpertDaoImpl;
import academy.tochkavhoda.competition.database.Database;
import academy.tochkavhoda.competition.dto.request.LoginRequest;
import academy.tochkavhoda.competition.dto.request.RegisterExpertRequest;
import academy.tochkavhoda.competition.dto.response.ErrorResponse;
import academy.tochkavhoda.competition.dto.response.LoginResponse;
import academy.tochkavhoda.competition.model.Expert;
import academy.tochkavhoda.competition.server.ServerResponse;
import academy.tochkavhoda.competition.service.ExpertService;
import com.google.gson.Gson;

import java.util.UUID;

public class ExpertServiceImpl implements ExpertService {
    private final Gson gson = new Gson();
    private final ExpertDaoImpl dao = new ExpertDaoImpl();
    private final Database db = Database.getInstance();

    @Override
    public ServerResponse registerExpert(String requestJsonString) {
        try {
            RegisterExpertRequest r = gson.fromJson(requestJsonString, RegisterExpertRequest.class);
            if (r==null) return err("Invalid json");
            if (r.login==null || r.login.trim().isEmpty()) return err("Login is empty");
            if (r.password==null || r.password.length()<4) return err("Password too short");
            if (db.loginExists(r.login, true)) return err("Login already used by expert");
            String id = "E-"+UUID.randomUUID().toString();
            Expert e = new Expert(id, r.firstName, r.lastName, r.topics, r.login, r.password);
            dao.insert(e);
            return new ServerResponse(200, "{}");
        } catch (Exception e) { return err(e.getMessage()); }
    }

    @Override
    public ServerResponse login(String requestJsonString) {
        try {
            LoginRequest r = gson.fromJson(requestJsonString, LoginRequest.class);
            if (r==null) return err("Invalid json");
            Expert e = dao.getByLogin(r.login);
            if (e==null) return err("Unknown login");
            if (!e.getPassword().equals(r.password)) return err("Bad password");
            String token = UUID.randomUUID().toString();
            db.putToken(token, e.getId());
            return new ServerResponse(200, gson.toJson(new LoginResponse(token)));
        } catch (Exception e) { return err(e.getMessage()); }
    }

    @Override
    public ServerResponse logout(String token) {
        if (token==null) return err("Token is null");
        db.removeToken(token);
        return new ServerResponse(200, "{}");
    }

    @Override
    public boolean isValidTokenAsExpert(String token) {
        String uid = db.getUserIdByToken(token);
        if (uid==null) return false;
        return uid.startsWith("E-") && dao.getById(uid) != null;
    }

    private ServerResponse err(String msg) { return new ServerResponse(400, gson.toJson(new ErrorResponse(msg))); }
}
