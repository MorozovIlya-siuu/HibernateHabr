## Интеграционные тесты связки Маппер+Сервис+Репозитории+Hibernate на реальной in-memory H2 (без парсера).


### Тестовые сценарии

1. **insertDoesNotDuplicateAuthorAndCategory** — первичное сохранение двух
   статей с общими автором и категорией: авторы/категории не дублируются.
2. **resyncUpdatesViewsAndRating** — повторная синхронизация той же статьи:
   просмотры и рейтинг обновляются, дубликат не создаётся (идемпотентность).
3. **rollbackLeavesNoOrphans** — передача некорректных данных (title=null):
   транзакция откатывается, ни в одной таблице нет «осиротевших» записей.
4. **publicationStableInHashSetBeforeAndAfterSave** — equals/hashCode:
   Publication не теряется в HashSet ни до save (id==null), ни после (id присвоен).

### Ход проведения тестов

1. Подготовка (@BeforeAll): поднимается SessionFactory из отдельного
   src/test/resources/hibernate.cfg.xml (БД habrdb_test, create-drop);
   создаются репозитории, маппер, сервис.
2. Изоляция (@BeforeEach): таблицы очищаются нативными delete в транзакции,
   чтобы тесты не влияли друг на друга. Хелперы inTx/count делают rollback
   при сбое, чтобы не оставлять сессию в MARKED_ROLLBACK; @AfterEach закрывает
   сессию как подстраховка.
3. Сценарий 1: сохраняются две DTO с одним автором/категорией; count() по
   таблицам подтверждает authors=1, categories=1, publications=2.
4. Сценарий 2: та же статья сохраняется дважды с разными views/rating;
   count(publications)=1, чтение подтверждает обновлённые views и rating.
5. Сценарий 3: DTO с title=null; сервис ловит not-null и откатывает;
   count всех таблиц = 0. В логе ожидаемый ERROR not-null ... title.
6. Сценарий 4: две transient-статьи с одним бизнес-ключом кладутся в HashSet
   (size=1); после save автора/категории и статьи id присвоен, contains=true,
   size остаётся 1.
7. Запуск: `mvn test -Dtest=HabrSyncIntegrationTest`.
8. Результат: четыре теста зелёные; @AfterAll закрывает фабрику (create-drop
   удаляет схему).