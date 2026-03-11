# 📋 ЧЕКЛИСТ ДЛЯ ПРОВЕРКИ ПРОЕКТА IT BOOK

## 🚀 ПЕРЕД ЗАПУСКОМ

### 1. Проверьте окружение
- ✅ **JDK 17** установлен
- ✅ **Maven** установлен
- ✅ Переменная `JAVA_HOME` настроена

**Проверка:**
```powershell
java -version
mvn -version
echo $env:JAVA_HOME
```

Если `JAVA_HOME` не установлена:
```powershell
$env:JAVA_HOME = "C:\Program Files\Eclipse Adoptium\jdk-17.0.16.8-hotspot"
```

---

## 🏃 ЗАПУСК ПРОЕКТА

### Вариант 1: Через Maven (рекомендуется)
```powershell
cd D:\book5final-main\project\backend
mvn spring-boot:run
```

### Вариант 2: Через Docker
```powershell
cd D:\book5final-main\project\backend
docker-compose up --build -d
```

**Ожидаемый результат:** Приложение запускается на `http://localhost:8080`

---

## 🌐 ЧТО ОТКРЫТЬ В БРАУЗЕРЕ

### Основные страницы:

1. **Главная страница**
   - URL: `http://localhost:8080/` или `http://localhost:8080/index.html`
   - ✅ Проверьте: отображаются карточки курсов
   - ✅ Проверьте: есть кнопка "Начать изучение" на каждой карточке

2. **Страница курса (динамическая)**
   - URL: `http://localhost:8080/course.html?id=1` (или другой ID)
   - ✅ Проверьте: отображается информация о курсе
   - ✅ Проверьте: видны уроки курса
   - ✅ **ВАЖНО:** Кликните на урок — должно открыться модальное окно с полной информацией
   - ✅ Проверьте: в модальном окне отображается полный контент урока

3. **Страница регистрации**
   - URL: `http://localhost:8080/register.html`
   - ✅ Проверьте: форма регистрации работает
   - ✅ Зарегистрируйте нового пользователя

4. **Страница входа**
   - URL: `http://localhost:8080/login.html`
   - ✅ Проверьте: вход работает
   - ✅ Войдите с тестовыми данными (см. ниже)

5. **Страница материалов (статьи)**
   - URL: `http://localhost:8080/articles.html`
   - ✅ Проверьте: отображаются одобренные статьи
   - ✅ Проверьте: можно создать новую статью (если залогинен)

6. **Профиль пользователя**
   - URL: `http://localhost:8080/profile.html`
   - ✅ Проверьте: отображается информация о пользователе
   - ✅ Доступна только после входа

---

## 🔐 ТЕСТОВЫЕ ПОЛЬЗОВАТЕЛИ

| Email | Пароль | Роль |
|-------|--------|------|
| `admin@itbook.com` | `admin123` | Админ |
| `teacher@itbook.com` | `teacher123` | Преподаватель |
| `student@itbook.com` | `student123` | Студент |

**Используйте эти данные для входа!**

---

## 📚 API ДОКУМЕНТАЦИЯ (Swagger)

- URL: `http://localhost:8080/swagger-ui.html`
- ✅ Проверьте: открывается Swagger UI
- ✅ Проверьте: видны все эндпоинты API
- ✅ Протестируйте API прямо из Swagger

**Основные эндпоинты для проверки:**
- `GET /api/courses` — список курсов
- `GET /api/courses/{id}` — курс по ID
- `GET /api/lessons/course/{id}/ordered` — уроки курса
- `GET /api/lessons/{id}` — урок по ID
- `POST /api/auth/login` — вход
- `POST /api/auth/register` — регистрация
- `GET /api/articles/approved` — одобренные статьи

---

## 🗄️ БАЗА ДАННЫХ (H2 Console)

- URL: `http://localhost:8080/h2-console`
- ✅ Проверьте: открывается консоль H2
- **Настройки подключения:**
  - JDBC URL: `jdbc:h2:file:D:/book5final-main/project/backend/data/itbookdb`
  - User Name: `sa`
  - Password: `password`

**Проверьте таблицы:**
- `users` — пользователи
- `courses` — курсы
- `lessons` — уроки
- `articles` — статьи

---

## ✅ ЧТО ПРОВЕРИТЬ (Чеклист функций)

### Функциональность:

- [ ] **Динамическая генерация страниц**
  - Главная страница загружает курсы из API
  - Страница курса загружает уроки из API
  - Страница статей загружает материалы из API

- [ ] **Аутентификация**
  - Регистрация нового пользователя работает
  - Вход работает
  - JWT токен сохраняется в localStorage
  - После входа отображается имя пользователя

- [ ] **Курсы и уроки**
  - Отображаются все курсы на главной странице
  - При клике на курс открывается страница с уроками
  - **Уроки кликабельны** — при клике открывается модальное окно
  - В модальном окне отображается полный контент урока
  - Если есть видео — отображается видео-плеер
  - Если есть материалы — есть ссылка на скачивание

- [ ] **Статьи пользователей**
  - Можно создать статью (после входа)
  - Отображаются одобренные статьи
  - Статьи можно фильтровать по категориям

- [ ] **API документация**
  - Swagger UI доступен
  - Все эндпоинты документированы
  - Можно тестировать API из Swagger

