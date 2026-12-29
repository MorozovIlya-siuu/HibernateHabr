package ru.habr.hibernate.example.mapper;

import ru.habr.hibernate.example.dto.ParsedPublicationDto;
import ru.habr.hibernate.example.entity.Author;
import ru.habr.hibernate.example.entity.Category;
import ru.habr.hibernate.example.entity.Info;
import ru.habr.hibernate.example.entity.Publication;

import java.util.HashSet;
import java.util.Set;

/**
 * DTO -> Entity. Единственное место, где знают, как поля DTO
 * раскладываются по сущностям и связям.
 */
public class PublicationMapper {

    public Author toAuthorEntity(ParsedPublicationDto.ParsedAuthorDto dto) {
        Author author = new Author();
        author.setNickname(dto.nickname());
        author.setName(dto.name());
        author.setRating(dto.rating());
        author.setFollowersCount(dto.followersCount());
        return author;
    }

    public Category toCategoryEntity(ParsedPublicationDto.ParsedCategoryDto dto) {
        Category category = new Category();
        category.setSlug(dto.slug());
        category.setTitle(dto.title());
        return category;
    }

    public Publication toPublicationEntity(ParsedPublicationDto dto, Author author, Set<Category> categories) {
        Publication publication = new Publication();
        publication.setTitle(dto.title());
        publication.setPublishedAt(dto.publishedAt());
        publication.setReadingTime(dto.readingTime());
        publication.setViewsCount(dto.viewsCount());
        publication.setPreviewText(dto.previewText());

        Info info = new Info();
        info.setImageUrl(dto.imageUrl());
        info.setFullTextUrl(dto.fullTextUrl());
        publication.setInfo(info);          // синхронизирует обе стороны OneToOne (задание 1)

        author.addPublication(publication); // синхронизирует обе стороны OneToMany (задание 1)

        for (Category category : categories) {
            publication.addCategory(category); // синхронизирует обе стороны ManyToMany (задание 1)
        }
        return publication;
    }

    // --- Задание 4: методы обновления. Меняют ТОЛЬКО изменяемые поля,
    //     не трогают id и бизнес-ключи (nickname / slug / fullTextUrl) ---

    public void updateAuthorEntity(Author existing, ParsedPublicationDto.ParsedAuthorDto dto) {
        existing.setName(dto.name());
        existing.setRating(dto.rating());
        existing.setFollowersCount(dto.followersCount());
        // nickname — бизнес-ключ поиска, не меняем
    }

    public void updateCategoryEntity(Category existing, ParsedPublicationDto.ParsedCategoryDto dto) {
        existing.setTitle(dto.title());
        // slug — бизнес-ключ поиска, не меняем
    }

    public void updatePublicationEntity(Publication existing, ParsedPublicationDto dto,
                                        Author author, Set<Category> categories) {
        existing.setTitle(dto.title());
        existing.setPublishedAt(dto.publishedAt());
        existing.setReadingTime(dto.readingTime());
        existing.setViewsCount(dto.viewsCount());
        existing.setPreviewText(dto.previewText());

        if (existing.getInfo() != null) {
            existing.getInfo().setImageUrl(dto.imageUrl());
            // fullTextUrl — ключ поиска статьи, не меняем
        }

        // Автор мог смениться. Из коллекции старого автора статью НЕ убираем:
        // там orphanRemoval = true, и Hibernate посчитал бы её "сиротой" на удаление.
        // FK author_id меняет владеющая сторона (addPublication вызывает setAuthor).
        Author old = existing.getAuthor();
        if (old == null || !old.equals(author)) {
            author.addPublication(existing);
        }

        // Рубрики: снимаем старые с ОБЕИХ сторон, навешиваем новые
        for (Category c : new HashSet<>(existing.getCategories())) {
            existing.removeCategory(c);
        }
        for (Category c : categories) {
            existing.addCategory(c);
        }
    }
}