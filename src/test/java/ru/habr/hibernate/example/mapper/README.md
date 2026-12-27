## Модульные тесты маппера в полной изоляции: без Hibernate, без БД, без Mockito.

### Тестовые сценарии

1. **toPublicationEntity_setsBidirectionalLinks** — создание сущности Publication
   из DTO. Проверяется, что корректно устанавливаются двусторонние связи:
   OneToOne (publication.info и info.publication указывают друг на друга),
   OneToMany (author.publications содержит publication), ManyToMany
   (publication.categories и category.publications согласованы), а также
   скалярные поля (title, viewsCount).
2. **updatePublicationEntity_preservesIdAndUpdatesFields** — обновление полей
   существующей статьи. Проверяется, что первичный ключ не теряется
   (id статьи и id Info остаются прежними), а изменяемые поля обновляются.

### Ход проведения тестов

1. Подготовка: создаётся экземпляр PublicationMapper; собирается
   ParsedPublicationDto с автором и одной категорией.
2. Сценарий 1: вызываются toAuthorEntity / toCategoryEntity / toPublicationEntity;
   утверждениями assertSame / assertTrue проверяются обе стороны каждой связи.
3. Сценарий 2: созданной статье присваивается id=42 (имитация persist),
   Info — id=7; вызывается updatePublicationEntity с новым DTO;
   assertEquals подтверждает сохранение id и обновление title/viewsCount.
4. Запуск: `mvn test -Dtest=PublicationMapperTest` (или Run класса в IDEA).
5. Результат: оба теста зелёные; база и Hibernate не поднимаются.