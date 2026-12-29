package ru.habr.hibernate.example.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import ru.habr.hibernate.example.dto.ParsedPublicationDto;
import ru.habr.hibernate.example.entity.Author;
import ru.habr.hibernate.example.entity.Category;
import ru.habr.hibernate.example.mapper.PublicationMapper;
import ru.habr.hibernate.example.repository.PublicationRepository;

import java.util.Set;

/** find-or-update публикации по fullTextUrl. Транзакцией не управляет. */
class PublicationSync {
    private static final Logger log = LoggerFactory.getLogger(PublicationSync.class);

    private final PublicationRepository repository;
    private final PublicationMapper mapper;

    PublicationSync(PublicationRepository repository, PublicationMapper mapper) {
        this.repository = repository;
        this.mapper = mapper;
    }

    void sync(ParsedPublicationDto dto, Author author, Set<Category> categories) {
        repository.findByFullTextUrl(dto.fullTextUrl())
                .ifPresentOrElse(
                        existing -> {
                            mapper.updatePublicationEntity(existing, dto, author, categories);
                            log.info("Обновлена статья [{}]", dto.fullTextUrl());
                        },
                        () -> {
                            repository.save(mapper.toPublicationEntity(dto, author, categories));
                            log.info("Сохранена новая статья [{}]", dto.fullTextUrl());
                        });
    }
}