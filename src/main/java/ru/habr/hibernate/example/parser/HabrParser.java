package ru.habr.hibernate.example.parser;

import ru.habr.hibernate.example.dto.ParsedPublicationDto;

import java.util.List;

/**
 * Контракт парсера статей с habr.com.
 * Реализации: MockHabrParser (заглушка для тестов) и RealHabrParser (реальный парсер лабы 3).
 */
public interface HabrParser {
    List<ParsedPublicationDto> parseArticles();
}