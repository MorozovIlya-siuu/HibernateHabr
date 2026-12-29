package ru.habr.hibernate.example.service;

import ru.habr.hibernate.example.dto.ParsedPublicationDto;
import ru.habr.hibernate.example.entity.Author;
import ru.habr.hibernate.example.mapper.PublicationMapper;
import ru.habr.hibernate.example.repository.AuthorRepository;

/** find-or-create автора по nickname. Транзакцией не управляет. */
class AuthorSync {
    private final AuthorRepository repository;
    private final PublicationMapper mapper;

    AuthorSync(AuthorRepository repository, PublicationMapper mapper) {
        this.repository = repository;
        this.mapper = mapper;
    }

    Author sync(ParsedPublicationDto.ParsedAuthorDto dto) {
        return repository.findByNickname(dto.nickname())
                .map(existing -> {
                    mapper.updateAuthorEntity(existing, dto);
                    return existing;
                })
                .orElseGet(() -> repository.save(mapper.toAuthorEntity(dto)));
    }
}