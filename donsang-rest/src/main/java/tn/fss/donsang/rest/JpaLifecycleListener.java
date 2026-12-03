package tn.fss.donsang.rest;

import jakarta.servlet.ServletContextEvent;
import jakarta.servlet.ServletContextListener;
import jakarta.servlet.annotation.WebListener;
import tn.fss.donsang.dao.JpaUtil;

/** Ferme proprement l'EntityManagerFactory quand l'application est arrêtée ou redéployée sur Tomcat. */
@WebListener
public class JpaLifecycleListener implements ServletContextListener {

    @Override
    public void contextDestroyed(ServletContextEvent sce) {
        JpaUtil.fermer();
    }
}
