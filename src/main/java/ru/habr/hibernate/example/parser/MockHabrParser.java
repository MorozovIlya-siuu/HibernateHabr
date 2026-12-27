package ru.habr.hibernate.example.parser;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import ru.habr.hibernate.example.dto.ParsedPublicationDto;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * Заглушка парсера: возвращает тестовые данные без обращения к сети.
 * При каждом вызове меняет рейтинг первого автора и добавляет новую статью,
 * чтобы наглядно продемонстрировать find-or-update в сервисе.
 */
public class MockHabrParser implements HabrParser {

    private static final Logger log = LoggerFactory.getLogger(MockHabrParser.class);

    private final AtomicInteger callCount = new AtomicInteger(0);

    public MockHabrParser() {
        log.info("Используется MockHabrParser (тестовые данные без сети)");
    }

    @Override
    public List<ParsedPublicationDto> parseArticles() {
        int n = callCount.incrementAndGet();
        log.info("MockHabrParser: вызов #{}, генерирую тестовые статьи", n);

        List<ParsedPublicationDto> result = new ArrayList<>();

        // Базовые статьи — присутствуют при каждом вызове
        result.add(article(
                "Тестовая статья про Hibernate",
                "https://habr.com/ru/articles/1/",
                "https://habr.com/img/mock/1.png",
                "tester",
                "Тестовый Автор",
                new BigDecimal("4.50"), 100 + n * 50,  // рейтинг и подписчики меняются
                1200 + n * 300,
                List.of(category("java", "Java"), category("hibernate", "Hibernate"))
        ));

        result.add(article(
                "Вторая статья про JPA",
                "https://habr.com/ru/articles/2/",
                "https://habr.com/img/mock/2.png",
                "second_author",
                "Второй Автор",
                new BigDecimal("3.80"), 42,
                500,
                List.of(category("java", "Java"), category("jpa", "JPA"))
        ));

        // Начиная со второго вызова — добавляем новую статью (проверка find-or-save)
        if (n >= 2) {
            result.add(article(
                    "Новая статья, появившаяся позже",
                    "https://habr.com/ru/articles/3/",
                    "https://habr.com/img/mock/3.png",
                    "tester",  // тот же автор, что и у первой
                    "Тестовый Автор",
                    new BigDecimal("4.50"), 100 + n * 50,
                    800,
                    List.of(category("java", "Java"))
            ));
        }

        return result;
    }

    // --- Вспомогательные методы-билдеры ---

    private ParsedPublicationDto.ParsedCategoryDto category(String slug, String title) {
        return new ParsedPublicationDto.ParsedCategoryDto(slug, title);
    }

    private ParsedPublicationDto article(String title, String fullTextUrl, String imageUrl,
                                         String nickname, String name, BigDecimal rating,
                                         Integer followers, Integer views,
                                         List<ParsedPublicationDto.ParsedCategoryDto> categories) {
        return new ParsedPublicationDto(
                title,
                LocalDateTime.now(),
                7, views,
                "Превью статьи «" + title + "»...",
                imageUrl,
                fullTextUrl,
                new ParsedPublicationDto.ParsedAuthorDto(nickname, name, rating, followers),
                categories
        );
    }
}