package ru.habr.hibernate.example.repository;

import org.hibernate.SessionFactory;
import ru.habr.hibernate.example.entity.Author;

import java.util.Optional;

public class AuthorRepository extends BaseRepository<Author, Long> {

    public AuthorRepository(SessionFactory sessionFactory) {
        super(sessionFactory, Author.class);
    }

    // Поиск по nickname — ключ для find-or-save автора в сервисе.
    // Nickname у нас бизнес-ключ (equals/hashCode по нему), поэтому поиск именно по нему.
    public Optional<Author> findByNickname(String nickname) {
        return getSession()
                .createQuery(
                        "SELECT a FROM Author a WHERE a.nickname = :nickname",
                        Author.class)
                .setParameter("nickname", nickname)
                .uniqueResultOptional();
    }
}