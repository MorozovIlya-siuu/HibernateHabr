package ru.habr.hibernate.example.service;

import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.hibernate.Transaction;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.Spy;
import org.mockito.junit.jupiter.MockitoExtension;
import ru.habr.hibernate.example.dto.ParsedPublicationDto;
import ru.habr.hibernate.example.entity.Author;
import ru.habr.hibernate.example.entity.Category;
import ru.habr.hibernate.example.entity.Publication;
import ru.habr.hibernate.example.mapper.PublicationMapper;
import ru.habr.hibernate.example.repository.AuthorRepository;
import ru.habr.hibernate.example.repository.CategoryRepository;
import ru.habr.hibernate.example.repository.PublicationRepository;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class HabrSyncServiceTest {
    private static final String URL = "https://habr.com/ru/articles/1/";

    @Mock private SessionFactory sessionFactory;
    @Mock private Session session;
    @Mock private Transaction transaction;
    @Mock private AuthorRepository authorRepository;
    @Mock private CategoryRepository categoryRepository;
    @Mock private PublicationRepository publicationRepository;
    @Spy private PublicationMapper publicationMapper = new PublicationMapper();

    private HabrSyncService syncService;

    @BeforeEach
    void setUp() {
        when(sessionFactory.getCurrentSession()).thenReturn(session);
        when(session.beginTransaction()).thenReturn(transaction);
        syncService = new HabrSyncService(sessionFactory, authorRepository,
                categoryRepository, publicationRepository, publicationMapper);
    }

    private ParsedPublicationDto dto(String title, int views) {
        return new ParsedPublicationDto(title, LocalDateTime.now(), 7, views, "preview",
                "https://img/1.png", URL,
                new ParsedPublicationDto.ParsedAuthorDto("nick", "Name", new BigDecimal("4.50"), 10),
                List.of(new ParsedPublicationDto.ParsedCategoryDto("java", "Java")));
    }

    @Test
    void savesNewEntitiesAndCommits() {
        when(authorRepository.findByNickname("nick")).thenReturn(Optional.empty());
        when(categoryRepository.findBySlug("java")).thenReturn(Optional.empty());
        when(publicationRepository.findByFullTextUrl(URL)).thenReturn(Optional.empty());
        when(authorRepository.save(any(Author.class))).thenAnswer(i -> { Author a = i.getArgument(0); a.setId(1L); return a; });
        when(categoryRepository.save(any(Category.class))).thenAnswer(i -> { Category c = i.getArgument(0); c.setId(1L); return c; });

        syncService.saveOrUpdateArticles(List.of(dto("t", 10)));

        verify(authorRepository).save(any(Author.class));
        verify(categoryRepository).save(any(Category.class));
        verify(publicationRepository).save(any(Publication.class));
        verify(transaction).commit();
        verify(transaction, never()).rollback();
    }

    @Test
    void updatesExistingWithoutDuplicates() {
        Author author = publicationMapper.toAuthorEntity(dto("old", 1).author());
        author.setId(1L);
        Category category = publicationMapper.toCategoryEntity(dto("old", 1).categories().get(0));
        category.setId(1L);
        Publication existing = publicationMapper.toPublicationEntity(dto("old", 1), author, Set.of(category));
        existing.setId(42L);
        existing.getInfo().setId(7L);

        when(authorRepository.findByNickname("nick")).thenReturn(Optional.of(author));
        when(categoryRepository.findBySlug("java")).thenReturn(Optional.of(category));
        when(publicationRepository.findByFullTextUrl(URL)).thenReturn(Optional.of(existing));

        syncService.saveOrUpdateArticles(List.of(dto("new", 999)));

        verify(authorRepository, never()).save(any());
        verify(categoryRepository, never()).save(any());
        verify(publicationRepository, never()).save(any());
        assertEquals(999, existing.getViewsCount());
        assertEquals("new", existing.getTitle());
        assertEquals(42L, existing.getId());
        verify(transaction).commit();
    }

    @Test
    void rollsBackOnError() {
        when(authorRepository.findByNickname("nick")).thenReturn(Optional.empty());
        when(categoryRepository.findBySlug("java")).thenReturn(Optional.empty());
        when(publicationRepository.findByFullTextUrl(URL)).thenReturn(Optional.empty());
        when(authorRepository.save(any(Author.class))).thenAnswer(i -> i.getArgument(0));
        when(categoryRepository.save(any(Category.class))).thenAnswer(i -> i.getArgument(0));
        when(publicationRepository.save(any(Publication.class))).thenThrow(new RuntimeException("DB down"));
        when(transaction.isActive()).thenReturn(true);

        assertDoesNotThrow(() -> syncService.saveOrUpdateArticles(List.of(dto("t", 1))));

        verify(transaction).rollback();
        verify(transaction, never()).commit();
    }
}