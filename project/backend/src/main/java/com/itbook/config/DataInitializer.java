package com.itbook.config;

import com.itbook.model.Article;
import com.itbook.model.Course;
import com.itbook.model.CourseChapter;
import com.itbook.model.CoursePage;
import com.itbook.model.Lesson;
import com.itbook.model.Review;
import com.itbook.model.User;
import com.itbook.model.UserRole;
import com.itbook.repository.ArticleRepository;
import com.itbook.repository.CourseRepository;
import com.itbook.repository.CourseChapterRepository;
import com.itbook.repository.CoursePageRepository;
import com.itbook.repository.LessonRepository;
import com.itbook.repository.ReviewRepository;
import com.itbook.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;

@Component
public class DataInitializer implements CommandLineRunner {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private CourseRepository courseRepository;

    @Autowired
    private LessonRepository lessonRepository;

    @Autowired
    private ReviewRepository reviewRepository;

    @Autowired
    private ArticleRepository articleRepository;

    @Autowired
    private CourseChapterRepository courseChapterRepository;

    @Autowired
    private CoursePageRepository coursePageRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Override
    public void run(String... args) {
        // Тестовые пользователи (создаём, если их ещё нет)
        User admin = ensureUser("admin@itbook.com", "admin123", "Admin User", UserRole.ADMIN);
        User teacher = ensureUser("teacher@itbook.com", "teacher123", "Teacher User", UserRole.TEACHER);
        User student = ensureUser("student@itbook.com", "student123", "Student User", UserRole.STUDENT);

        // Курсы с полным описанием (создаём или обновляем по категории)
        Course javaCourse = createAndSaveCourse(courseRepository, "Java разработка",
            "Java — один из самых популярных языков программирования в мире. Используется для создания enterprise-приложений, Android-приложений, серверных систем. В этом курсе вы изучите синтаксис, ООП, коллекции, многопоточность, Spring Framework. Курс рассчитан на 4–6 месяцев при регулярных занятиях 2–3 раза в неделю.",
            "Java", "https://images.unsplash.com/photo-1517694712202-14dd9538aa97?w=800&q=80");
        Course pythonCourse = createAndSaveCourse(courseRepository, "Python разработка",
            "Python — идеальный первый язык программирования. Простой синтаксис, мощные библиотеки, применение в Data Science, веб-разработке, автоматизации. В курсе: основы, ООП, Django/Flask, работа с данными. Подходит для начинающих.",
            "Python", "https://images.unsplash.com/photo-1526379095098-d400fd0bf935?w=800&q=80");
        Course dataCourse = createAndSaveCourse(courseRepository, "Data Engineer",
            "Data Engineering — работа с большими данными, ETL-процессы, Hadoop, Spark, облачные хранилища. Навыки востребованы в IT-компаниях и аналитике. Изучите Apache Kafka, Airflow, базы данных NoSQL.",
            "Data Engineering", "https://images.unsplash.com/photo-1551288049-bebda4e38f71?w=800&q=80");
        Course devopsCourse = createAndSaveCourse(courseRepository, "DevOps инженер",
            "DevOps объединяет разработку и эксплуатацию. Docker, Kubernetes, CI/CD, мониторинг, облачные платформы. Автоматизация развёртывания и масштабирование приложений.",
            "DevOps", "https://images.unsplash.com/photo-1451187580459-43490279c0fa?w=800&q=80");
        Course webCourse = createAndSaveCourse(courseRepository, "Web разработка",
            "Полный цикл веб-разработки: HTML, CSS, JavaScript, React/Vue, Node.js, базы данных. Создание современных SPA-приложений, REST API. Подходит для карьеры frontend или fullstack.",
            "Web", "https://images.unsplash.com/photo-1467232004584-a241de8bcf5d?w=800&q=80");
        Course c1Course = createAndSaveCourse(courseRepository, "1C разработка",
            "1С:Предприятие — платформа для бизнес-приложений. Программирование на встроенном языке 1С, конфигурирование, отчёты, интеграции. Востребовано в России и СНГ.",
            "1C", "https://images.unsplash.com/photo-1504639725590-34d0984388bd?w=800&q=80");

        // Уроки для Java (подробный контент)
        createLesson(lessonRepository, javaCourse, 1, "Введение в Java",
            "Java — статически типизированный объектно‑ориентированный язык. Выпущен в 1995 году компанией Sun Microsystems.\n\n" +
            "Где используется Java:\n" +
            "• крупные банковские и корпоративные системы (enterprise)\n" +
            "• backend высоконагруженных сервисов\n" +
            "• Android‑приложения\n" +
            "• встраиваемые устройства, микросервисы, облака\n\n" +
            "Архитектура платформы:\n" +
            "• исходный код (*.java) компилируется в байткод (*.class)\n" +
            "• байткод исполняется виртуальной машиной Java (JVM)\n" +
            "• благодаря этому действует принцип «write once, run anywhere»\n\n" +
            "Минимальный пример программы:\n" +
            "public class Hello {\n" +
            "    public static void main(String[] args) {\n" +
            "        System.out.println(\"Привет, Java!\");\n" +
            "    }\n" +
            "}\n\n" +
            "Как учить Java пошагово:\n" +
            "1) базовый синтаксис (типы, операторы, циклы, методы)\n" +
            "2) ООП и работа с объектами\n" +
            "3) коллекции и работа с данными\n" +
            "4) исключения и логирование\n" +
            "5) ввод‑вывод, работа с файлами\n\n" +
            "Установка: скачайте JDK 17 с adoptium.net, установите, настройте переменную JAVA_HOME. " +
            "В качестве IDE чаще всего используют IntelliJ IDEA (Community Edition достаточно для старта).");

        createLesson(lessonRepository, javaCourse, 2, "ООП в Java",
            "Объектно‑ориентированное программирование (ООП) — фундамент Java.\n\n" +
            "Четыре основных принципа ООП в Java:\n" +
            "1. Инкапсуляция — скрытие реализации за публичным интерфейсом (модификаторы доступа private/protected/public).\n" +
            "2. Наследование — возможность создавать иерархии классов, переиспользуя код (ключевое слово extends).\n" +
            "3. Полиморфизм — один интерфейс, множество реализаций (переопределение методов, интерфейсы).\n" +
            "4. Абстракция — выделение сущностей и их свойств, абстрактные классы и интерфейсы.\n\n" +
            "Пример простого класса:\n" +
            "class Student {\n" +
            "    private String name;\n" +
            "    private int age;\n\n" +
            "    public Student(String name, int age) {\n" +
            "        this.name = name;\n" +
            "        this.age = age;\n" +
            "    }\n\n" +
            "    public String getName() { return name; }\n" +
            "    public int getAge() { return age; }\n" +
            "}\n\n" +
            "Интерфейсы описывают контракт:\n" +
            "interface Payable { void pay(); }\n" +
            "class Employee implements Payable { public void pay() { /* ... */ } }\n\n" +
            "При работе с ООП важно продумывать связности классов, избегать «Бога‑объектов» и соблюдать принципы SOLID.");

        createLesson(lessonRepository, javaCourse, 3, "Коллекции и Stream API",
            "Коллекции — основной инструмент работы с наборами данных в Java.\n\n" +
            "Главные интерфейсы коллекций:\n" +
            "• List — упорядоченный список элементов (ArrayList, LinkedList)\n" +
            "• Set — множество уникальных значений (HashSet, TreeSet)\n" +
            "• Map — отображение ключ → значение (HashMap, TreeMap)\n\n" +
            "Пример использования списка:\n" +
            "List<String> names = new ArrayList<>();\n" +
            "names.add(\"Аня\");\n" +
            "names.add(\"Иван\");\n" +
            "for (String n : names) {\n" +
            "    System.out.println(n);\n" +
            "}\n\n" +
            "Stream API (Java 8+) позволяет декларативно обрабатывать данные:\n" +
            "List<Integer> numbers = List.of(1, 2, 3, 4, 5);\n" +
            "List<Integer> doubled = numbers.stream()\n" +
            "    .filter(n -> n % 2 == 0)\n" +
            "    .map(n -> n * 2)\n" +
            "    .toList();\n\n" +
            "Важно понимать разницу между промежуточными операциями (filter, map, sorted) и терминальными (collect, count, forEach).");

        createLesson(lessonRepository, javaCourse, 4, "Spring Framework",
            "Spring — самый популярный фреймворк для создания серверных приложений на Java.\n\n" +
            "Ключевые концепции:\n" +
            "• IoC/DI — контейнер управляет созданием и внедрением зависимостей (@Component, @Service, @Repository, @Autowired).\n" +
            "• конфигурация с помощью аннотаций и application.properties.\n\n" +
            "Spring Boot упрощает запуск приложения: в проекте есть встроенный Tomcat, вам достаточно запустить main‑класс.\n\n" +
            "Пример REST‑контроллера:\n" +
            "@RestController\n" +
            "class HelloController {\n" +
            "    @GetMapping(\"/hello\")\n" +
            "    public String hello() {\n" +
            "        return \"Привет из Spring\";\n" +
            "    }\n" +
            "}\n\n" +
            "Для работы с базой данных используется Spring Data JPA: достаточно описать интерфейс репозитория, и фреймворк сам сгенерирует реализацию.\n" +
            "Создать новый проект проще всего на start.spring.io — выберите зависимости Web, Spring Data JPA и H2 или PostgreSQL.");

        createLesson(lessonRepository, javaCourse, 5, "Исключения, тестирование и отладка",
            "В продакшн‑коде ошибки неизбежны, важно уметь ими управлять.\n\n" +
            "Исключения:\n" +
            "• иерархия Throwable → Exception/RuntimeException/Error\n" +
            "• checked‑исключения требуют обработки (IOException, SQLException)\n" +
            "• try/catch/finally и try‑with‑resources для работы с ресурсами\n\n" +
            "Логирование:\n" +
            "Используйте SLF4J + Logback, логируйте на уровне INFO/WARN/ERROR, а не через System.out.println.\n\n" +
            "Тестирование:\n" +
            "JUnit 5 и AssertJ дают удобный синтаксис для модульных тестов.\n" +
            "Покройте тестами ключевую бизнес‑логику (сервисы), а не только контроллеры.");

        createLesson(lessonRepository, javaCourse, 6, "Мини‑проект: консольный менеджер задач",
            "Практика: реализуйте небольшой консольный проект без фреймворков.\n\n" +
            "Функционал:\n" +
            "• добавление задачи (заголовок, приоритет, статус)\n" +
            "• вывод списка задач, фильтр по статусу\n" +
            "• сохранение в файл (например, JSON)\n\n" +
            "Архитектура:\n" +
            "• класс Task с полями и методами\n" +
            "• TaskRepository для загрузки/сохранения\n" +
            "• TaskService с бизнес‑логикой\n" +
            "• Main с обработкой команд пользователя.\n\n" +
            "Такой мини‑проект отлично показывает понимание ООП, коллекций и работы с файлами.");

        // Учебник (главы/страницы) для Java курса
        seedJavaBook(javaCourse);

        // Учебники для остальных курсов
        seedPythonBook(pythonCourse);
        seedDataBook(dataCourse);
        seedDevOpsBook(devopsCourse);
        seedWebBook(webCourse);
        seed1CBook(c1Course);

        // Уроки для Python
        createLesson(lessonRepository, pythonCourse, 1, "Основы Python",
            "Python — интерпретируемый язык с динамической типизацией и очень читаемым синтаксисом.\n\n" +
            "Ключевые особенности:\n" +
            "• отступы (4 пробела) определяют блоки кода\n" +
            "• нет фигурных скобок\n" +
            "• богатая стандартная библиотека\n\n" +
            "Базовые типы данных:\n" +
            "int, float, bool, str, list, dict, tuple, set.\n" +
            "Пример:\n" +
            "age = 18\n" +
            "name = 'Alice'\n" +
            "is_adult = age >= 18\n\n" +
            "Условия и циклы:\n" +
            "if age >= 18:\n" +
            "    print('Добро пожаловать')\n" +
            "for i in range(5):\n" +
            "    print(i)\n\n" +
            "Установка: скачайте Python с python.org, создайте виртуальное окружение:\n" +
            "python -m venv venv\n" +
            "venv\\Scripts\\activate (Windows)\n" +
            "pip install requests.");
        createLesson(lessonRepository, pythonCourse, 2, "Функции и модули",
            "Функции помогают переиспользовать код и делать программы чище.\n\n" +
            "Пример функции:\n" +
            "def greet(name: str) -> str:\n" +
            "    return f'Привет, {name}!'\n\n" +
            "Модули — это обычные файлы .py. Импорт:\n" +
            "import math\n" +
            "from os import path\n\n" +
            "Внешние библиотеки устанавливаются через pip:\n" +
            "pip install requests\n\n" +
            "Стандартная библиотека даёт готовые решения: json, datetime, collections, pathlib, logging.\n" +
            "На практике важно научиться читать документацию и примеры кода в официальном туториале.");
        createLesson(lessonRepository, pythonCourse, 3, "ООП в Python и фреймворки",
            "ООП в Python гибкое и лаконичное.\n\n" +
            "Класс:\n" +
            "class Dog:\n" +
            "    def __init__(self, name: str):\n" +
            "        self.name = name\n" +
            "    def bark(self):\n" +
            "        return 'Woof!'\n\n" +
            "Наследование и переопределение:\n" +
            "class Puppy(Dog):\n" +
            "    def bark(self):\n" +
            "        return 'Тяв‑тяв!'\n\n" +
            "Магические методы (__str__, __len__, __iter__) позволяют интегрировать ваши классы с синтаксисом языка.\n" +
            "В веб‑разработке часто используют Django и Flask: это фреймворки, которые берут на себя маршрутизацию, шаблоны и работу с БД.");

        // Data Engineering
        createLesson(lessonRepository, dataCourse, 1, "Введение в Data Engineering",
            "Data Engineer отвечает за построение надёжной инфраструктуры данных.\n\n" +
            "Основные задачи:\n" +
            "• интеграция источников (OLTP‑БД, очереди, файлы, API)\n" +
            "• построение ETL/ELT‑пайплайнов\n" +
            "• организация хранилища (Data Lake, DWH)\n" +
            "• обеспечение качества и доступности данных\n\n" +
            "Типичный стек: Python/Java, SQL, Airflow, Kafka, Spark, облака AWS/GCP/Azure.\n" +
            "Важно понимать разницу между транзакционной БД (для приложений) и аналитическим хранилищем.");
        createLesson(lessonRepository, dataCourse, 2, "Хранилища данных и модели",
            "Для аналитики данные укладывают в специальные модели.\n\n" +
            "Схема «звезда»:\n" +
            "• одна фактовая таблица (например, продажи)\n" +
            "• несколько таблиц измерений (клиенты, даты, товары)\n\n" +
            "Схема «снежинка» — когда измерения дополнительно нормализованы.\n\n" +
            "Используемые решения: BigQuery, Redshift, Snowflake, ClickHouse.\n" +
            "Ключевые темы: индексы, партиционирование таблиц, кластеризация, компрессия и стоимость запросов.");
        createLesson(lessonRepository, dataCourse, 3, "Apache Spark и обработка больших данных",
            "Spark — фреймворк для распределённой обработки больших объёмов данных в памяти кластера.\n\n" +
            "Основные абстракции:\n" +
            "• RDD — низкоуровневое представление распределённой коллекции\n" +
            "• DataFrame — табличные данные с именами столбцов\n" +
            "• Dataset (в Scala/Java) — типобезопасный слой над DataFrame\n\n" +
            "Частые операции: map, filter, join, groupBy, window‑функции.\n" +
            "Spark SQL позволяет писать запросы в стиле SQL поверх распределённых наборов данных.\n\n" +
            "Пример:\n" +
            "val df = spark.read.parquet(\"events\");\n" +
            "val stats = df.filter(\"country = 'RU'\")\n" +
            "              .groupBy(\"user_id\")\n" +
            "              .count();");

        createLesson(lessonRepository, dataCourse, 4, "Оркестрация: Airflow и планирование задач",
            "Apache Airflow используется для управления сложными пайплайнами данных.\n\n" +
            "Основные сущности:\n" +
            "• DAG — граф задач с зависимостями\n" +
            "• оператор — конкретное действие (PythonOperator, BashOperator, SparkSubmitOperator)\n" +
            "• расписание — когда запускать DAG (cron/interval)\n\n" +
            "Важно научиться писать идемпотентные задачи, обрабатывать ретраи и настраивать алерты при падении.");

        createLesson(lessonRepository, dataCourse, 5, "Практический пайплайн: от сырых логов к витрине",
            "Пример сценария:\n" +
            "1) Сырые логи событий поступают в S3 или HDFS.\n" +
            "2) Airflow‑DAG запускает Spark‑задачу по очистке и нормализации данных.\n" +
            "3) Результат складывается в партиционированную таблицу в DWH (BigQuery/Redshift/ClickHouse).\n" +
            "4) На основе неё строится витрина для аналитиков или дашборд в BI‑системе.\n\n" +
            "Такие end‑to‑end пайплайны — основа работы data‑инженера.");

        // DevOps
        createLesson(lessonRepository, devopsCourse, 1, "Docker: основы контейнеризации",
            "Контейнер — это лёгкая изолированная среда, в которой работает ваше приложение.\n\n" +
            "Преимущества:\n" +
            "• одинаковое окружение у разработчика и на сервере\n" +
            "• быстрое развёртывание и масштабирование\n" +
            "• удобная упаковка зависимостей\n\n" +
            "Типичный Dockerfile для Java‑приложения:\n" +
            "FROM eclipse-temurin:17-jdk\n" +
            "COPY app.jar /app.jar\n" +
            "ENTRYPOINT [\"java\", \"-jar\", \"/app.jar\"]\n\n" +
            "Основные команды:\n" +
            "docker build -t myapp .\n" +
            "docker run -p 8080:8080 myapp\n" +
            "docker ps, docker logs, docker exec.");
        createLesson(lessonRepository, devopsCourse, 2, "Kubernetes: кластеры и деплой",
            "Kubernetes управляет большим количеством контейнеров на кластере.\n\n" +
            "Главные сущности:\n" +
            "• Pod — один или несколько контейнеров, запускаемых вместе\n" +
            "• Deployment — описывает желаемое состояние (кол‑во реплик, образ)\n" +
            "• Service — даёт стабильный сетевой доступ к Pod‑ам\n" +
            "• ConfigMap/Secret — конфигурация и секреты\n\n" +
            "Манифесты описываются в YAML. Простейший deployment.yaml можно применить командой:\n" +
            "kubectl apply -f deployment.yaml\n\n" +
            "Важно понимать, как работает масштабирование, обновления (rolling update) и мониторинг кластера.");
        createLesson(lessonRepository, devopsCourse, 3, "CI/CD и автоматизация",
            "Цель CI/CD — чтобы каждая правка в коде автоматически проверялась и при необходимости выкатывалась.\n\n" +
            "Типичный пайплайн:\n" +
            "1) Триггер: git push или merge в основную ветку.\n" +
            "2) Сборка проекта и запуск тестов.\n" +
            "3) Сборка Docker‑образа и публикация в Registry.\n" +
            "4) Деплой в Kubernetes/на сервер (kubectl, Helm, ArgoCD).\n\n" +
            "Инструменты: GitHub Actions, GitLab CI, Jenkins, TeamCity.\n" +
            "Грамотный DevOps пишет пайплайны как код, хранит их в репозитории и документирует каждый шаг.");

        // Web
        createLesson(lessonRepository, webCourse, 1, "HTML и семантика",
            "HTML задаёт структуру и смысл страницы.\n\n" +
            "Семантические теги помогают поисковикам и читателям:\n" +
            "<header> — шапка сайта\n" +
            "<nav> — меню навигации\n" +
            "<main> — основное содержимое\n" +
            "<section> — логические разделы\n" +
            "<article> — самостоятельный фрагмент контента (статья, пост)\n" +
            "<footer> — подвал\n\n" +
            "Важно соблюдать иерархию заголовков h1–h6 и добавлять понятные подписи и alt‑тексты для изображений.");
        createLesson(lessonRepository, webCourse, 2, "Современный CSS: Flexbox и Grid",
            "CSS отвечает за внешний вид и адаптивность.\n\n" +
            "Flexbox отлично подходит для выравнивания блоков по одной оси.\n" +
            "Пример:\n" +
            ".row {\n" +
            "  display: flex;\n" +
            "  gap: 16px;\n" +
            "  justify-content: space-between;\n" +
            "}\n\n" +
            "Grid даёт мощный инструмент для двумерных сеток:\n" +
            ".grid {\n" +
            "  display: grid;\n" +
            "  grid-template-columns: repeat(auto-fit, minmax(250px, 1fr));\n" +
            "  gap: 20px;\n" +
            "}\n\n" +
            "Для адаптивности используют media‑queries (@media) и относительные единицы (%, rem, vw/vh).");
        createLesson(lessonRepository, webCourse, 3, "JavaScript и работа с браузером",
            "JavaScript делает страницы интерактивными.\n\n" +
            "Основы синтаксиса: переменные let/const, функции, объекты.\n" +
            "Работа с DOM:\n" +
            "const btn = document.querySelector('#save');\n" +
            "btn.addEventListener('click', () => {\n" +
            "  alert('Сохранено');\n" +
            "});\n\n" +
            "Асинхронность и fetch:\n" +
            "async function loadData() {\n" +
            "  const res = await fetch('/api/courses');\n" +
            "  const data = await res.json();\n" +
            "  console.log(data);\n" +
            "}\n\n" +
            "Современный frontend строится вокруг фреймворков React/Vue/Angular, однако фундаментом остаётся чистый JavaScript.");

        createLesson(lessonRepository, webCourse, 4, "Фреймворки и SPA‑подход",
            "Современные веб‑приложения часто реализуются как Single Page Application (SPA).\n\n" +
            "React, Vue и Angular решают задачи:\n" +
            "• компонентная архитектура\n" +
            "• управление состоянием (Redux, Vuex и др.)\n" +
            "• роутинг внутри приложения.\n\n" +
            "Но перед изучением фреймворков важно твёрдо знать: чистый JS, DOM, модули, промисы и async/await.");

        createLesson(lessonRepository, webCourse, 5, "Мини‑проект: лендинг с формой и валидацией",
            "Практическая идея: сверстать адаптивный лендинг (как твой IT BOOK),\n" +
            "добавить форму подписки/обратной связи и реализовать валидацию на JS.\n\n" +
            "Что потренируешь:\n" +
            "• сетки на Flexbox/Grid\n" +
            "• работу с формами и событиями (input, submit)\n" +
            "• обработку ошибок и отображение подсказок пользователю.");

        // 1C
        createLesson(lessonRepository, c1Course, 1, "Введение в платформу 1С",
            "1С:Предприятие — популярная платформа для автоматизации бизнеса: бухгалтерия, склад, зарплата, CRM.\n\n" +
            "Разработчик 1С работает с конфигурациями: типовыми (Бухгалтерия, УТ) или самописными.\n" +
            "В конфигураторе создаются объекты метаданных: справочники, документы, регистры сведений и накопления.\n\n" +
            "Встроенный язык 1С напоминает Pascal и тесно связан с объектами системы.");
        createLesson(lessonRepository, c1Course, 2, "Язык запросов 1С",
            "Язык запросов 1С используется для извлечения данных из регистров и таблиц.\n\n" +
            "Пример запроса по продажам:\n" +
            "ВЫБРАТЬ\n" +
            "    Товары.Номенклатура,\n" +
            "    СУММА(Товары.Количество) КАК Количество,\n" +
            "    СУММА(Товары.Сумма) КАК Сумма\n" +
            "ИЗ\n" +
            "    Документ.Продажа.Товары КАК Товары\n" +
            "ГДЕ\n" +
            "    Товары.Дата МЕЖДУ &ДатаНач И &ДатаКон\n" +
            "СГРУППИРОВАТЬ ПО\n" +
            "    Товары.Номенклатура;\n\n" +
            "Дальше результат запроса можно обойти в цикле и отрисовать отчёт или заполнить табличное поле формы.");

        Course course = javaCourse; // Для отзывов
        // Создаем тестовые отзывы
        Review review1 = new Review();
        review1.setUser(student);
        review1.setCourse(course);
        review1.setRating(5);
        review1.setComment("Great course! Very informative.");
        review1.setApproved(true);
        reviewRepository.save(review1);

        Review review2 = new Review();
        review2.setUser(teacher);
        review2.setCourse(course);
        review2.setRating(4);
        review2.setComment("Good course structure.");
        review2.setApproved(true);
        reviewRepository.save(review2);

        // Очистка демонстрационных статей: если они были созданы ранее, убираем их из публичного списка
        cleanupDemoArticles();
    }

