package br.edu.ifsp.labreserva.listener;

import java.util.concurrent.atomic.AtomicInteger;
import br.edu.ifsp.labreserva.mongo.*;
import jakarta.servlet.*;
import jakarta.servlet.http.*;
import br.edu.ifsp.labreserva.service.LabService;

public final class Inicializacao implements ServletContextListener, HttpSessionListener {
    public void contextInitialized(ServletContextEvent e) {
        var ctx=e.getServletContext();
        ctx.setAttribute("online",new AtomicInteger());
        var store=new MongoStore();
        try {store.initialize(); Seed.inicializar(store);ctx.setAttribute("mongo",store);ctx.setAttribute("service",new LabService(store));} catch(RuntimeException ex){store.close();throw ex;}
    }
    public void contextDestroyed(ServletContextEvent e){var store=(MongoStore)e.getServletContext().getAttribute("mongo");if(store!=null)store.close();}
    public void sessionCreated(HttpSessionEvent e) { contador(e).incrementAndGet(); }
    public void sessionDestroyed(HttpSessionEvent e) { contador(e).decrementAndGet(); }
    private AtomicInteger contador(HttpSessionEvent e) {
        return (AtomicInteger)e.getSession().getServletContext().getAttribute("online");
    }
}
