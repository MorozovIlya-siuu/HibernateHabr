package ru.habr.hibernate.example.scheduler;

import org.hibernate.SessionFactory;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import ru.habr.hibernate.example.parser.HabrParser;
import ru.habr.hibernate.example.service.HabrSyncService;

import java.time.LocalDateTime;
import java.util.List;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

/**
 * Планировщик синхронизации. Запускает задачу с фиксированной задержкой,
 * регистрирует shutdown-hook для graceful shutdown.
 */
public class SyncScheduler {

    private static final Logger log = LoggerFactory.getLogger(SyncScheduler.class);

    private final SessionFactory sessionFactory;
    private final HabrParser parser;
    private final HabrSyncService syncService;

    private ScheduledExecutorService scheduler;

    public SyncScheduler(SessionFactory sessionFactory,
                         HabrParser parser,
                         HabrSyncService syncService) {
        this.sessionFactory = sessionFactory;
        this.parser = parser;
        this.syncService = syncService;
    }

    /**
     * Запуск синхронизации.
     * @param intervalSeconds интервал между запусками (задание 7 — 10 секунд)
     */
    public void start(int intervalSeconds) {
        scheduler = Executors.newSingleThreadScheduledExecutor();

        Runnable syncTask = () -> {
            try {
                log.info("[{}] Запуск синхронизации...", LocalDateTime.now());
                var parsedArticles = parser.parseArticles();
                if (!parsedArticles.isEmpty()) {
                    syncService.saveOrUpdateArticles(parsedArticles);
                    log.info("[{}] Синхронизировано статей: {}", LocalDateTime.now(), parsedArticles.size());
                } else {
                    log.info("[{}] Новых данных не получено", LocalDateTime.now());
                }
            } catch (Exception e) {
                log.error("Ошибка во время выполнения задачи по расписанию: {}", e.getMessage(), e);
            }
        };

        // Первый запуск сразу, далее каждые intervalSeconds секунд
        scheduler.scheduleWithFixedDelay(syncTask, 0, intervalSeconds, TimeUnit.SECONDS);

        registerShutdownHook();
    }

    private void registerShutdownHook() {
        Runtime.getRuntime().addShutdownHook(new Thread(() -> {
            log.info("Остановка приложения, закрытие соединений...");
            if (scheduler != null) {
                scheduler.shutdown();
                try {
                    if (!scheduler.awaitTermination(10, TimeUnit.SECONDS)) {
                        scheduler.shutdownNow();
                    }
                } catch (InterruptedException e) {
                    scheduler.shutdownNow();
                    Thread.currentThread().interrupt();
                }
            }
            if (sessionFactory != null && !sessionFactory.isClosed()) {
                sessionFactory.close();
            }
            log.info("Ресурсы успешно освобождены.");
        }));
    }

    public void stop() {
        if (scheduler != null) {
            scheduler.shutdown();
            try {
                if (!scheduler.awaitTermination(10, TimeUnit.SECONDS)) {
                    scheduler.shutdownNow();
                }
            } catch (InterruptedException e) {
                scheduler.shutdownNow();
                Thread.currentThread().interrupt();
            }
        }
    }
}