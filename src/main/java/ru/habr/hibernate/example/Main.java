package ru.habr.hibernate.example;

import org.h2.tools.Server;
import org.hibernate.SessionFactory;
import ru.habr.hibernate.example.config.HibernateUtil;
import ru.habr.hibernate.example.mapper.PublicationMapper;
import ru.habr.hibernate.example.parser.MockHabrParser;
import ru.habr.hibernate.example.repository.AuthorRepository;
import ru.habr.hibernate.example.repository.CategoryRepository;
import ru.habr.hibernate.example.repository.PublicationRepository;
import ru.habr.hibernate.example.scheduler.SyncScheduler;
import ru.habr.hibernate.example.service.HabrSyncService;
import ru.habr.hibernate.example.parser.HabrParser;
import ru.habr.hibernate.example.parser.RealHabrParser;

public class Main {
    public static void main(String[] args) {
        // 1. Веб-консоль H2 на:8082
        Server webConsole = HibernateUtil.createWebConsole(8082);

        // 2. Фабрика сессий из hibernate.cfg.xml
        SessionFactory sessionFactory = HibernateUtil.createSessionFactory();

        // 3. Зависимости
        AuthorRepository authorRepo = new AuthorRepository(sessionFactory);
        CategoryRepository categoryRepo = new CategoryRepository(sessionFactory);
        PublicationRepository publicationRepo = new PublicationRepository(sessionFactory);
        PublicationMapper mapper = new PublicationMapper();
        HabrSyncService syncService = new HabrSyncService(
                sessionFactory, authorRepo, categoryRepo, publicationRepo, mapper);

        // 4. Парсер: MockHabrParser — заглушка без сети (задания 6–7).
        //    Реальный парсер (задание 8) — замените на new RealHabrParser()
        HabrParser parser = new MockHabrParser();

        // 5. Планировщик: каждые 10 секунд (задание 7)
        SyncScheduler scheduler = new SyncScheduler(sessionFactory, parser, syncService);
        scheduler.start(10);

        // Main не завершается — планировщик работает в отдельном потоке.
        // Остановка: Ctrl+C в консоли или красный квадрат в IDEA → сработает shutdown-hook.
    }
}