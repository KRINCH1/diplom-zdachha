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

        // Примеры пользовательских статей (создаём 1 раз, чтобы не плодить дубли)
        if (articleRepository.count() == 0) {
            Article a1 = new Article();
            a1.setTitle("Java: как учить без выгорания (план на 2 недели)");
            a1.setCategory("Java");
            a1.setAuthor(student);
            a1.setApproved(true);
            a1.setContent(
                "Короткий план, который реально работает:\n\n" +
                "1) 30–45 минут синтаксис + маленькие упражнения\n" +
                "2) 15 минут чтение чужого кода (GitHub)\n" +
                "3) 10 минут конспект в «Материалах»\n\n" +
                "Мини‑чеклист:\n" +
                "• классы/объекты/методы\n" +
                "• исключения (try/catch)\n" +
                "• коллекции (List/Set/Map)\n\n" +
                "Мини‑пример (stream):\n" +
                "```java\n" +
                "var nums = java.util.List.of(1,2,3,4,5,6);\n" +
                "var even = nums.stream().filter(n -> n % 2 == 0).toList();\n" +
                "System.out.println(even);\n" +
                "```\n"
            );

            Article a2 = new Article();
            a2.setTitle("Python: 7 ошибок новичка и как их исправить");
            a2.setCategory("Python");
            a2.setAuthor(teacher);
            a2.setApproved(true);
            a2.setContent(
                "Самые частые ошибки:\n" +
                "• не использовать venv\n" +
                "• смешивать табы и пробелы\n" +
                "• ловить Exception «на всё»\n" +
                "• писать всё в одном файле\n\n" +
                "Полезная привычка — сразу включить линтер/форматтер:\n" +
                "```bash\n" +
                "python -m venv venv\n" +
                "venv\\Scripts\\activate\n" +
                "pip install ruff black\n" +
                "```\n"
            );

            Article a3 = new Article();
            a3.setTitle("Web: как сделать кнопку, которая «точно кликается»");
            a3.setCategory("Web");
            a3.setAuthor(admin);
            a3.setApproved(true);
            a3.setContent(
                "Если у кнопки/ссылки странное поведение (например, ЛКМ не работает) — проверь:\n\n" +
                "• нет ли `preventDefault()` на клике\n" +
                "• не перекрывает ли элемент прозрачный слой (z-index)\n" +
                "• не стоит ли `pointer-events: none`\n\n" +
                "Мини‑пример:\n" +
                "```js\n" +
                "document.querySelector('#btn').addEventListener('click', (e) => {\n" +
                "  console.log('click', e.button);\n" +
                "});\n" +
                "```\n"
            );

            Article a4 = new Article();
            a4.setTitle("DevOps: что такое CI/CD на пальцах");
            a4.setCategory("DevOps");
            a4.setAuthor(teacher);
            a4.setApproved(true);
            a4.setContent(
                "CI/CD — это автоматизация:\n" +
                "• сборки\n" +
                "• тестов\n" +
                "• доставки и деплоя\n\n" +
                "Пример простого пайплайна (идея):\n" +
                "1) push → 2) build → 3) test → 4) deploy\n\n" +
                "Полезная команда для диагностики контейнера:\n" +
                "```bash\n" +
                "docker ps\n" +
                "docker logs -f <container>\n" +
                "```\n"
            );

            Article a5 = new Article();
            a5.setTitle("Data Engineering: ETL vs ELT — в чём разница?");
            a5.setCategory("Data Engineering");
            a5.setAuthor(admin);
            a5.setApproved(true);
            a5.setContent(
                "ETL: Transform происходит ДО загрузки в хранилище.\n" +
                "ELT: Load происходит раньше, Transform — уже в хранилище.\n\n" +
                "Грубо:\n" +
                "• ETL — классика, когда трансформации тяжёлые и заранее известны\n" +
                "• ELT — удобно с современными DWH (BigQuery/Snowflake) и гибкой аналитикой\n\n" +
                "Мини‑SQL для проверки качества данных:\n" +
                "```sql\n" +
                "SELECT category, COUNT(*) cnt\n" +
                "FROM courses\n" +
                "GROUP BY category\n" +
                "ORDER BY cnt DESC;\n" +
                "```\n"
            );

            Article a6 = new Article();
            a6.setTitle("1C: мини‑шпаргалка по конфигуратору");
            a6.setCategory("1C");
            a6.setAuthor(student);
            a6.setApproved(true);
            a6.setContent(
                "Быстрые термины:\n" +
                "• Справочник — список сущностей (товары/клиенты)\n" +
                "• Документ — операция (продажа/поступление)\n" +
                "• Регистр — хранение движений/остатков\n\n" +
                "Мини‑пример:\n" +
                "```1C\n" +
                "Сообщить(\"Привет, 1C!\");\n" +
                "```\n"
            );

            Article a7 = new Article();
            a7.setTitle("Java: как не запутаться в Spring аннотациях");
            a7.setCategory("Java");
            a7.setAuthor(teacher);
            a7.setApproved(true);
            a7.setContent(
                "Одна мысль: аннотации показывают РОЛЬ класса.\n\n" +
                "• @Controller/@RestController — вход HTTP\n" +
                "• @Service — бизнес‑логика\n" +
                "• @Repository — доступ к данным\n\n" +
                "Мини‑пример:\n" +
                "```java\n" +
                "@RestController\n" +
                "class PingController {\n" +
                "  @GetMapping(\"/ping\")\n" +
                "  String ping() { return \"pong\"; }\n" +
                "}\n" +
                "```\n"
            );

            Article a8 = new Article();
            a8.setTitle("Web: 5 правил красивого текста (типографика)");
            a8.setCategory("Web");
            a8.setAuthor(admin);
            a8.setApproved(true);
            a8.setContent(
                "Чтобы текст читался «дорого», даже на тёмной теме:\n\n" +
                "• line-height 1.7–1.9\n" +
                "• ограничить ширину текста (max-width)\n" +
                "• нормальные отступы между абзацами\n" +
                "• моноширинный шрифт только для кода\n" +
                "• меньше центра — больше левого выравнивания\n"
            );

            articleRepository.saveAll(List.of(a1, a2, a3, a4, a5, a6, a7, a8));
        }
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

        // Глава 1: Введение (5 страниц)
        CourseChapter ch1 = ensureChapter(javaCourse, 1, "Глава 1: Введение");
        ensurePages(ch1, 5, (page) -> switch (page) {
            case 1 -> "## Что такое Java\n\nJava — объектно‑ориентированный язык и платформа.\n\n```java\nSystem.out.println(\"Hello, Java\");\n```\n";
            case 2 -> "## JDK, JRE и JVM\n\n- **JDK**: инструменты разработчика (компилятор, утилиты)\n- **JRE**: среда выполнения\n- **JVM**: виртуальная машина\n";
            case 3 -> "## Первая программа\n\nСтруктура `public static void main(String[] args)`.\n\n```java\npublic class Main {\n  public static void main(String[] args) {\n    System.out.println(\"IT BOOK\");\n  }\n}\n```\n";
            case 4 -> "## Переменные и типы\n\n`int`, `long`, `double`, `boolean`, `String`.\n\nСовет: начинай с простого и пиши больше маленьких программ.\n";
            default -> "## Как учиться\n\nДелай по 1–2 страницы в день + маленькое упражнение. Главное — регулярность.\n";
        });

        // Глава 2: ООП (10 страниц)
        CourseChapter ch2 = ensureChapter(javaCourse, 2, "Глава 2: ООП");
        ensurePages(ch2, 10, (page) -> {
            if (page == 1) return "## Класс и объект\n\nКласс — шаблон, объект — экземпляр.\n";
            if (page == 2) return "## Инкапсуляция\n\nСкрывай поля, открывай методы.\n\n```java\nclass User {\n  private String email;\n  public String getEmail() { return email; }\n}\n```\n";
            if (page == 3) return "## Конструкторы\n\nКонструктор задаёт начальное состояние объекта.\n";
            if (page == 4) return "## Наследование\n\n`extends` помогает переиспользовать код, но не злоупотребляй.\n";
            if (page == 5) return "## Полиморфизм\n\nОдин интерфейс — разные реализации.\n";
            if (page == 6) return "## Абстракция\n\nАбстрактный класс и интерфейс.\n";
            if (page == 7) return "## Интерфейсы\n\nКонтракт поведения.\n";
            if (page == 8) return "## equals/hashCode\n\nНужны для корректной работы в коллекциях.\n";
            if (page == 9) return "## SOLID (кратко)\n\n5 принципов для поддерживаемого кода.\n";
            return "## Мини‑практика\n\nСделай классы `User`, `Course`, `Lesson` и потренируй связи между ними.\n";
        });

        // Глава 3: Коллекции (8 страниц)
        CourseChapter ch3 = ensureChapter(javaCourse, 3, "Глава 3: Коллекции");
        ensurePages(ch3, 8, (page) -> {
            if (page == 1) return "## List\n\nУпорядоченная коллекция, допускает повторы.\n";
            if (page == 2) return "## Set\n\nУникальные элементы.\n";
            if (page == 3) return "## Map\n\nКлюч → значение.\n";
            if (page == 4) return "## Итерация\n\nfor-each, iterator.\n";
            if (page == 5) return "## Stream API\n\nfilter/map/collect.\n\n```java\nvar even = List.of(1,2,3,4).stream().filter(n -> n%2==0).toList();\n```\n";
            if (page == 6) return "## Сложность операций\n\nПонимай O(1), O(n) на базовом уровне.\n";
            if (page == 7) return "## Коллекции и null\n\nСтарайся избегать null в коллекциях без необходимости.\n";
            return "## Мини‑проект\n\nСделай “каталог курсов” на коллекциях: добавление/поиск/сортировка.\n";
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