package ru.habr.hibernate.example.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.Objects;

@Entity
@Table(name = "infos")
@Getter
@Setter
@NoArgsConstructor
public class Info {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "image_url", length = 512)
    private String imageUrl;

    @Column(name = "full_text_url", length = 512)
    private String fullTextUrl;

    // Владеющая сторона OneToOne: FK publication_id лежит в таблице infos
    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "publication_id", nullable = false, unique = true)
    private Publication publication;

    // Задание 2: equals/hashCode по бизнес-ключу, а не по id (id=null до persist)
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Info other)) return false;
        return fullTextUrl != null && fullTextUrl.equals(other.fullTextUrl);
    }

    @Override
    public int hashCode() {
        return Objects.hashCode(fullTextUrl);
    }
}