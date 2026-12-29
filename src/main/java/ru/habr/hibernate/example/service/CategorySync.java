package ru.habr.hibernate.example.service;

import ru.habr.hibernate.example.dto.ParsedPublicationDto;
import ru.habr.hibernate.example.entity.Category;
import ru.habr.hibernate.example.mapper.PublicationMapper;
import ru.habr.hibernate.example.repository.CategoryRepository;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

/** find-or-create рубрик по slug. Транзакцией не управляет. */
class CategorySync {
    private final CategoryRepository repository;
    private final PublicationMapper mapper;

    CategorySync(CategoryRepository repository, PublicationMapper mapper) {
        this.repository = repository;
        this.mapper = mapper;
    }

    Set<Category> sync(List<ParsedPublicationDto.ParsedCategoryDto> dtos) {
        Set<Category> result = new HashSet<>();
        for (ParsedPublicationDto.ParsedCategoryDto dto : dtos) {
            result.add(syncOne(dto));
        }
        return result;
    }

    private Category syncOne(ParsedPublicationDto.ParsedCategoryDto dto) {
        return repository.findBySlug(dto.slug())
                .map(existing -> {
                    mapper.updateCategoryEntity(existing, dto);
                    return existing;
                })
                .orElseGet(() -> repository.save(mapper.toCategoryEntity(dto)));
    }
}