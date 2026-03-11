# IT BOOK — Информационный сайт по программированию

Дипломный проект: веб-платформа с информацией по программированию и возможностью добавлять свои материалы.

## Технологии

- **Backend:** Java 17, Spring Boot 3.2, Spring Security, Spring Data JPA
- **База данных:** H2, Flyway (миграции)
- **API:** REST, OpenAPI/Swagger
- **Frontend:** HTML, CSS, JavaScript (динамическая генерация)
- **Аутентификация:** JWT
- **Docker:** контейнеризация

## Запуск

### Maven
```bash
cd project/backend
mvn spring-boot:run
```

### Docker
```bash
cd project/backend
docker-compose up --build -d
```

Сайт: **http://localhost:8080**

## Ссылки

- **Swagger UI:** http://localhost:8080/swagger-ui.html
- **H2 Console:** http://localhost:8080/h2-console
- **Документация развёртывания:** см. [DEPLOYMENT.md](DEPLOYMENT.md)

## Функции

- Динамическая генерация страниц (курсы, материалы из API)
- Регистрация и вход (JWT)
- Курсы с богатым контентом и картинками
- Пользователи добавляют свои статьи
- Система друзей и заявок в друзья
- Миграции БД (Flyway)
- API документация (OpenAPI/Swagger)
- Docker, автотесты, скрипты взаимодействия (см. scripts/)

## Друзья и заявки в друзья

### Что реализовано

- Таблица `friend_requests` — заявки в друзья (отправитель, получатель, статус)
- Таблица `friends` — подтверждённые дружеские связи
- Backend-сервис и REST-контроллер `/api/friends`
- Страницы:
  - `friends.html` — **Мои друзья** (список, поиск, удаление)
  - `friend-requests.html` — **Заявки в друзья** (входящие/исходящие, принять/отклонить/отменить)
- Навигация в шапке с иконкой 👥 и счётчиком входящих заявок
- Блок друзей в профиле пользователя (счётчик и до 6 друзей)

### Основные эндпоинты

- `GET /api/friends/{userId}` — список друзей пользователя
- `DELETE /api/friends/{userId}/{friendId}` — удалить из друзей
- `POST /api/friends/requests?senderId={id}&receiverId={id}` — отправить заявку в друзья
- `GET /api/friends/requests/incoming/{userId}` — входящие заявки (статус PENDING)
- `GET /api/friends/requests/outgoing/{userId}` — исходящие заявки (статус PENDING)
- `GET /api/friends/requests/incoming/{userId}/count` — количество входящих заявок (для бейджа)
- `POST /api/friends/requests/{requestId}/accept?userId={id}` — принять заявку (создаёт запись в `friends`)
- `POST /api/friends/requests/{requestId}/reject?userId={id}` — отклонить заявку
- `DELETE /api/friends/requests/{requestId}?userId={id}` — отменить исходящую заявку

### Как проверить функционал друзей

1. **Запустите backend** (как описано выше) и откройте `http://localhost:8080`.
2. **Зарегистрируйте два аккаунта** (например, `user1@example.com` и `user2@example.com`).
3. **Войдите под первым пользователем**:
   - Откройте `http://localhost:8080/login.html`, залогиньтесь.
   - В localStorage сохранится `userId`.
4. **Отправка заявки**:
   - Откройте `http://localhost:8080/swagger-ui.html`.
   - Вызовите `POST /api/friends/requests` c параметрами `senderId` = `userId` первого пользователя и `receiverId` = `userId` второго.
5. **Проверка входящих/исходящих заявок в UI**:
   - Выйдите из аккаунта, зайдите под вторым пользователем.
   - Откройте `http://localhost:8080/friend-requests.html`.
   - Во вкладке **«Входящие»** должна появиться заявка, и иконка 👥 в шапке покажет красный бейдж.
6. **Принятие заявки**:
   - На странице `friend-requests.html` нажмите **«Принять»** — заявка уйдёт из списка, пользователи станут друзьями.
7. **Проверка списка друзей**:
   - Откройте `http://localhost:8080/friends.html` — должен отобразиться список друзей.
   - В `profile.html` в блоке профиля появится счётчик друзей и превью (до 6 друзей).
8. **Удаление из друзей**:
   - На `friends.html` у друга нажмите **«Удалить»** — он исчезнет из списка, счётчики обновятся при перезагрузке.

## Учебник внутри курсов (главы и страницы)

### Что это

Внутри курса есть **оглавление** (главы), а внутри каждой главы — **страницы**. Страница открывается отдельно и листается как книга: **«Предыдущая» / «Следующая»** и счётчик **«Страница X из Y»**.

### Эндпоинты

- `GET /api/course-book/courses/{courseId}/chapters` — главы курса (с количеством страниц)
- `GET /api/course-book/chapters/{chapterId}/pages/{pageNumber}` — получить страницу главы + `totalPages`

### Как проверить в UI

1. Откройте курс, например: `http://localhost:8080/course.html?id=1`
2. Пролистайте до блока **«Учебник внутри курса»**
3. Откройте любую главу — попадёте на `course-reader.html`
4. Проверьте:
   - кнопки **«Предыдущая» / «Следующая»**
   - счётчик **«Страница X из Y»**


## Тестовые пользователи

| Email | Пароль | Роль |
|-------|--------|------|
| admin@itbook.com | admin123 | Админ |
| teacher@itbook.com | teacher123 | Преподаватель |
| student@itbook.com | student123 | Студент |

## API

- `POST /api/auth/login` — вход
- `POST /api/auth/register` — регистрация
- `GET /api/courses` — список курсов
- `GET /api/articles/approved` — одобренные статьи
- `POST /api/articles?authorId=...` — создать статью (нужен автор)

## Структура

```
project/
├── backend/          # Spring Boot приложение
├── css/
├── js/
├── index.html
├── login.html
├── register.html
├── articles.html     # Страница материалов
└── java.html, python.html, ...
```
