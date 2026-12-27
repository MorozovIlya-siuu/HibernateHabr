package ru.habr.hibernate.example.parser;

import org.jsoup.Jsoup;
import org.jsoup.nodes.Document;
import org.junit.jupiter.api.Test;
import ru.habr.hibernate.example.parser.lab3.HabrParser;
import ru.habr.hibernate.example.parser.lab3.Publication;

import java.io.InputStream;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class HabrParserTest {
    private final HabrParser parser = new HabrParser();

    private Document fixture(String name) throws Exception {
        try (InputStream in = getClass().getResourceAsStream("/pages/" + name)) {
            assertNotNull(in, "Фикстура не найдена: " + name);
            return Jsoup.parse(in, "UTF-8", "https://habr.com/ru/articles/");
        }
    }

    @Test
    void page1HasTitlesAndUrls() throws Exception {
        List<Publication> pubs = parser.parseDocument(fixture("page1.html"));
        assertFalse(pubs.isEmpty());
        for (Publication p : pubs) {
            assertNotNull(p.getTitle());
            assertFalse(p.getTitle().isBlank());
            assertTrue(p.getUrl().startsWith("https://habr.com/"));
        }
    }

    @Test
    void page1HasAuthorsStatsAndHubs() throws Exception {
        List<Publication> pubs = parser.parseDocument(fixture("page1.html"));
        assertTrue(pubs.stream().anyMatch(p -> p.getAuthor() != null && !p.getAuthor().isBlank()));
        assertTrue(pubs.stream().anyMatch(p -> p.getViews() != null));
        assertTrue(pubs.stream().anyMatch(p -> p.getHubs() != null && !p.getHubs().isEmpty()));
    }

    @Test
    void page2ParsesToo() throws Exception {
        assertFalse(parser.parseDocument(fixture("page2.html")).isEmpty());
    }

    @Test
    void mockParserContract() {
        MockHabrParser mock = new MockHabrParser();
        assertEquals(2, mock.parseArticles().size());
        assertEquals(3, mock.parseArticles().size());
    }
}