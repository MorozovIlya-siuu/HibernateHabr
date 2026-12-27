package ru.habr.hibernate.example.mapper;

import org.junit.jupiter.api.Test;
import ru.habr.hibernate.example.dto.ParsedPublicationDto;
import ru.habr.hibernate.example.entity.Author;
import ru.habr.hibernate.example.entity.Category;
import ru.habr.hibernate.example.entity.Publication;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

class PublicationMapperTest {
    private final PublicationMapper mapper = new PublicationMapper();

    private ParsedPublicationDto dto(String title, int views) {
        return new ParsedPublicationDto(title, LocalDateTime.now(), 7, views, "preview",
                "https://img/1.png", "https://habr.com/ru/articles/1/",
                new ParsedPublicationDto.ParsedAuthorDto("nick", "Name", new BigDecimal("4.50"), 10),
                List.of(new ParsedPublicationDto.ParsedCategoryDto("java", "Java")));
    }

    @Test
    void toPublicationEntity_setsBidirectionalLinks() {
        Author author = mapper.toAuthorEntity(dto("t", 1).author());
        Category category = mapper.toCategoryEntity(dto("t", 1).categories().get(0));
        Publication pub = mapper.toPublicationEntity(dto("t", 1), author, Set.of(category));

        assertNotNull(pub.getInfo());
        assertSame(pub, pub.getInfo().getPublication());
        assertSame(author, pub.getAuthor());
        assertTrue(author.getPublications().contains(pub));
        assertTrue(pub.getCategories().contains(category));
        assertTrue(category.getPublications().contains(pub));
        assertEquals("t", pub.getTitle());
        assertEquals(1, pub.getViewsCount());
    }

    @Test
    void updatePublicationEntity_preservesIdAndUpdatesFields() {
        Author author = mapper.toAuthorEntity(dto("old", 1).author());
        Category category = mapper.toCategoryEntity(dto("old", 1).categories().get(0));
        Publication existing = mapper.toPublicationEntity(dto("old", 1), author, Set.of(category));
        existing.setId(42L);
        existing.getInfo().setId(7L);

        mapper.updatePublicationEntity(existing, dto("new", 999), author, Set.of(category));

        assertEquals(42L, existing.getId());
        assertEquals(7L, existing.getInfo().getId());
        assertEquals("new", existing.getTitle());
        assertEquals(999, existing.getViewsCount());
    }
}