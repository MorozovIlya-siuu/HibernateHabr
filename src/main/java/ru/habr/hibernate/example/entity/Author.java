package ru.habr.hibernate.example.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

@Entity
@Table(name = "authors")
@Getter
@Setter
@NoArgsConstructor
public class Author {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "nickname", length = 64, nullable = false)
    private String nickname;

    @Column(name = "name", length = 128, nullable = false)
    private String name;

    @Column(name = "rating", precision = 3, scale = 2)
    private BigDecimal rating;

    @Column(name = "followers_count")
    private Integer followersCount;

    // OneToMany: обратная сторона, mappedBy = не создавать третью таблицу
    @OneToMany(mappedBy = "author", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<Publication> publications = new ArrayList<>();

    // --- Задание 1: синхронизация обеих сторон OneToMany ---

    public void addPublication(Publication publication) {
        publications.add(publication);
        publication.setAuthor(this);
    }

    public void removePublication(Publication publication) {
        publications.remove(publication);
        publication.setAuthor(null); // orphanRemoval удалит запись из БД
    }

    // --- Задание 2: equals/hashCode по nickname ---

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Author other)) return false;
        return nickname != null && nickname.equals(other.nickname);
    }

    @Override
    public int hashCode() {
        return Objects.hashCode(nickname);
    }
}