    private User ensureUser(String email, String rawPassword, String fullName, UserRole role) {
        Optional<User> existingOpt = userRepository.findByEmail(email);
        if (existingOpt.isPresent()) {
            User existing = existingOpt.get();
            existing.setFullName(fullName);
            existing.setRole(role);
            if (existing.getPassword() == null || existing.getPassword().isBlank()) {
                existing.setPassword(passwordEncoder.encode(rawPassword));
            }
            return userRepository.save(existing);
        }
        User u = new User();
        u.setEmail(email);
        u.setPassword(passwordEncoder.encode(rawPassword));
        u.setFullName(fullName);
        u.setRole(role);
        return userRepository.save(u);
    }

    private Course createAndSaveCourse(CourseRepository repo, String title, String desc, String category, String imageUrl) {
        List<Course> byCategory = repo.findByCategory(category);
        Course c = byCategory.stream().findFirst().orElseGet(Course::new);
        c.setTitle(title);
        c.setDescription(desc);
        c.setCategory(category);
        c.setImageUrl(imageUrl);
        c.setActive(true);
        return repo.save(c);
    }

    private void cleanupDemoArticles() {
        List<Article> all = articleRepository.findAll();
        boolean changed = false;
        for (Article a : all) {
            String title = a.getTitle();
            if (title == null) continue;
            String t = title.toLowerCase();
            boolean looksDemo =
                t.contains("как учить без выгорания") ||
                t.contains("7 ошибок новичка") ||
                t.contains("кнопку, которая «точно кликается»") ||
                t.contains("что такое ci/cd на пальцах") ||
                t.contains("etl vs elt") ||
                t.contains("мини‑шпаргалка по конфигуратору") ||
                t.contains("как не запутаться в spring аннотациях") ||
                t.contains("5 правил красивого текста");
            if (looksDemo && a.isApproved()) {
                a.setApproved(false);
                changed = true;
            }
        }
        if (changed) {
            articleRepository.saveAll(all);
        }
    }

