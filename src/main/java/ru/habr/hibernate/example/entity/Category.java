package ru.habr.hibernate.example.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.HashSet;
import java.util.Objects;
import java.util.Set;

@Entity
@Table(name = "categories")
@Getter
@Setter
@NoArgsConstructor
public class Category {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "slug", length = 128, nullable = false)
    private String slug; // часть URL на список статей рубрики

    @Column(name = "title", length = 128, nullable = false)
    private String title;

    // ManyToMany: обратная сторона, управление таблицей делегировано Publication
    @ManyToMany(mappedBy = "categories", fetch = FetchType.LAZY)
    private Set<Publication> publications = new HashSet<>();

    // --- Задание 2: equals/hashCode по slug ---
    // Критично для HashSet в Publication.categories: без equals по slug
    // одна и та же рубрика дублировалась бы при каждом парсинге.
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Category other)) return false;
        return slug != null && slug.equals(other.slug);
    }

    @Override
    public int hashCode() {
        return Objects.hashCode(slug);
    }
}