package ru.habr.hibernate.example.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.Objects;
import java.util.Set;

@Entity
@Table(name = "publications")
@Getter
@Setter
@NoArgsConstructor
public class Publication {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "title", length = 255, nullable = false)
    private String title;

    @Column(name = "published_at")
    private LocalDateTime publishedAt;

    @Column(name = "reading_time")
    private Integer readingTime;

    @Column(name = "views_count")
    private Integer viewsCount;

    @Column(name = "preview_text", columnDefinition = "TEXT")
    private String previewText;

    // ManyToOne: владеющая сторона, FK author_id в publications
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "author_id", nullable = false)
    private Author author;

    // OneToOne: обратная сторона, управление делегировано Info.publication
    @OneToOne(mappedBy = "publication", cascade = CascadeType.ALL, orphanRemoval = true)
    private Info info;

    // ManyToMany: владеющая сторона, связующая таблица publication_categories
    @ManyToMany(fetch = FetchType.LAZY)
    @JoinTable(
            name = "publication_categories",
            joinColumns = @JoinColumn(name = "publication_id"),
            inverseJoinColumns = @JoinColumn(name = "category_id")
    )
    private Set<Category> categories = new HashSet<>();

    // --- Задание 1: синхронизация обеих сторон связи ---

    // Свой сеттер вместо Lombok: правим ОБЕ стороны OneToOne
    public void setInfo(Info info) {
        this.info = info;
        if (info != null) {
            info.setPublication(this);
        }
    }

    public void addCategory(Category category) {
        categories.add(category);
        category.getPublications().add(this);
    }

    public void removeCategory(Category category) {
        categories.remove(category);
        category.getPublications().remove(this);
    }

    // --- Задание 2: equals/hashCode по бизнес-ключу (fullTextUrl через info) ---

    private String businessKey() {
        return info != null ? info.getFullTextUrl() : null;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Publication other)) return false;
        String key = businessKey();
        return key != null && key.equals(other.businessKey());
    }

    @Override
    public int hashCode() {
        return Objects.hashCode(businessKey());
    }
}