    private void createLesson(LessonRepository repo, Course course, int order, String title, String content) {
        if (course == null) return;
        Optional<Lesson> existingOpt = repo.findByCourse_IdAndOrderNumber(course.getId(), order);
        Lesson l = existingOpt.orElseGet(Lesson::new);
        l.setCourse(course);
        l.setOrderNumber(order);
        l.setTitle(title);
        l.setContent(content);
        l.setActive(true);
        repo.save(l);
    }

    private void seedJavaBook(Course javaCourse) {
        if (javaCourse == null || javaCourse.getId() == null) return;

        // Глава 1: Введение (7 страниц)
        CourseChapter ch1 = ensureChapter(javaCourse, 1, "Глава 1: Введение");
        ensurePages(ch1, 7, (page) -> switch (page) {
            case 1 -> """
                    ## Что такое Java

                    Java — объектно‑ориентированный язык и платформа для создания приложений самого разного уровня: от учебных консольных программ до банковских систем и Android‑приложений.

                    Идея Java очень простая: ты один раз пишешь код, а запускать его можно на разных операционных системах — за это отвечает виртуальная машина Java (JVM).

                    ### Где реально живёт Java

                    - банковские и финансовые приложения
                    - крупные корпоративные CRM/ERP‑системы
                    - backend‑службы (REST‑API, микросервисы)
                    - Android‑приложения

                    В этом учебнике мы идём от самых основ (переменные, типы, условия) к ООП и работе с коллекциями. На каждой странице есть не только теория, но и маленькие практические шаги.

                    ```java
                    System.out.println("Hello, Java");
                    ```

                    Попробуй прямо сейчас представить, что выведет этот код и где он может быть использован (подсказка: в методе `main` — это точка входа в программу).
                    """;
            case 2 -> """
                    ## JDK, JRE и JVM: в чём разница

                    Чтобы комфортно работать с Java, важно сразу понять три базовых термина.

                    - JDK (Java Development Kit) — набор инструментов разработчика. Здесь живёт компилятор `javac`, утилиты и всё, что нужно для сборки и запуска кода во время разработки.
                    - JRE (Java Runtime Environment) — минимальный набор для запуска уже скомпилированных программ (без инструментов разработки).
                    - JVM (Java Virtual Machine) — виртуальная машина, которая выполняет байткод (файлы `.class`). Именно она обеспечивает переносимость Java.

                    ```text
                    Исходный код (.java) → компиляция → байткод (.class) → JVM выполняет байткод
                    ```

                    Простыми словами: ты пишешь код → JDK превращает его в байткод → JVM понимает байткод и выполняет программу на конкретной машине.
                    """;
            case 3 -> """
                    ## Первая программа Java шаг за шагом

                    Ниже — классический пример «Hello, World» для Java. Разберём каждую строку, чтобы не осталось «магии».

                    ```java
                    public class Main {
                        public static void main(String[] args) {
                            System.out.println("IT BOOK");
                        }
                    }
                    ```

                    - `public class Main` — объявляем класс с именем `Main`. В Java весь код живёт внутри классов.
                    - `public static void main(String[] args)` — точка входа в программу. JVM ищет именно этот метод, чтобы запустить приложение.
                    - `System.out.println(...)` — вывод текста в консоль и перевод строки.

                    Что попробовать самому:

                    1. Измени текст в кавычках и запусти программу ещё раз.
                    2. Добавь вторую строчку `System.out.println("Вторая строка");`.
                    3. Поменяй имя класса и посмотри, что потребуется поправить в файле.
                    """;
            case 4 -> """
                    ## Переменные и типы данных

                    В Java переменная — это «коробка» с определённым типом. Тип задаёт, какие значения допустимы и какие операции разрешены.

                    Основные примитивные типы:

                    - `int` — целые числа (‑2 147 483 648 до 2 147 483 647)
                    - `long` — большие целые
                    - `double` — числа с плавающей точкой
                    - `boolean` — логический тип (true/false)
                    - `char` — одиночный символ

                    Отдельно стоит ссылочный тип `String` — строки.

                    ```java
                    int age = 18;
                    double price = 99.9;
                    boolean isStudent = true;
                    String name = "IT BOOK";
                    ```

                    Мини‑практика: придумай три переменные, которые могли бы описывать курс (название, длительность в неделях, бесплатный ли он) и запиши их в коде.
                    """;
            case 5 -> """
                    ## Операторы и выражения

                    Чтобы переменные «ожили», нужны операторы — знаки, которые описывают действия:

                    - арифметические: `+`, `-`, `*`, `/`, `%`;
                    - сравнения: `==`, `!=`, `>`, `<`, `>=`, `<=`;
                    - логические: `&&`, `||`, `!`.

                    ```java
                    int a = 10;
                    int b = 3;
                    int sum = a + b;
                    boolean more = a > b;
                    boolean inRange = a > 0 && a < 100;
                    ```

                    Постарайся вслух проговаривать, что делает каждое выражение — так логика кода быстро становится интуитивной.
                    """;
            case 6 -> """
                    ## Условия: if, else if, else

                    Условные конструкции позволяют выполнять разные ветки кода в зависимости от ситуации.

                    ```java
                    int score = 75;

                    if (score >= 90) {
                        System.out.println("Отлично");
                    } else if (score >= 70) {
                        System.out.println("Хорошо");
                    } else {
                        System.out.println("Нужно подтянуться");
                    }
                    ```

                    Попробуй придумать свою шкалу и переписать этот пример под оценки за выполнение домашних заданий по Java.
                    """;
            default -> """
                    ## Как учить Java, чтобы не перегореть

                    - Делай по 1–2 страницы учебника в день.
                    - После каждой страницы пиши микро‑конспект из 3–5 предложений своими словами.
                    - Обязательно попробуй запустить хотя бы один пример из кода и немного его изменить.

                    Простой ритуал:

                    1. Прочитал страницу → выделил 2–3 ключевые идеи.
                    2. Переписал/запустил пример кода.
                    3. Задал себе вопрос: «Где это может пригодиться в реальном проекте?».

                    Если придерживаться такого подхода даже 2–3 недели, база по Java станет заметно крепче.
                    """;
        });

        // Глава 2: ООП (10 страниц)
        CourseChapter ch2 = ensureChapter(javaCourse, 2, "Глава 2: ООП");
        ensurePages(ch2, 10, (page) -> {
            if (page == 1) return """
                    ## Класс и объект

                    Класс — это описание сущности (шаблон), а объект — конкретный экземпляр по этому шаблону.

                    ```java
                    class Course {
                        String title;
                        int durationWeeks;
                    }

                    public class Main {
                        public static void main(String[] args) {
                            Course java = new Course();
                            java.title = "Java разработка";
                            java.durationWeeks = 16;
                        }
                    }
                    ```

                    - `Course` описывает, что такое курс.
                    - `java` — конкретный курс с названием и длительностью.

                    Представь, что классы — это «чертежи», а объекты — реальные предметы, созданные по ним.
                    """;
            if (page == 2) return """
                    ## Инкапсуляция: прячем детали, открываем смысл

                    Инкапсуляция — это принцип, который говорит: внутреннее устройство объекта можно (и нужно) скрывать, наружу отдавая только понятный интерфейс.

                    ```java
                    class User {
                        private String email;

                        public User(String email) {
                            this.email = email;
                        }

                        public String getEmail() {
                            return email;
                        }
                    }
                    ```

                    - Поле `email` — `private`, его нельзя поменять напрямую «с улицы».
                    - Доступ идёт через методы (геттеры/сеттеры), которые можно контролировать.

                    Такой подход сильно облегчает поддержку кода: ты знаешь, какие места могут менять состояние объекта, а какие — нет.
                    """;
            if (page == 3) return """
                    ## Конструкторы: правильный старт объекта

                    Конструктор — это специальный метод, который вызывается при создании объекта и задаёт его стартовое состояние.

                    ```java
                    class Lesson {
                        private final String title;
                        private final int order;

                        public Lesson(String title, int order) {
                            this.title = title;
                            this.order = order;
                        }
                    }
                    ```

                    Рекомендация: через конструктор задавай именно обязательные поля, без которых объект «бессмысленен». Дополнительные настройки можно делать уже через методы.
                    """;
            if (page == 4) return """
                    ## Наследование: когда `extends`, а когда нет

                    Наследование позволяет создать новый класс на основе существующего, переиспользуя код.

                    ```java
                    class Course {
                        String title;
                    }

                    class PaidCourse extends Course {
                        int price;
                    }
                    ```

                    Важно не злоупотреблять наследованием:

                    - используй его, когда связь «является» (PaidCourse является Course);
                    - в остальных случаях лучше композиция (объект содержит другой объект).
                    """;
            if (page == 5) return """
                    ## Полиморфизм: один интерфейс — много реализаций

                    Полиморфизм позволяет работать с объектами разных классов через единый тип (обычно интерфейс или базовый класс).

                    ```java
                    interface Notifier {
                        void send(String message);
                    }

                    class EmailNotifier implements Notifier {
                        public void send(String message) { /* ... */ }
                    }

                    class SmsNotifier implements Notifier {
                        public void send(String message) { /* ... */ }
                    }
                    ```

                    Где это полезно: когда у тебя есть общий сценарий, а детали реализации можно подменять (например, разные способы оповещения пользователя).
                    """;
            if (page == 6) return """
                    ## Абстракция: выделяем суть

                    Абстракция — это умение выделить главное и отбросить лишние детали.

                    В коде для этого используются абстрактные классы (`abstract class`) и интерфейсы (`interface`).

                    Они задают, что объект должен уметь, но не всегда рассказывают, как именно это реализовано.
                    """;
            if (page == 7) return """
                    ## Интерфейсы: контракт поведения

                    Интерфейс описывает набор методов, которые должен реализовать класс.

                    ```java
                    interface PaymentGateway {
                        void pay(int amount);
                    }

                    class StripeGateway implements PaymentGateway {
                        public void pay(int amount) { /* ... */ }
                    }
                    ```

                    Основная идея: работаешь не с конкретной реализацией, а с контрактом. Так код получается более гибким и тестируемым.
                    """;
            if (page == 8) return """
                    ## equals и hashCode: зачем они нужны

                    Когда ты кладёшь объекты в коллекции (например, `HashSet` или ключи `HashMap`), Java использует методы `equals` и `hashCode`.

                    - `equals` отвечает на вопрос: «Считаем ли мы эти два объекта логически равными?».
                    - `hashCode` даёт числовое представление объекта для быстрой выборки из хэш‑структур.

                    Правило: если два объекта равны по `equals`, у них обязательно должны совпадать `hashCode`.
                    """;
            if (page == 9) return """
                    ## SOLID (очень кратко)

                    Набор из пяти принципов для поддерживаемого кода:

                    - S — Single Responsibility: у класса должна быть одна причина для изменения.
                    - O — Open/Closed: класс открыт для расширения, но закрыт для изменения.
                    - L — Liskov Substitution: наследник должен честно подменять родителя.
                    - I — Interface Segregation: лучше несколько маленьких интерфейсов, чем один огромный.
                    - D — Dependency Inversion: завись от абстракций, а не от реализаций.

                    На практике эти принципы помогают писать код, который проще развивать в долгую.
                    """;
            return """
                    ## Мини‑практика по ООП

                    Попробуй описать просткую модель IT‑курсов:

                    - класс `User` с ролями (студент, преподаватель);
                    - класс `Course` с заголовком и списком уроков;
                    - класс `Lesson` с порядковым номером и содержимым.

                    Подумай, где использовать композицию, а где — наследование, и какие поля сделать приватными.
                    """;
        });

        // Глава 3: Коллекции (8 страниц)
        CourseChapter ch3 = ensureChapter(javaCourse, 3, "Глава 3: Коллекции");
        ensurePages(ch3, 8, (page) -> {
            if (page == 1) return """
                    ## List: упорядоченный список

                    `List` хранит элементы в определённом порядке и допускает повторы.

                    ```java
                    import java.util.ArrayList;
                    import java.util.List;

                    List<String> titles = new ArrayList<>();
                    titles.add("Java");
                    titles.add("Python");
                    titles.add("Java"); // повторы допустимы
                    ```

                    Здесь важно понимать индекс (позицию элемента) и базовые операции: `add`, `get`, `remove`, `size`.
                    """;
            if (page == 2) return """
                    ## Set: только уникальные значения

                    `Set` хранит элементы без повторов. Порядок не гарантируется (в зависимости от реализации).

                    ```java
                    import java.util.HashSet;
                    import java.util.Set;

                    Set<String> categories = new HashSet<>();
                    categories.add("Java");
                    categories.add("Java");
                    categories.add("Web");
                    // В результате в множестве всего два элемента: Java, Web
                    ```

                    Такой тип удобно использовать, когда нужно проверять принадлежность (есть элемент или нет) и неважно, сколько раз он встречался.
                    """;
            if (page == 3) return """
                    ## Map: ключ → значение

                    `Map` сопоставляет ключи со значениями. Частый пример — хранение настроек или кэшей.

                    ```java
                    import java.util.HashMap;
                    import java.util.Map;

                    Map<String, Integer> lessonsCount = new HashMap<>();
                    lessonsCount.put("Java", 6);
                    lessonsCount.put("Python", 3);

                    int javaLessons = lessonsCount.getOrDefault("Java", 0);
                    ```

                    Важно помнить: ключи внутри `Map` обычно должны корректно реализовывать `equals` и `hashCode`.
                    """;
            if (page == 4) return """
                    ## Итерация по коллекциям

                    Есть несколько способов пройтись по коллекции:

                    ```java
                    List<String> items = List.of("Java", "Python", "Web");

                    // Классический for
                    for (int i = 0; i < items.size(); i++) {
                        System.out.println(items.get(i));
                    }

                    // for-each
                    for (String item : items) {
                        System.out.println(item);
                    }
                    ```

                    Для `Map` удобно использовать `entrySet()` — там сразу есть и ключ, и значение.
                    """;
            if (page == 5) return """
                    ## Stream API: декларативная обработка данных

                    Stream API позволяет писать цепочки операций над коллекциями в «функциональном» стиле.

                    ```java
                    import java.util.List;

                    var even = List.of(1, 2, 3, 4, 5, 6)
                            .stream()
                            .filter(n -> n % 2 == 0)
                            .map(n -> n * n)
                            .toList();
                    ```

                    Важная идея: Stream не хранит данные, он описывает, как их обработать. Реальная работа запускается только в терминальной операции (`toList`, `count`, `forEach` и т.п.).
                    """;
            if (page == 6) return """
                    ## Сложность операций: почему это важно

                    Когда коллекций становится много, важна их производительность.

                    - `ArrayList` — быстрый доступ по индексу (`O(1)`), но вставка в середину может быть дорогой (`O(n)`).
                    - `LinkedList` — вставка в середину дешевле, но доступ по индексу медленнее.
                    - `HashSet`/`HashMap` — быстрый поиск по ключу/элементу (`O(1)` в среднем).

                    На старте достаточно запомнить разницу между `List`, `Set` и `Map`, а к деталям сложности вернуться позже.
                    """;
            if (page == 7) return """
                    ## Коллекции и null: аккуратнее

                    В коллекции можно класть `null`, но почти всегда лучше этого избегать:

                    - легче словить `NullPointerException`
                    - код сложнее читать и проверять

                    Вместо `null` в списке часто используют:

                    - пустой список (`List.of()` или `Collections.emptyList()`)
                    - объект‑заглушку (паттерн «Null Object»)
                    """;
            return """
                    ## Мини‑проект: каталог курсов

                    Идея: сделай простой консольный каталог курсов.

                    - используй `List` для хранения всех курсов;
                    - добавь поиск курса по названию;
                    - реализуй фильтрацию по категории (Java, Web и т.п.);
                    - попробуй посчитать, сколько всего уроков во всех курсах.

                    Такой проект хорошо закрепляет работу с коллекциями и циклами.
                    """;
        });
    }