- [ ] **База данных**
  - H2 Console доступна
  - Данные сохраняются между перезапусками
  - Есть тестовые пользователи и курсы

---

## 📁 ВАЖНЫЕ ФАЙЛЫ ДЛЯ ПРОВЕРКИ

### Backend (Java):
- `project/backend/src/main/java/com/itbook/` — основной код
- `project/backend/src/main/java/com/itbook/controller/` — контроллеры API
- `project/backend/src/main/java/com/itbook/service/` — сервисы
- `project/backend/src/main/java/com/itbook/model/` — модели данных
- `project/backend/src/main/java/com/itbook/config/` — конфигурация

### Frontend:
- `project/backend/src/main/resources/static/index.html` — главная страница
- `project/backend/src/main/resources/static/course.html` — страница курса (с модальными окнами уроков)
- `project/backend/src/main/resources/static/login.html` — страница входа
- `project/backend/src/main/resources/static/register.html` — страница регистрации
- `project/backend/src/main/resources/static/articles.html` — страница статей
- `project/backend/src/main/resources/static/profile.html` — профиль пользователя
- `project/backend/src/main/resources/static/js/api.js` — API клиент

### Конфигурация:
- `project/backend/pom.xml` — зависимости Maven
- `project/backend/src/main/resources/application.properties` — настройки приложения
- `project/backend/Dockerfile` — Docker образ
- `project/backend/docker-compose.yml` — Docker Compose

### Тесты:
- `project/backend/src/test/java/com/itbook/` — автоматические тесты
- Запуск тестов: `mvn test`

### Скрипты:
- `project/scripts/api-client.sh` — скрипт для Linux/Mac
- `project/scripts/api-client.ps1` — скрипт для Windows PowerShell
- `project/scripts/IT-Book-API.postman_collection.json` — коллекция Postman

### Документация:
- `project/README.md` — основная документация
- `project/DEPLOYMENT.md` — документация по развёртыванию
- `project/backend/H2-CONNECTION.txt` — инструкция по подключению к H2

---

## 🧪 АВТОМАТИЧЕСКИЕ ТЕСТЫ

Запуск тестов:
```powershell
cd D:\book5final-main\project\backend
mvn test
```

✅ Проверьте: все тесты проходят успешно

---

## 🐳 DOCKER (опционально)

### Запуск через Docker:
```powershell
cd D:\book5final-main\project\backend
docker-compose up --build -d
```

### Проверка контейнеров:
```powershell
docker ps
```

### Остановка:
```powershell
docker-compose down
```

---

## 🔧 ВОЗМОЖНЫЕ ПРОБЛЕМЫ И РЕШЕНИЯ

### Проблема: "JAVA_HOME не установлена"
**Решение:**
```powershell
$env:JAVA_HOME = "C:\Program Files\Eclipse Adoptium\jdk-17.0.16.8-hotspot"
```

### Проблема: "Database may be already in use"
**Решение:** Закройте все другие экземпляры приложения и H2 Console, или:
```powershell
taskkill /F /IM java.exe
```

### Проблема: Порт 8080 занят
**Решение:** Измените порт в `application.properties`:
```
server.port=8081
```

### Проблема: Страницы не загружаются (500 ошибка)
**Решение:** 
- Проверьте, что все файлы скопированы в `project/backend/src/main/resources/static/`
- Проверьте логи приложения в консоли

---

## 📝 КРИТЕРИИ ДЛЯ ДИПЛОМА

### На 3 балла:
- ✅ Все страницы динамически генерируются
- ✅ Использование миграций БД (Liquibase добавлен, но временно отключен)
- ✅ Документация API (Swagger/OpenAPI)

### На 4 балла (дополнительно):
- ✅ Скрипты полного взаимодействия с клиентом (`api-client.sh`, `api-client.ps1`)
- ✅ Использование миграций БД (Liquibase)
- ✅ Использование Docker (`Dockerfile`, `docker-compose.yml`)

### На 5 баллов (дополнительно):
- ✅ Использование серверного фреймворка (Spring Boot)
- ✅ Автоматические тесты (`src/test/java/`)
- ✅ Документация развёртывания (`DEPLOYMENT.md`)
- ✅ Создан общий сервис (`ContentService`), вызываемый из разных контроллеров
- ⏳ Развёртывание на сервере (TimeWeb, Beget и др.) — нужно выполнить самостоятельно

---

## 🎯 БЫСТРАЯ ПРОВЕРКА (5 минут)

1. Запустите приложение: `mvn spring-boot:run`
2. Откройте: `http://localhost:8080`
3. Кликните на любой курс
4. Кликните на любой урок — должно открыться модальное окно
5. Откройте: `http://localhost:8080/swagger-ui.html`
6. Проверьте API документацию

**Если всё работает — проект готов к демонстрации! 🎉**

---

## 📞 ДОПОЛНИТЕЛЬНАЯ ИНФОРМАЦИЯ

- **База данных:** H2 (файловая, данные сохраняются в `project/backend/data/`)
- **Порт:** 8080 (по умолчанию)
- **Аутентификация:** JWT токены
- **Статические файлы:** `project/backend/src/main/resources/static/`

---

**Удачи на защите диплома! 🚀**
