package ru.habr.hibernate.example.config;

import org.hibernate.SessionFactory;
import org.hibernate.cfg.Configuration;
import org.h2.tools.Server;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.sql.SQLException;

/**
 * Утилиты инициализации: фабрика сессий и веб-консоль H2.
 */
public class HibernateUtil {

    private static final Logger log = LoggerFactory.getLogger(HibernateUtil.class);

    public static SessionFactory createSessionFactory() {
        SessionFactory factory = new Configuration().configure().buildSessionFactory();
        log.info("SessionFactory создана");
        return factory;
    }

    public static Server createWebConsole(int port) {
        try {
            Server server = Server.createWebServer("-web", "-webAllowOthers", "-webPort", String.valueOf(port)).start();
            log.info("H2 веб-консоль доступна по адресу: {}", server.getURL());
            return server;
        } catch (SQLException e) {
            throw new RuntimeException("Не удалось запустить H2 веб-консоль", e);
        }
    }
}