    private void seedPythonBook(Course pythonCourse) {
        if (pythonCourse == null || pythonCourse.getId() == null) return;

        CourseChapter ch1 = ensureChapter(pythonCourse, 1, "Глава 1: Зачем нужен Python");
        ensurePages(ch1, 6, (page) -> switch (page) {
            case 1 -> """
                    ## Что такое Python

                    Python — интерпретируемый язык с очень простым синтаксисом. Его часто выбирают как первый язык, потому что код читается почти как обычный текст.

                    Где используется Python:

                    - анализ данных и машинное обучение;
                    - backend‑разработка (Django, FastAPI);
                    - автоматизация рутины и скрипты;
                    - парсинг сайтов, боты, утилиты.

                    В этом учебнике мы сначала разберём базовый синтаксис, потом функции и работу с файлами, а уже затем прикоснёмся к вебу и данным.
                    """;
            case 2 -> """
                    ## Установка и первый запуск

                    1. Скачай актуальную версию Python с официального сайта python.org.
                    2. При установке на Windows обязательно поставь галочку «Add Python to PATH».
                    3. После установки в терминале должна работать команда:

                    ```bash
                    python --version
                    ```

                    Для проектов рекомендуется создавать отдельные виртуальные окружения (`venv`), чтобы не смешивать зависимости разных приложений.
                    """;
            case 3 -> """
                    ## Переменные и типы

                    В Python тип переменной определяется автоматически, но это не значит, что о нём можно забыть.

                    ```python
                    age = 18          # int
                    price = 199.9     # float
                    name = "IT BOOK"  # str
                    tags = ["python", "web"]  # list
                    ```

                    Привыкай задавать понятные имена переменным — по одному этому признаку код можно отличить «учебный» от профессионального.
                    """;
            case 4 -> """
                    ## Условия и циклы

                    Отступы в Python — часть синтаксиса. Обычно используют 4 пробела.

                    ```python
                    if age >= 18:
                        print("Доступ открыт")
                    else:
                        print("Доступ ограничен")

                    for tag in tags:
                        print(tag)
                    ```

                    Заметь: никаких фигурных скобок — структуру задают именно отступы.
                    """;
            case 5 -> """
                    ## Строки и форматирование текста

                    В реальных скриптах очень много работы крутится вокруг строк: логов, сообщений пользователю, SQL‑запросов.

                    ```python
                    name = "IT BOOK"
                    lang = "Python"
                    msg = f"Привет, {name}! Твой язык: {lang}"
                    print(msg)
                    ```

                    Форматированные строки (f‑строки) делают код короче и понятнее по сравнению с конкатенацией через `+`.
                    """;
            default -> """
                    ## Мини‑практика

                    Напиши небольшой скрипт, который:

                    1. спрашивает у пользователя имя и любимый язык;
                    2. выводит приветствие в стиле: `Привет, <имя>! Твой язык: <язык>.`;
                    3. если язык — "Python", выводит дополнительную строку с советом по изучению.

                    Такой пример кажется простым, но уже тренирует ввод/вывод, условия и строки.
                    """;
        });

        CourseChapter ch2 = ensureChapter(pythonCourse, 2, "Глава 2: Функции и коллекции");
        ensurePages(ch2, 6, (page) -> switch (page) {
            case 1 -> """
                    ## Функции: переиспользуем логику

                    Функция — это именованный блок кода, который можно вызвать несколько раз.

                    ```python
                    def greet(name: str) -> str:
                        return f"Привет, {name}!"

                    print(greet("IT BOOK"))
                    ```

                    Привыкай к аннотациям типов (`name: str`) — они помогают как людям, так и инструментам (линтеры, IDE).
                    """;
            case 2 -> """
                    ## Списки и словари

                    Два самых часто используемых типа коллекций:

                    - `list` — упорядоченный список;
                    - `dict` — ассоциативный массив (ключ → значение).

                    ```python
                    courses = ["Python", "Java", "Web"]
                    meta = {"title": "Python", "level": "beginner"}
                    ```

                    Обычная практика — хранить объекты курса в списке словарей или dataclass‑ах.
                    """;
            case 3 -> """
                    ## List comprehension

                    Краткая и мощная запись для создания списков.

                    ```python
                    nums = [1, 2, 3, 4, 5, 6]
                    even_squares = [n * n for n in nums if n % 2 == 0]
                    ```

                    Главное правило: не усложняй выражение — если оно стало слишком длинным, лучше разбить на несколько строк или вынести в функцию.
                    """;
            case 4 -> """
                    ## Работа с файлами

                    Очень частый сценарий — чтение и запись файлов.

                    ```python
                    from pathlib import Path

                    path = Path("notes.txt")
                    path.write_text("IT BOOK заметки", encoding="utf-8")

                    text = path.read_text(encoding="utf-8")
                    print(text)
                    ```

                    Библиотека `pathlib` делает работу с путями более аккуратной и кроссплатформенной.
                    """;
            case 5 -> """
                    ## Обработка ошибок

                    Даже в учебных скриптах полезно думать о том, что может пойти не так.

                    ```python
                    try:
                        value = int(input("Введите число: "))
                    except ValueError:
                        print("Это было не число")
                    else:
                        print("Квадрат:", value * value)
                    ```

                    Такой шаблон помогает не «падать» с трассировкой, а аккуратно объяснять пользователю, что случилось.
                    """;
            default -> """
                    ## Практика: мини‑конспект

                    Напиши скрипт, который:

                    - спрашивает у пользователя, какие языки он уже пробовал;
                    - сохраняет список в файл `languages.txt`;
                    - при следующем запуске читает файл и показывает, сколько языков уже записано.

                    Так ты попрактикуешь и функции, и коллекции, и работу с файлами.
                    """;
        });
    }

