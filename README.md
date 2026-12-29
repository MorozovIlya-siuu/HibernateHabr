# HibernateHabr — лабораторная работа 5 (Тестирование ПО)

Код в СКВ: https://github.com/MorozovIlya-siuu/HibernateHabr

## Структура всего проекта с тестами

```
HibernateHabr/
├── README.md                      ← этот отчёт
├── pom.xml                        ← Hibernate, H2, JUnit 5, Mockito
├── .gitignore
├── .github/workflows/tests.yml    ← непрерывная интеграция
└── src/
    ├── main/
    │   ├── java/ru/habr/hibernate/example/
    │   │   ├── Main.java          ← точка входа
    │   │   ├── config/HibernateUtil.java
    │   │   ├── dto/ParsedPublicationDto.java
    │   │   ├── entity/            ← Author, Publication, Info, Category
    │   │   ├── mapper/PublicationMapper.java
    │   │   ├── parser/            ← HabrParser, MockHabrParser, RealHabrParser
    │   │   │   └── lab3/          ← парсер из лабы 3
    │   │   ├── repository/        ← BaseRepository + 3 наследника
    │   │   ├── scheduler/SyncScheduler.java
    │   │   └── service/           ← HabrSyncService (транзакции),
    │   │                            AuthorSync, CategorySync, PublicationSync
    │   └── resources/
    │       ├── hibernate.cfg.xml  ← рабочая БД habrdb
    │       └── logback.xml
    └── test/
        ├── java/ru/habr/hibernate/example/
        │   ├── mapper/            ← unit-тесты маппера
        │   ├── service/           ← unit-тесты сервиса (Mockito)
        │   ├── integration/       ← интеграционные тесты с H2
        │   ├── parser/            ← тесты парсера на фикстурах
        │   └── scheduler/         ← тесты планировщика
        └── resources/
            ├── hibernate.cfg.xml  ← тестовая БД habrdb_test, create-drop
            └── pages/             ← page1.html, page2.html (фикстуры)
```


## Пирамида тестирования

| Уровень | Пакет | Изоляция |
|---|---|---|
| Модульные (без БД) | mapper, service | Mockito, без Hibernate/БД/парсера |
| Интеграционные (с H2, без парсера) | integration | реальная in-memory H2 |
| Парсер (без сети) | parser | сохранённые HTML-фикстуры |
| Планировщик | scheduler | мок-парсер и мок-сервис |

## Запуск тестов

```bash
mvn test                              # все тесты
mvn test -Dtest=PublicationMapperTest # один класс
```

Покрытие: правый клик по src/test/java → Run 'All Tests' with Coverage.

## Покрытие тестами

| Пакет | Классы | Методы | Строки | Ветки |
|---|---|---|---|---|
| dto | 100% (3/3) | 100% (3/3) | 100% (3/3) | 100% (0/0) |
| entity | 75% (3/4) | 64% (9/14) | 65% (19/29) | 35% (10/28) |
| mapper | 100% (1/1) | 100% (6/6) | 100% (42/42) | 83% (10/12) |
| parser | 60% (3/5) | 68% (22/32) | 62% (74/119) | 42% (17/40) |
| repository | 100% (4/4) | 64% (9/14) | 67% (21/31) | 0% (0/2) |
| scheduler | 100% (1/1) | 100% (7/7) | 81% (27/33) | 57% (8/14) |
| service | 100% (4/4) | 100% (16/16) | 100% (47/47) | 83% (5/6) |
| **Итого** | **79% (19/24)** | **75% (72/96)** | **72% (233/322)** | **49% (50/102)** |

Инструмент — coverage-раннер IntelliJ IDEA.

## Непрерывная интеграция

.github/workflows/tests.yml: на push/pull_request поднимается JDK 25 и
выполняется `mvn -B test`; результат виден во вкладке Actions.