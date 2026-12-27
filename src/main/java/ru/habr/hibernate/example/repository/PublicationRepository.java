package ru.habr.hibernate.example.repository;

import org.hibernate.SessionFactory;
import ru.habr.hibernate.example.entity.Publication;

import java.util.List;
import java.util.Optional;

public class PublicationRepository extends BaseRepository<Publication, Long> {

    public PublicationRepository(SessionFactory sessionFactory) {
        super(sessionFactory, Publication.class);
    }

    // Поиск по URL полного текста — ключ для find-or-update в сервисе.
    // JOIN FETCH подтягивает Info сразу, чтобы не было N+1 при обращении к fullTextUrl.
    public Optional<Publication> findByFullTextUrl(String url) {
        return getSession()
                .createQuery(
                        "SELECT p FROM Publication p JOIN FETCH p.info WHERE p.info.fullTextUrl = :url",
                        Publication.class)
                .setParameter("url", url)
                .uniqueResultOptional();
    }

    // Полная загрузка публикации со всеми связями — для отчётов/вывода.
    // LEFT JOIN FETCH, потому что у публикации может не быть Info (хотя по схеме должен).
    public List<Publication> findAllWithDetails() {
        return getSession()
                .createQuery(
                        "SELECT DISTINCT p FROM Publication p"
                                + " LEFT JOIN FETCH p.author"
                                + " LEFT JOIN FETCH p.info"
                                + " LEFT JOIN FETCH p.categories",
                        Publication.class)
                .getResultList();
    }
}