    private void seedDataBook(Course dataCourse) {
        if (dataCourse == null || dataCourse.getId() == null) return;

        CourseChapter ch1 = ensureChapter(dataCourse, 1, "Глава 1: Роль Data Engineer");
        ensurePages(ch1, 5, (page) -> switch (page) {
            case 1 -> """
                    ## Кто такой Data Engineer

                    Data Engineer строит «трубы» для данных: от источников до удобных витрин для аналитиков и продуктов.

                    Типичный рабочий день:

                    - подключить новый источник (БД, очередь, API);
                    - построить или доработать ETL/ELT‑пайплайн;
                    - следить за качеством и доступностью данных.
                    """;
            case 2 -> """
                    ## Источники и потребители данных

                    Важно различать:

                    - OLTP‑системы — рабочие базы приложений (короткие транзакции, частые изменения);
                    - DWH/витрины — хранилища для анализа и отчётов (читают много, пишут реже).

                    Data Engineer организует поток: из OLTP → в staging → в DWH → в BI/отчёты.
                    """;
            case 3 -> """
                    ## ETL и ELT

                    - ETL (Extract → Transform → Load) — сначала очищаем/преобразуем данные, потом грузим в хранилище.
                    - ELT (Extract → Load → Transform) — сначала грузим «как есть», затем трансформации выполняются прямо в DWH.

                    Выбор подхода зависит от объёма данных, возможностей хранилища и требований к гибкости аналитики.
                    """;
            case 4 -> """
                    ## Карьера и реальные задачи

                    Начинающий data‑инженер часто стартует с:

                    - поддержки существующих пайплайнов (разбор падений, доработки);
                    - написания несложных SQL‑запросов и отчётов;
                    - помощи аналитикам в доступе к данным.

                    По мере роста добавляются проектирование схем данных, выбор инструментов и ответственностью за целые куски инфраструктуры.
                    """;
            default -> """
                    ## Мини‑пример SQL‑аналитики

                    ```sql
                    SELECT course_id, COUNT(*) AS lessons
                    FROM lessons
                    GROUP BY course_id
                    ORDER BY lessons DESC;
                    ```

                    Такой запрос быстро показывает, какие курсы проработаны лучше всего с точки зрения количества уроков.
                    """;
        });

        CourseChapter ch2 = ensureChapter(dataCourse, 2, "Глава 2: Хранилища и модели данных");
        ensurePages(ch2, 5, (page) -> switch (page) {
            case 1 -> """
                    ## Почему нельзя жить только в одной БД

                    Рабочая база приложения (OLTP) оптимизирована под быстрые короткие транзакции: вставка заказа, изменение профиля, списание товара.

                    Для аналитики важнее другие качества:

                    - работать по большим объёмам сразу;
                    - удобно считать агрегаты (SUM, AVG, COUNT);
                    - хранить историю, а не только текущее состояние.

                    Поэтому рядом с OLTP обычно появляются: staging‑зона, витрины, DWH и внешние источники (логи, очереди).
                    """;
            case 2 -> """
                    ## Модели: звезда и снежинка

                    В DWH часто используют две классические схемы:

                    - «звезда» — одна фактовая таблица (например, продажи) и вокруг неё набор измерений (клиенты, товары, даты);
                    - «снежинка» — измерения дополнительно нормализованы и разбиты на несколько таблиц.

                    Вместо запоминания терминов лучше нарисовать конкретный пример: продажи курсов IT BOOK по датам, категориям и источникам трафика.
                    """;
            case 3 -> """
                    ## Партиционирование и индексы

                    Когда таблица растёт до миллионов и миллиардов строк, скорость запросов зависит от:

                    - грамотных индексов (поиск по ключу/диапазону);
                    - партиционирования (разбивки таблицы по дате/ключу);
                    - порядка хранения данных (кластеризация).

                    Даже простой выбор партиционирования «по дате события» может сделать ночные отчёты в разы быстрее.
                    """;
            case 4 -> """
                    ## Типичные ошибки в моделировании

                    Новички‑data‑инженеры часто:

                    - переносят OLTP‑схему в DWH «как есть»;
                    - не отделяют факты от измерений;
                    - не думают о том, какие запросы реально будут выполнять аналитики.

                    Хорошее упражнение: взять один бизнес‑вопрос (например, «сколько активных студентов в разрезе курсов») и спроектировать под него таблицы и ключи.
                    """;
            default -> """
                    ## Мини‑практика по моделированию

                    Попробуй описать таблицы для аналитики по курсам:

                    - факты: посещения уроков, покупки курсов;
                    - измерения: студент, курс, дата.

                    Сформулируй 3–4 вопроса аналитика и подумай, какие поля должны лежать в фактах и измерениях, чтобы на них можно было ответить простыми SQL‑запросами.
                    """;
        });

        CourseChapter ch3 = ensureChapter(dataCourse, 3, "Глава 3: Инструменты Data Engineer");
        ensurePages(ch3, 5, (page) -> switch (page) {
            case 1 -> """
                    ## Airflow: оркестратор задач

                    Airflow позволяет описывать пайплайны как код (DAG‑и) на Python.

                    В каждом DAG‑е есть:

                    - задачи (операторы);
                    - зависимости между ними;
                    - расписание и настройки ретраев.

                    Важно помнить, что сам DAG запускается регулярно, поэтому все операции должны быть идемпотентны: повторный запуск не должен ломать данные.
                    """;
            case 2 -> """
                    ## Spark: обработка больших данных

                    Spark даёт распределённые DataFrame‑ы и набор операций над ними.

                    Типичный сценарий:

                    1. Прочитать сырые логи из файлов/облака.
                    2. Очистить и нормализовать данные.
                    3. Сохранить результат в партиционированную таблицу.

                    Важно научиться мыслить трансформациями над наборами строк, а не циклами «for» по каждой записи.
                    """;
            case 3 -> """
                    ## Kafka и очереди сообщений

                    Когда системы обмениваются событиями в реальном времени, удобнее использовать очереди (Kafka, RabbitMQ и т.п.), а не только БД.

                    Data Engineer настраивает:

                    - топики (каналы сообщений);
                    - ключи и партиции;
                    - обработчики, которые читают события и складывают их в хранилище.

                    Такой подход помогает строить почти «онлайн»‑аналитику на базе потоков событий.
                    """;
            case 4 -> """
                    ## Мониторинг пайплайнов

                    Даже идеальный код не спасёт, если нет наблюдаемости.

                    Поэтому в задачу data‑инженера входит:

                    - алерты на падение DAG‑ов и рост времени выполнения;
                    - дэшборды по задержкам и объёмам данных;
                    - проверка качества данных (data quality checks).

                    Хорошая практика — считать для ключевых таблиц простую статистику (количество строк, доля пустых значений) и отслеживать её во времени.
                    """;
            default -> """
                    ## Итоговая мини‑практика

                    Нарисуй на бумаге или в любой схеме:

                    - источники данных для IT BOOK (веб‑лог, основная БД, платежный сервис);
                    - промежуточные слои (staging, DWH);
                    - витрины и отчёты.

                    Попробуй отметить стрелками, какие технологии могли бы здесь использоваться: Airflow, Spark, Kafka, SQL‑DWH.
                    """;
        });
    }

