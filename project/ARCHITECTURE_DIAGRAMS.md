# Диаграммы архитектуры веб-приложения IT Book

Ниже две диаграммы:

1. Общая архитектура веб-приложения
2. Диаграмма взаимодействия компонентов при типовом пользовательском сценарии

Диаграммы основаны на текущей структуре проекта:

- фронтенд: HTML/CSS/JavaScript в `static`
- backend: Spring Boot
- безопасность: JWT + Spring Security
- данные: H2 + JPA Repository
- инициализация данных: `DataInitializer`

## 1. Общая архитектура приложения

```mermaid
flowchart TD
    U["Пользователь<br/>Браузер"] --> FE["Frontend UI<br/>HTML + CSS + JavaScript"]

    subgraph SPRING["Spring Boot приложение"]
        WEB["Web Layer<br/>Static Resources + Controllers"]
        SEC["Security Layer<br/>Spring Security + JWT Filter"]
        API["REST API<br/>Auth, Courses, Articles, Friends,<br/>Course Book, Reviews, Playground"]
        SRV["Service Layer<br/>AuthService, CourseService, ArticleService,<br/>FriendService, CourseBookService, ReviewService"]
        REP["Repository Layer<br/>Spring Data JPA Repositories"]
        INIT["Bootstrap Layer<br/>DataInitializer"]
    end

    FE -->|"GET HTML/CSS/JS"| WEB
    FE -->|"fetch /api/* + Bearer token"| API
    API --> SEC
    SEC --> SRV
    SRV --> REP
    REP --> DB[("H2 Database")]
    INIT --> REP

    DOC["Swagger / OpenAPI"] --> API
    H2C["H2 Console"] --> DB
    DBS["DB schema resources<br/>db/changelog, db/migration"] -.-> DB
```

## 2. Диаграмма взаимодействия компонентов

Ниже показан типовой сценарий: пользователь открывает страницу, проходит авторизацию, затем запрашивает защищённые пользовательские данные или создаёт материал.

```mermaid
sequenceDiagram
    actor User as Пользователь
    participant Browser as Браузер
    participant Static as Static UI<br/>HTML/CSS/JS
    participant API as REST Controller
    participant JWT as JWT Filter
    participant Service as Service Layer
    participant Repo as JPA Repository
    participant DB as H2

    User->>Browser: Открывает сайт
    Browser->>Static: GET /index.html, /css/*, /js/*
    Static-->>Browser: Страницы и клиентский JS

    User->>Browser: Вводит email и пароль
    Browser->>API: POST /api/auth/login
    API->>Service: login(request)
    Service->>Repo: findByEmail(...)
    Repo->>DB: SELECT user
    DB-->>Repo: пользователь
    Repo-->>Service: User
    Service-->>API: AuthResponse + JWT
    API-->>Browser: token, userId, role
    Browser->>Browser: Сохраняет token в localStorage

    User->>Browser: Открывает курсы / статьи / друзей
    Browser->>API: GET/POST /api/*
    API->>JWT: Проверка Bearer token
    JWT->>Service: Загрузка пользователя по userId из token
    Service->>Repo: findById(...)
    Repo->>DB: SELECT user
    DB-->>Repo: user
    Repo-->>Service: User
    Service-->>JWT: authenticated principal
    JWT-->>API: SecurityContext

    API->>Service: Бизнес-операция
    Service->>Repo: CRUD / query
    Repo->>DB: SELECT / INSERT / UPDATE / DELETE
    DB-->>Repo: результат
    Repo-->>Service: сущности / DTO
    Service-->>API: ответ
    API-->>Browser: JSON response
    Browser-->>User: Обновлённый интерфейс
```

## Краткая интерпретация

- Браузер получает интерфейс из статических ресурсов, которые раздаёт Spring Boot.
- Вся динамика строится через REST API-вызовы из JavaScript.
- JWT хранится в `localStorage` и отправляется в `Authorization: Bearer ...`.
- `JwtAuthenticationFilter` извлекает пользователя и передаёт его в Spring Security context.
- Бизнес-логика расположена в сервисах, доступ к данным идёт через Spring Data JPA repositories.
- Данные хранятся в файловой H2-базе.
- Начальные данные и часть учебного контента загружаются через `DataInitializer` при старте приложения.
- В проекте есть ресурсы миграций и Liquibase dependency, но в текущей конфигурации `spring.liquibase.enabled=false`.
*** End Patch
天天中彩票 to=functions.apply_patch code  大发快三是国家Analysis to=functions.apply_patch code failed: Attempted to call a commentary tool in analysis channel.รรม
