# HibernateHabr — лабораторная работа 5 (Тестирование ПО)

Код в СКВ: https://github.com/MorozovIlya-siuu/HibernateHabr

## Структура всего проекта с тестами

```
HibernateHabr/
├── README.md ← этот отчёт
├── pom.xml ← JUnit5, Mockito, H2, Hibernate
├── .︉gitignore
├── .⁤github/workflows/tests.yml ← непрерывная интеграция
└── src/
├── main/
│ ├── java/ru/habr/hibernate/example/
│ │ ├── Main.java ← точка входа
│ │ ├── config/HibernateUtil.java
│ │ ├── dto/ParsedPublicationDto.java
│ │ ├── entity/ ← Author, Publication, Info, Category
│ │ ├── mapper/PublicationMapper.java
│ │ ├── parser/ ← HabrParser, MockHabrParser, RealHabrParser
│ │ │ └── lab3/ ← парсер из лабы 3
│ │ ├── repository/ ← BaseRepository + 3 наследника
│ │ ├── scheduler/SyncScheduler.java
│ │ └── service/HabrSyncService.java
│ └── resources/
│ ├── hibernate.cfg.xml ← рабочая БД habrdb
│ └── logback.xml
└── test/
├── java/ru/habr/hibernate/example/
│ ├── mapper/ ← unit-тесты маппера
│ ├── service/ ← unit-тесты сервиса (Mockito)
│ ├── integration/ ← интеграционные тесты с H2
│ ├── parser/ ← тесты парсера на фикстурах
│ └── scheduler/ ← тесты планировщика
└── resources/
├── hibernate.cfg.xml ← тестовая БД habrdb_test, create-drop
└── pages/ ← page1.html, page2.html (фикстуры)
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

## Покрытие

| Метрика | Значение |
|---|---|
| Строки (Line) | 70% |
| Методы (Method) | 73% |
| Классы (Class) | 76% |
| Ветки (Branch) | 44% |

Инструмент — coverage-раннер IntelliJ IDEA. Нулевое покрытие Main и
config/HibernateUtil осознанно: точка входа и инфраструктура проверяются
интеграционным прогоном, а не юнитами (принцип изоляции пирамиды).

## Непрерывная интеграция

.github/workflows/tests.yml: на push/pull_request поднимается JDK 25 и
выполняется `mvn -B test`; результат виден во вкладке Actions.