    private void seedDevOpsBook(Course devopsCourse) {
        if (devopsCourse == null || devopsCourse.getId() == null) return;

        CourseChapter ch1 = ensureChapter(devopsCourse, 1, "Глава 1: Основы DevOps");
        ensurePages(ch1, 5, (page) -> switch (page) {
            case 1 -> """
                    ## Что такое DevOps

                    DevOps — это не «профессия по настройке серверов», а культура взаимодействия разработки и эксплуатации.

                    Цель: поставлять изменения часто, надёжно и предсказуемо.

                    Для этого DevOps‑инженер:

                    - автоматизирует сборку и развёртывание;
                    - настраивает наблюдаемость (логи, метрики, алерты);
                    - следит за безопасностью окружения.
                    """;
            case 2 -> """
                    ## Контейнеризация с Docker

                    Контейнер упаковывает приложение и его зависимости в единый образ.

                    ```dockerfile
                    FROM eclipse-temurin:17-jdk
                    COPY app.jar /app.jar
                    ENTRYPOINT ["java","-jar","/app.jar"]
                    ```

                    После сборки образ можно запускать на любой машине с Docker, не настраивая руками JDK и окружение.
                    """;
            case 3 -> """
                    ## Kubernetes: оркестрация контейнеров

                    Kubernetes управляет множеством контейнеров в кластере:

                    - следит за количеством реплик;
                    - перезапускает упавшие Pod‑ы;
                    - распределяет трафик через Service;
                    - упрощает обновления (rolling update).

                    На старте важно понимать базовые сущности: Pod, Deployment, Service, ConfigMap, Secret.
                    """;
            case 4 -> """
                    ## CI/CD на практике

                    Представь простой пайплайн:

                    1. Разработчик делает `git push`.
                    2. CI‑система собирает проект и гоняет тесты.
                    3. При успехе образ выкладывается в Registry.
                    4. CD‑система раскатывает новую версию в Kubernetes.

                    Задача DevOps — описать этот процесс в виде кода и сделать его максимально прозрачным и надёжным.
                    """;
            default -> """
                    ## Мини‑чеклист DevOps‑мышления

                    Задавая себе вопросы:

                    - как быстро можно раскатить новую версию;
                    - что будет, если часть инфраструктуры упадёт;
                    - насколько легко откатиться назад,

                    ты уже начинаешь мыслить как DevOps‑инженер, даже если пока только пишешь учебные проекты.
                    """;
        });
    }

