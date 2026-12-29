package ru.habr.hibernate.example.service;

import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.hibernate.Transaction;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import ru.habr.hibernate.example.dto.ParsedPublicationDto;
import ru.habr.hibernate.example.entity.Author;
import ru.habr.hibernate.example.entity.Category;
import ru.habr.hibernate.example.mapper.PublicationMapper;
import ru.habr.hibernate.example.repository.AuthorRepository;
import ru.habr.hibernate.example.repository.CategoryRepository;
import ru.habr.hibernate.example.repository.PublicationRepository;

import java.util.List;
import java.util.Set;

/** Оркестратор: владеет транзакцией, работу с сущностями делегирует. */
public class HabrSyncService {

    private static final Logger log = LoggerFactory.getLogger(HabrSyncService.class);

    private final SessionFactory sessionFactory;
    private final AuthorSync authorSync;
    private final CategorySync categorySync;
    private final PublicationSync publicationSync;

    public HabrSyncService(SessionFactory sessionFactory,
                           AuthorRepository authorRepository,
                           CategoryRepository categoryRepository,
                           PublicationRepository publicationRepository,
                           PublicationMapper publicationMapper) {
        this.sessionFactory = sessionFactory;
        this.authorSync = new AuthorSync(authorRepository, publicationMapper);
        this.categorySync = new CategorySync(categoryRepository, publicationMapper);
        this.publicationSync = new PublicationSync(publicationRepository, publicationMapper);
    }

    public void saveOrUpdateArticles(List<ParsedPublicationDto> articles) {
        for (ParsedPublicationDto dto : articles) {
            saveOrUpdateSingleArticle(dto);
        }
    }

    private void saveOrUpdateSingleArticle(ParsedPublicationDto dto) {
        Session session = sessionFactory.getCurrentSession();
        Transaction transaction = session.beginTransaction();
        try {
            Author author = authorSync.sync(dto.author());
            Set<Category> categories = categorySync.sync(dto.categories());
            publicationSync.sync(dto, author, categories);
            transaction.commit();
        } catch (Exception e) {
            if (transaction.isActive()) {
                transaction.rollback();
            }
            log.error("Ошибка при синхронизации статьи [{}]: {}", dto.fullTextUrl(), e.getMessage());
        }
    }
}