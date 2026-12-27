package ru.habr.hibernate.example.parser;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import ru.habr.hibernate.example.dto.ParsedPublicationDto;
import ru.habr.hibernate.example.parser.lab3.Publication;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

public class RealHabrParser implements HabrParser {

    private static final Logger log = LoggerFactory.getLogger(RealHabrParser.class);
    private final ru.habr.hibernate.example.parser.lab3.HabrParser lab3Parser =
            new ru.habr.hibernate.example.parser.lab3.HabrParser();

    @Override
    public List<ParsedPublicationDto> parseArticles() {
        log.info("RealHabrParser: запускаем реальный парсинг...");
        try {
            List<Publication> rawPubs = lab3Parser.parse();
            log.info("RealHabrParser: получено {} статей с сайта", rawPubs.size());
            return rawPubs.stream().map(this::toDto).collect(Collectors.toList());
        } catch (Exception e) {
            log.error("Ошибка реального парсинга: {}", e.getMessage());
            return Collections.emptyList();
        }
    }

    private ParsedPublicationDto toDto(Publication p) {
        BigDecimal rating = BigDecimal.ZERO;
        Integer followers = 0;

        List<ParsedPublicationDto.ParsedCategoryDto> categories = Collections.emptyList();
        if (p.getHubs() != null) {
            categories = p.getHubs().stream()
                    .map(hub -> new ParsedPublicationDto.ParsedCategoryDto(
                            hub.toLowerCase().replaceAll("\\s+", "-"),
                            hub))
                    .collect(Collectors.toList());
        }

        return new ParsedPublicationDto(
                p.getTitle(),
                p.getPublishedAt() != null ? p.getPublishedAt() : LocalDateTime.now(),
                p.getReadTimeMinutes(),
                p.getViews(),
                p.getPreviewText(),
                p.getImageUrl(),
                p.getUrl(),
                new ParsedPublicationDto.ParsedAuthorDto(
                        p.getAuthor() != null ? p.getAuthor() : "unknown",
                        p.getAuthor() != null ? p.getAuthor() : "Неизвестный",
                        rating,
                        followers),
                categories
        );
    }
}