    private void seedWebBook(Course webCourse) {
        if (webCourse == null || webCourse.getId() == null) return;

        CourseChapter ch1 = ensureChapter(webCourse, 1, "Глава 1: Картина веб‑разработки");
        ensurePages(ch1, 5, (page) -> switch (page) {
            case 1 -> """
                    ## Из чего состоит веб‑страница

                    Веб‑разработка опирается на три ключевых технологии:

                    - HTML — структура и смысл содержимого;
                    - CSS — внешний вид и адаптивность;
                    - JavaScript — интерактивность и логика.

                    На этом курсе мы смотрим на них не по отдельности, а как на единое целое — так, как это происходит в реальных проектах.
                    """;
            case 2 -> """
                    ## Семантика HTML

                    Правильно подобранные теги помогают:

                    - пользователю — легче ориентироваться на странице;
                    - поисковикам и скринридерам — лучше понимать структуру сайта.

                    Используй `header`, `nav`, `main`, `section`, `article`, `footer` вместо бесконечных `div`.
                    """;
            case 3 -> """
                    ## Базовые принципы хорошего CSS

                    - избегай «магических чисел» и жёстких высот;
                    - используй Flexbox и Grid для раскладок;
                    - не злоупотребляй абсолютным позиционированием;
                    - работай с переменными (custom properties), чтобы проще поддерживать тему.

                    Главное — думай о том, как будет выглядеть страница на разных ширинах экрана.
                    """;
            case 4 -> """
                    ## JavaScript в браузере

                    JS позволяет реагировать на действия пользователя.

                    ```javascript
                    const button = document.querySelector("#start");
                    button.addEventListener("click", () => {
                      console.log("Курс по Web запущен");
                    });
                    ```

                    Основная идея: находишь элемент в DOM → подписываешься на событие → меняешь интерфейс или отправляешь запрос.
                    """;
            default -> """
                    ## Практика: маленький лендинг

                    Попробуй собрать на одной странице:

                    - заголовок и подзаголовок курса;
                    - блок преимуществ в виде списка;
                    - кнопку «Записаться» с обработчиком клика на JavaScript.

                    Важно не идеальное оформление, а понимание того, как HTML, CSS и JS работают вместе.
                    """;
        });

        CourseChapter ch2 = ensureChapter(webCourse, 2, "Глава 2: Структура и вёрстка страниц");
        ensurePages(ch2, 5, (page) -> switch (page) {
            case 1 -> """
                    ## Каркас страницы: от макета к HTML

                    Перед тем как писать код, полезно прикинуть каркас страницы:

                    - шапка с логотипом и навигацией;
                    - основная зона контента;
                    - подвал с дополнительными ссылками.

                    Такой набросок помогает не запутаться в блоках и сразу понимается, какие `section` и `article` понадобятся.
                    """;
            case 2 -> """
                    ## Flexbox для простых раскладок

                    Flexbox хорошо подходит для расположения элементов в одну строку:

                    - меню;
                    - карточки курсов;
                    - блоки статистики.

                    Главное — помнить про свойства `display: flex`, `justify-content`, `align-items` и `gap`, которыми можно решить 80% задач по выравниванию.
                    """;
            case 3 -> """
                    ## Grid для сложных сеток

                    CSS Grid позволяет строить двумерные сетки, когда важны и строки, и столбцы.

                    Он особенно полезен:

                    - на главной странице с многострочными блоками;
                    - в разделах с отзывами и карточками.

                    Подход `repeat(auto-fit, minmax(...))` помогает сделать сетку адаптивной без дополнительных медиа‑запросов.
                    """;
            case 4 -> """
                    ## Адаптивность и точки излома

                    Адаптивный сайт должен быть удобен:

                    - на мобильных телефонах;
                    - на планшетах;
                    - на широких десктопах.

                    Для этого используют медиазапросы (`@media`) и относительные единицы (`%`, `rem`, `vh/vw`), постепенно упрощая макет на маленьких экранах.
                    """;
            default -> """
                    ## Практика: адаптивный блок курса

                    Сверстай блок курса IT BOOK, который:

                    - в десктопной версии показывает картинку и текст рядом;
                    - на мобильной версии складывает их в колонку;
                    - имеет приятные отступы и читаемый текст.

                    Обрати внимание, как меняется порядок и размеры элементов на разных ширинах.
                    """;
        });

        CourseChapter ch3 = ensureChapter(webCourse, 3, "Глава 3: JavaScript и взаимодействие с сервером");
        ensurePages(ch3, 4, (page) -> switch (page) {
            case 1 -> """
                    ## Работа с DOM

                    Большая часть фронтенд‑логики начинается с поиска элементов и навешивания обработчиков.

                    Хорошая привычка — искать элементы по `data-*` атрибутам, а не по хрупким CSS‑классам, которые могут меняться из‑за дизайна.
                    """;
            case 2 -> """
                    ## Обработка событий пользователя

                    Клики, ввод текста, скролл — всё это события, на которые может реагировать JavaScript.

                    Важно:

                    - не вешать тяжёлую логику на каждый `scroll` без троттлинга/дебаунса;
                    - не забывать снимать обработчики при удалении элементов;
                    - минимизировать «магическое» поведение, которое пользователь не ожидает.
                    """;
            case 3 -> """
                    ## Запросы к API

                    В IT BOOK данные курсов и уроков приходят с backend‑части через REST‑API.

                    На стороне фронтенда:

                    - отправляем запрос с помощью `fetch` или `axios`;
                    - обрабатываем успешный ответ и ошибки;
                    - показываем пользователю загрузку и возможные проблемы.

                    Идея та же, что и в других языках: чётко разделять уровень данных и отображения.
                    """;
            default -> """
                    ## Мини‑проект: страница курса с данными из API

                    Подумай, как должна вести себя страница курса:

                    - загрузка общей информации о курсе;
                    - список уроков и краткие описания;
                    - ссылка на учебник и практику.

                    Такое упражнение помогает связать в голове HTML, CSS, JavaScript и API в единую картину.
                    """;
        });
    }

