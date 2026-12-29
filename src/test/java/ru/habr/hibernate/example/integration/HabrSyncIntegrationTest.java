package ru.habr.hibernate.example.integration;

import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.hibernate.Transaction;
import org.hibernate.cfg.Configuration;
import org.junit.jupiter.api.*;
import ru.habr.hibernate.example.dto.ParsedPublicationDto;
import ru.habr.hibernate.example.entity.Publication;
import ru.habr.hibernate.example.mapper.PublicationMapper;
import ru.habr.hibernate.example.repository.AuthorRepository;
import ru.habr.hibernate.example.repository.CategoryRepository;
import ru.habr.hibernate.example.repository.PublicationRepository;
import ru.habr.hibernate.example.service.HabrSyncService;
import ru.habr.hibernate.example.entity.Author;
import org.junit.jupiter.api.AfterEach;
import ru.habr.hibernate.example.entity.Category;
import java.util.HashSet;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Set;
import java.util.function.Consumer;

import static org.junit.jupiter.api.Assertions.*;

class HabrSyncIntegrationTest {
    private static SessionFactory sf;
    private static AuthorRepository authorRepo;
    private static CategoryRepository categoryRepo;
    private static PublicationRepository pubRepo;
    private static PublicationMapper mapper;
    private static HabrSyncService service;

    @BeforeAll
    static void init() {
        sf = new Configuration().configure().buildSessionFactory();
        authorRepo = new AuthorRepository(sf);
        categoryRepo = new CategoryRepository(sf);
        pubRepo = new PublicationRepository(sf);
        mapper = new PublicationMapper();
        service = new HabrSyncService(sf, authorRepo, categoryRepo, pubRepo, mapper);
    }

    @AfterAll
    static void close() { if (sf != null) sf.close(); }

    @BeforeEach
    void clean() {
        inTx(s -> {
            s.createNativeMutationQuery("delete from publication_categories").executeUpdate();
            s.createNativeMutationQuery("delete from infos").executeUpdate();
            s.createNativeMutationQuery("delete from publications").executeUpdate();
            s.createNativeMutationQuery("delete from categories").executeUpdate();
            s.createNativeMutationQuery("delete from authors").executeUpdate();
        });
    }

    @AfterEach
    void closeSession() {
        // Если сессия осталась открытой после теста — закрываем,
        // чтобы следующий тест получил чистую сессию
        try {
            Session s = sf.getCurrentSession();
            if (s != null && s.isOpen()) {
                Transaction t = s.getTransaction();
                if (t != null && t.isActive()) {
                    t.rollback();
                }
                s.close();
            }
        } catch (Exception ignored) {
            // Игнорируем — если сессия уже закрыта, это нормально
        }
    }

    private void inTx(Consumer<Session> work) {
        Session s = sf.getCurrentSession();
        Transaction t = s.beginTransaction();
        try {
            work.accept(s);
            t.commit();
        } catch (RuntimeException e) {
            // Если работа упала — откатываем, чтобы не оставить сессию в MARKED_ROLLBACK
            if (t.isActive()) {
                t.rollback();
            }
            throw e;
        }
    }

    private long count(String table) {
        Session s = sf.getCurrentSession();
        Transaction t = s.beginTransaction();
        try {
            long n = ((Number) s.createNativeQuery("select count(*) from " + table).getSingleResult()).longValue();
            t.commit();
            return n;
        } catch (RuntimeException e) {
            if (t.isActive()) {
                t.rollback();
            }
            throw e;
        }
    }

    private ParsedPublicationDto dto(String title, String url, int views, String rating) {
        return new ParsedPublicationDto(title, LocalDateTime.now(), 7, views, "preview",
                "https://img/1.png", url,
                new ParsedPublicationDto.ParsedAuthorDto("nick", "Name", new BigDecimal(rating), 10),
                List.of(new ParsedPublicationDto.ParsedCategoryDto("java", "Java")));
    }

    @Test
    void insertDoesNotDuplicateAuthorAndCategory() {
        service.saveOrUpdateArticles(List.of(
                dto("A", "https://habr.com/ru/articles/1/", 100, "4.50"),
                dto("B", "https://habr.com/ru/articles/2/", 200, "4.50")));
        assertEquals(1, count("authors"));
        assertEquals(1, count("categories"));
        assertEquals(2, count("publications"));
    }

    @Test
    void resyncUpdatesViewsAndRating() {
        service.saveOrUpdateArticles(List.of(dto("A", "https://habr.com/ru/articles/1/", 100, "4.50")));
        service.saveOrUpdateArticles(List.of(dto("A", "https://habr.com/ru/articles/1/", 999, "4.90")));
        assertEquals(1, count("publications"));
        inTx(s -> {
            Publication p = pubRepo.findByFullTextUrl("https://habr.com/ru/articles/1/").orElseThrow();
            assertEquals(999, p.getViewsCount());
            assertEquals(new BigDecimal("4.90"), authorRepo.findByNickname("nick").orElseThrow().getRating());
        });
    }

    @Test
    void rollbackLeavesNoOrphans() {
        service.saveOrUpdateArticles(List.of(dto(null, "https://habr.com/ru/articles/1/", 100, "4.50")));
        assertEquals(0, count("authors"));
        assertEquals(0, count("publications"));
        assertEquals(0, count("categories"));
        assertEquals(0, count("infos"));
        assertEquals(0, count("publication_categories"));
    }

    @Test
    void authorChangeKeepsPublication() {
        String url = "https://habr.com/ru/articles/1/";
        ParsedPublicationDto base = dto("A", url, 100, "4.50");
        service.saveOrUpdateArticles(List.of(base));

        // та же статья (тот же URL), но с другим автором
        service.saveOrUpdateArticles(List.of(new ParsedPublicationDto(
                base.title(), base.publishedAt(), base.readingTime(), base.viewsCount(),
                base.previewText(), base.imageUrl(), url,
                new ParsedPublicationDto.ParsedAuthorDto("other", "Other", base.author().rating(), 1),
                base.categories())));

        assertEquals(1, count("publications"));
        inTx(s -> assertEquals("other",
                pubRepo.findByFullTextUrl(url).orElseThrow().getAuthor().getNickname()));
    }

    @Test
    void publicationStableInHashSetBeforeAndAfterSave() {
        inTx(s -> {
            Author author = mapper.toAuthorEntity(dto("A", "u", 1, "4.50").author());
            Category category = mapper.toCategoryEntity(dto("A", "u", 1, "4.50").categories().get(0));
            authorRepo.save(author);      // сначала владелец связи
            categoryRepo.save(category);

            Publication p1 = mapper.toPublicationEntity(
                    dto("A", "https://habr.com/ru/articles/1/", 1, "4.50"), author, Set.of(category));
            Publication p2 = mapper.toPublicationEntity(
                    dto("A", "https://habr.com/ru/articles/1/", 1, "4.50"), author, Set.of(category));

            Set<Publication> set = new HashSet<>();
            set.add(p1);
            set.add(p2);                       // тот же бизнес-ключ, id ещё null
            assertEquals(1, set.size());

            pubRepo.save(p1);
            assertNotNull(p1.getId());
            assertTrue(set.contains(p1));      // не потерялась после save
            assertEquals(1, set.size());
        });
    }
}