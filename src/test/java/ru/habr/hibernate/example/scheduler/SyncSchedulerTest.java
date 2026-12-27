package ru.habr.hibernate.example.scheduler;

import org.hibernate.SessionFactory;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import ru.habr.hibernate.example.dto.ParsedPublicationDto;
import ru.habr.hibernate.example.parser.HabrParser;
import ru.habr.hibernate.example.service.HabrSyncService;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class SyncSchedulerTest {
    @Mock private SessionFactory sessionFactory;
    @Mock private HabrParser parser;
    @Mock private HabrSyncService syncService;
    private SyncScheduler scheduler;

    @AfterEach
    void tearDown() { if (scheduler != null) scheduler.stop(); }

    private ParsedPublicationDto dto() {
        return new ParsedPublicationDto("t", LocalDateTime.now(), 5, 10, "p",
                "i", "https://habr.com/ru/articles/1/",
                new ParsedPublicationDto.ParsedAuthorDto("n", "N", BigDecimal.ONE, 1), List.of());
    }

    @Test
    void runsRepeatedlyWithInterval() {
        when(parser.parseArticles()).thenReturn(List.of());
        scheduler = new SyncScheduler(sessionFactory, parser, syncService);
        scheduler.start(1);
        verify(parser, timeout(3500).atLeast(2)).parseArticles();
    }

    @Test
    void survivesParserFailure() {
        when(parser.parseArticles())
                .thenThrow(new RuntimeException("parser down"))
                .thenReturn(List.of(dto()));
        scheduler = new SyncScheduler(sessionFactory, parser, syncService);
        scheduler.start(1);
        verify(parser, timeout(3500).atLeast(2)).parseArticles();
        verify(syncService, timeout(3500).atLeast(1)).saveOrUpdateArticles(any());
    }
}