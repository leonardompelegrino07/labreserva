package br.edu.ifsp.labreserva.web.api;

import java.util.concurrent.atomic.AtomicInteger;
import br.edu.ifsp.labreserva.mongo.MongoStore;
import jakarta.servlet.http.HttpServletRequest;
import br.edu.ifsp.labreserva.service.DashboardService;
import br.edu.ifsp.labreserva.web.Web;

public final class Dashboard {
    private Dashboard() {}
    public static DashboardService.DashboardDto ler(HttpServletRequest q) {
        var fonte=(MongoStore)q.getServletContext().getAttribute("mongo");
            var online=(AtomicInteger)q.getServletContext().getAttribute("online");
            return new DashboardService(fonte).consultar(Web.usuario(q),Web.segunda(Web.hoje()),online.get());

    }
}
