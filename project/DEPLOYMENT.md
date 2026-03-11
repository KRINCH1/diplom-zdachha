# Развёртывание проекта IT BOOK

## Локальный запуск

### Требования
- JDK 17
- Maven 3.6+
- (Опционально) Docker

### Запуск через Maven

```bash
cd project/backend
mvn spring-boot:run
```

Сайт: http://localhost:8080  
Swagger: http://localhost:8080/swagger-ui.html  
H2 Console: http://localhost:8080/h2-console  

---

## Развёртывание через Docker

### Сборка и запуск

```bash
cd project/backend
docker-compose up --build -d
```

Приложение доступно на порту 8080. Данные БД сохраняются в Docker volume `itbook-data`.

### Остановка

```bash
docker-compose down
```

---

## Развёртывание на сервере (TimeWeb, Beget и др.)

### 1. Подготовка
- Java 17 (или выше) на сервере
- Maven для сборки

### 2. Сборка JAR

```bash
cd project/backend
mvn clean package -DskipTests
```

Артефакт: `target/itbook-backend-1.0.0.jar`

### 3. Запуск на сервере

```bash
java -jar itbook-backend-1.0.0.jar
```

Для фонового запуска (nohup):
```bash
nohup java -jar itbook-backend-1.0.0.jar > app.log 2>&1 &
```

### 4. Настройка (опционально)

- **Порт:** `java -jar app.jar --server.port=80`
- **PostgreSQL** вместо H2: добавьте зависимости и настройте `application.properties`
- **systemd:** создайте unit-файл для автозапуска

### 5. Nginx (обратный прокси)

```nginx
server {
    listen 80;
    server_name your-domain.com;
    location / {
        proxy_pass http://localhost:8080;
        proxy_set_header Host $host;
        proxy_set_header X-Real-IP $remote_addr;
    }
}
```

---

## Проверка API

Скрипты полного взаимодействия с клиентом:
- `scripts/api-client.sh` (Linux/Mac)
- `scripts/api-client.ps1` (Windows PowerShell)

```bash
./scripts/api-client.sh http://localhost:8080
```
