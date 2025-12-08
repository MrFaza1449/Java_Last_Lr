package academy.tochkavhoda.competition.service.impl;

import academy.tochkavhoda.competition.database.Database;
import academy.tochkavhoda.competition.model.Application;
import academy.tochkavhoda.competition.model.Rating;
import academy.tochkavhoda.competition.server.ServerResponse;
import academy.tochkavhoda.competition.service.ResultService;
import com.google.gson.Gson;

import java.util.*;
import java.util.stream.Collectors;

public class ResultServiceImpl implements ResultService {
    private final Gson gson = new Gson();
    private final Database db = Database.getInstance();

    // requestJsonString, как ожидается, будет содержать {"fund": 100000, "threshold": 0.0} порог необязательный
    public static class ComputeRequest { public long fund; public double threshold = 0.0; public ComputeRequest() {} }
    public static class Award { public String applicationId; public long amount; public Award() {} public Award(String applicationId, long amount){this.applicationId=applicationId;this.amount=amount;} }
    public static class ComputeResponse { public List<Award> awards; public ComputeResponse() {} public ComputeResponse(List<Award> a){this.awards = a;} }

    @Override
    public ServerResponse computeResults(String token, String requestJsonString) {
        try {
            // Для простоты: проверка токена не требуется (должно быть admin/expert). Мы принимаем любой валидный токен.
            String uid = db.getUserIdByToken(token);
            if (uid==null) return new ServerResponse(400, gson.toJson(new HashMap<String,String>(){{ put("error","Invalid token"); }}));
            ComputeRequest r = gson.fromJson(requestJsonString, ComputeRequest.class);
            if (r==null) return new ServerResponse(400, gson.toJson(new HashMap<String,String>(){{ put("error","Invalid request json"); }}));
            List<Application> apps = db.getAllApplications().stream().filter(a->!a.isCanceled()).collect(Collectors.toList());

            // вычислить средние оценки
            List<Map.Entry<Application, Double>> withAvg = new ArrayList<>();
            for (Application a: apps) {
                List<Rating> ratings = db.getRatingsForApplication(a.getId());
                double avg = 0.0;
                int count = 0;
                for (Rating rt: ratings) if (rt.getScore()>0) { avg += rt.getScore(); count++; }
                if (count>0) avg = avg / count;
                withAvg.add(new AbstractMap.SimpleEntry<>(a, avg));
            }
            // сортировка: среднее по убыванию, запрошенное количество по возрастанию, затем случайным образом
            Collections.sort(withAvg, (e1,e2)->{
                int c = Double.compare(e2.getValue(), e1.getValue());
                if (c!=0) return c;
                int c2 = Long.compare(e1.getKey().getRequestedAmount(), e2.getKey().getRequestedAmount());
                if (c2!=0) return c2;
                return UUID.randomUUID().compareTo(UUID.randomUUID());
            });

            long fund = r.fund;
            List<Award> awards = new ArrayList<>();
            for (Map.Entry<Application, Double> en: withAvg) {
                Application a = en.getKey();
                double avg = en.getValue();
                if (avg <= r.threshold) break;
                if (a.getRequestedAmount() <= fund) {
                    awards.add(new Award(a.getId(), a.getRequestedAmount()));
                    fund -= a.getRequestedAmount();
                }
            }
            return new ServerResponse(200, gson.toJson(new ComputeResponse(awards)));
        } catch (Exception e) {
            return new ServerResponse(400, gson.toJson(new HashMap<String,String>(){{ put("error", e.getMessage()); }}));
        }
    }
}