    private void seed1CBook(Course c1Course) {
        if (c1Course == null || c1Course.getId() == null) return;

        CourseChapter ch1 = ensureChapter(c1Course, 1, "Глава 1: Платформа 1С изнутри");
        ensurePages(ch1, 5, (page) -> switch (page) {
            case 1 -> """
                    ## Что такое 1С:Предприятие

                    1С:Предприятие — это платформа для автоматизации бизнес‑процессов: учёт, склад, зарплата, CRM и многое другое.

                    Разработчик 1С работает не только с кодом, но и с объектами метаданных: справочниками, документами, регистрами.
                    """;
            case 2 -> """
                    ## Справочники, документы, регистры

                    - Справочник — список сущностей (товары, контрагенты, склады).
                    - Документ — событие/операция (поступление, продажа, перемещение).
                    - Регистр — хранит движения и остатки (сколько товара и где он лежит).

                    Понимание этих трёх типов объектов критично для успешной разработки в 1С.
                    """;
            case 3 -> """
                    ## Встроенный язык 1С

                    Встроенный язык по синтаксису напоминает Pascal, но тесно связан с объектной моделью платформы.

                    ```1C
                    Процедура ПриОткрытии()
                        Сообщить("Привет, IT BOOK!");
                    КонецПроцедуры
                    ```

                    Начинать лучше с изучения обработчиков событий форм и простых запросов.
                    """;
            case 4 -> """
                    ## Запросы в 1С

                    Язык запросов позволяет вытаскивать из базы данные в удобном для отчётов или форм виде.

                    На первых шагах достаточно понимать:

                    - как выбирать данные из документа;
                    - как фильтровать по периоду;
                    - как группировать и агрегировать результаты.
                    """;
            default -> """
                    ## Практика: первый отчёт

                    Попробуй мысленно описать отчёт «Продажи по товарам за месяц»:

                    - из какого документа брать строки;
                    - по какому полю фильтровать период;
                    - по какому полю группировать и что суммировать.

                    Даже без написания кода такое упражнение помогает начать думать как разработчик 1С.
                    """;
        });

        CourseChapter ch2 = ensureChapter(c1Course, 2, "Глава 2: Работа в конфигураторе");
        ensurePages(ch2, 4, (page) -> switch (page) {
            case 1 -> """
                    ## Основные режимы работы

                    В 1С есть два ключевых режима:

                    - конфигуратор — здесь меняют структуру базы, пишут код, настраивают отчёты;
                    - предприятие — здесь работает конечный пользователь.

                    Разработчик большую часть времени проводит в конфигураторе, но регулярно проверяет изменения в режиме предприятия.
                    """;
            case 2 -> """
                    ## Объекты метаданных и структура конфигурации

                    Конфигурация состоит из дерева объектов:

                    - справочники;
                    - документы;
                    - регистры;
                    - подсистемы и роли.

                    Важно научиться быстро ориентироваться в этом дереве и понимать, к какому объекту относится ошибка или требуемое изменение.
                    """;
            case 3 -> """
                    ## Форма и её модули

                    У каждого объекта (справочника, документа) есть формы — то, как он выглядит для пользователя.

                    Модуль формы содержит обработчики событий:

                    - при открытии;
                    - перед записью;
                    - при нажатии на кнопки.

                    Именно здесь размещается большая часть прикладной логики, связанной с интерфейсом.
                    """;
            default -> """
                    ## Практика: мысленная доработка формы

                    Представь форму документа «Продажа товара»:

                    - какие реквизиты должны быть у шапки (контрагент, дата, склад);
                    - какие колонки нужны в табличной части (товар, количество, цена, сумма);
                    - какие проверки стоит выполнять перед записью.

                    Такое упражнение помогает думать в терминах объектов 1С, а не только одиночных строк кода.
                    """;
        });

        CourseChapter ch3 = ensureChapter(c1Course, 3, "Глава 3: Запросы и регистры");
        ensurePages(ch3, 4, (page) -> switch (page) {
            case 1 -> """
                    ## Структура типичного запроса

                    Запрос в 1С обычно состоит из:

                    - блока ВЫБРАТЬ — какие поля нужны;
                    - блока ИЗ — откуда берём данные;
                    - блока ГДЕ — фильтры;
                    - блока СГРУППИРОВАТЬ ПО и ИТОГИ ПО — агрегаты.

                    Чем лучше ты понимаешь структуру предметной области, тем проще писать понятные запросы.
                    """;
            case 2 -> """
                    ## Регистры накопления и сведений

                    Регистры накопления хранят движения (приход/расход) и остатки ресурсов, а регистры сведений — дополнительные параметры и настройки.

                    Пример:

                    - в регистре накопления «Продажи» хранится количество и сумма по документам;
                    - в регистре сведений «ЦеныНоменклатуры» — действующие цены на товары.

                    Умение правильно разделять информацию между этими регистрами сильно упрощает отчёты.
                    """;
            case 3 -> """
                    ## Оптимизация запросов

                    Как и в любой другой СУБД, запросы могут быть быстрыми и медленными.

                    На скорость влияют:

                    - правильно подобранные ключи и индексы;
                    - фильтры по измерениям регистров;
                    - отсутствие лишних полей в выборке.

                    Начинать оптимизацию лучше с понимания того, какие именно отчёты чаще всего запускают пользователи.
                    """;
            default -> """
                    ## Практика: описываем отчёт словами

                    Попробуй описать отчёт:

                    - по какому регистру он будет строиться;
                    - какие измерения и ресурсы участвуют;
                    - какие поля видит пользователь в итоговой таблице.

                    После такого анализа сам текст запроса составить значительно проще.
                    """;
        });
    }

    private CourseChapter ensureChapter(Course course, int order, String title) {
        Optional<CourseChapter> existingOpt = courseChapterRepository.findByCourseAndOrderNumber(course, order);
        CourseChapter ch = existingOpt.orElseGet(CourseChapter::new);
        ch.setCourse(course);
        ch.setOrderNumber(order);
        ch.setTitle(title);
        return courseChapterRepository.save(ch);
    }

    @FunctionalInterface
    private interface PageContentProvider {
        String content(int pageNumber);
    }

    private void ensurePages(CourseChapter chapter, int totalPages, PageContentProvider provider) {
        if (chapter == null || chapter.getId() == null) return;
        for (int p = 1; p <= totalPages; p++) {
            Optional<CoursePage> existingOpt = coursePageRepository.findByChapterAndPageNumber(chapter, p);
            CoursePage page = existingOpt.orElseGet(CoursePage::new);
            page.setChapter(chapter);
            page.setPageNumber(p);
            page.setTitle("Страница " + p);
            page.setContent(provider.content(p));
            coursePageRepository.save(page);
        }
    }
} 