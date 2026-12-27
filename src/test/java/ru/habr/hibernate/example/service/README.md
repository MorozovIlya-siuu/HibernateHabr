## Модульные тесты сервиса оркестрации на Mockito: Hibernate и БД не запускаются.

### Тестовые сценарии

1. **savesNewEntitiesAndCommits** — если автора/категории/статьи ещё нет,
   сервис сохраняет их и фиксирует транзакцию (commit, без rollback).
2. **updatesExistingWithoutDuplicates** — при наличии существующей статьи
   сервис обновляет её поля без создания дубликатов и без вызова save.
3. **rollsBackOnError** — при сбое сохранения сервис откатывает транзакцию
   (rollback), не оставляя незавершённых изменений; наружу исключение не летит.

### Ход проведения тестов

1. Подготовка (@BeforeEach): моки SessionFactory/Session/Transaction и трёх
   репозиториев; маппер — @Spy (реальная логика маппинга). Настраивается цепочка
   sessionFactory.getCurrentSession() → session → session.beginTransaction()
   → transaction; моки передаются в конструктор HabrSyncService.
   (Используется getCurrentSession, а не openSession из методички,
   т.к. сервис берёт текущую сессию потока.)
2. Сценарий 1: findBy* возвращают Optional.empty(); save стабится на возврат
   аргумента с присвоенным id; после вызова verify подтверждает save всех трёх
   сущностей и commit, never rollback.
3. Сценарий 2: findBy* возвращают существующие сущности с id; после вызова
   verify(never()).save(...) и assertEquals на обновлённые поля и сохранённый id.
4. Сценарий 3: publicationRepository.save бросает RuntimeException;
   transaction.isActive()=true; assertDoesNotThrow + verify rollback,
   never commit. В логе фиксируется ожидаемый ERROR «DB down».
5. Запуск: `mvn test -Dtest=HabrSyncServiceTest`.
6. Результат: три теста зелёные.