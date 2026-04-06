document.addEventListener('DOMContentLoaded', () => {
    const root = document.getElementById('courseContent');
    if (!root) return;

    const observer = new MutationObserver(() => {
        if (!root.querySelector('.course-hero')) return;
        enhanceCoursePage();
    });

    observer.observe(root, { childList: true, subtree: true });
});

function enhanceCoursePage() {
    enhanceCodeBlocks();
    enhanceAboutSection();
    enhanceMaterialsSection();
    enhancePracticeSection();
    enhanceLessonBlocks();
}

function enhanceCodeBlocks() {
    document.querySelectorAll('.code-top').forEach((top) => {
        if (!top.querySelector('.code-dots')) {
            const dots = document.createElement('span');
            dots.className = 'code-dots';
            dots.innerHTML = '<span></span><span></span><span></span>';
            const lang = top.querySelector('.lang');
            if (lang && lang.nextSibling) {
                top.insertBefore(dots, lang.nextSibling);
            } else {
                top.appendChild(dots);
            }
        }

        const items = Array.from(top.children);
        const trailing = items[items.length - 1];
        if (trailing && !trailing.classList.contains('lang') && !trailing.classList.contains('code-dots')) {
            trailing.classList.add('code-kind');
        }
    });
}

function enhanceAboutSection() {
    const about = document.getElementById('about');
    if (!about || about.querySelector('.course-guide-grid')) return;

    const courseTitle = document.querySelector('.course-hero h1')?.textContent || '';
    const guide = getSubjectGuide(courseTitle);

    const grid = document.createElement('div');
    grid.className = 'course-guide-grid';
    grid.innerHTML = guide.cards.map((card) => `
        <div class="course-guide-card">
            <div class="course-guide-icon"><i class='bx ${card.icon}'></i></div>
            <h3>${escapeHtmlLite(card.title)}</h3>
            <ul>${card.items.map((item) => `<li>${escapeHtmlLite(item)}</li>`).join('')}</ul>
        </div>
    `).join('');

    const flow = document.createElement('div');
    flow.className = 'study-flow';
    flow.innerHTML = guide.flow.map((step, index) => `
        <div class="study-step">
            <div class="study-step-label">Шаг ${index + 1}</div>
            <strong>${escapeHtmlLite(step.title)}</strong>
            <p>${escapeHtmlLite(step.text)}</p>
        </div>
    `).join('');

    about.appendChild(grid);
    about.appendChild(flow);
}

function enhanceMaterialsSection() {
    const section = document.getElementById('materials');
    if (!section || section.querySelector('.course-callout')) return;

    const callout = document.createElement('div');
    callout.className = 'course-callout';
    callout.innerHTML = '<strong>Комфортный способ учиться:</strong> сначала прочитай объяснение простыми словами, затем посмотри пример кода в рамке, потом измени его сам и только после этого переходи к следующему разделу.';
    section.appendChild(callout);
}

function enhancePracticeSection() {
    const section = document.getElementById('practice');
    if (!section || section.querySelector('.course-callout')) return;

    const callout = document.createElement('div');
    callout.className = 'course-callout';
    callout.innerHTML = '<strong>Как получить максимум пользы:</strong> не просто копируй код, а меняй названия переменных, добавляй собственные данные, пробуй сломать программу и исправить ошибку.';
    section.appendChild(callout);
}

function enhanceLessonBlocks() {
    const courseTitle = document.querySelector('.course-hero h1')?.textContent || '';
    document.querySelectorAll('details.lesson').forEach((lesson, index) => {
        const body = lesson.querySelector('.lesson-body');
        if (!body || body.querySelector('.lesson-headline')) return;

        const title = lesson.querySelector('.lesson-sum-left .t')?.textContent || `Урок ${index + 1}`;
        const time = lesson.querySelector('.lesson-sum-right span')?.textContent || '1 мин';

        const head = document.createElement('div');
        head.className = 'lesson-headline';
        head.innerHTML = `
            <div class="lesson-tags">
                <span class="lesson-tag">${escapeHtmlLite(getReadableTrack(courseTitle))}</span>
                <span class="lesson-tag">${escapeHtmlLite(time)}</span>
                <span class="lesson-tag">${escapeHtmlLite(getComplexityLabel(title, index))}</span>
            </div>
        `;
        body.prepend(head);

        const explainer = buildLessonExplainer(courseTitle, title, index);
        if (explainer) {
            const box = document.createElement('div');
            box.className = 'lesson-explainer';
            box.innerHTML = `
                <h4>${escapeHtmlLite(explainer.heading)}</h4>
                ${explainer.paragraphs.map((paragraph) => `<p>${escapeHtmlLite(paragraph)}</p>`).join('')}
                <div class="lesson-explainer-grid">
                    ${explainer.cards.map((card) => `
                        <div class="lesson-explainer-card">
                            <strong>${escapeHtmlLite(card.title)}</strong>
                            <span>${escapeHtmlLite(card.text)}</span>
                        </div>
                    `).join('')}
                </div>
            `;
            const prose = body.querySelector('.prose');
            if (prose) {
                body.insertBefore(box, prose);
            } else {
                body.appendChild(box);
            }
        }
    });
}

function buildLessonExplainer(courseTitle, lessonTitle, index) {
    const track = getReadableTrack(courseTitle);
    const title = String(lessonTitle || '').toLowerCase();

    if (track === 'Java') {
        if (title.includes('введ') || title.includes('основ')) {
            return {
                heading: 'Что здесь важно понять в Java',
                paragraphs: [
                    'Java это строго типизированный язык. Это значит, что программа заранее знает, какие данные лежат в переменной: число, строка, логическое значение или объект. Для новичка это полезно, потому что язык сразу учит думать аккуратно и не путать разные сущности.',
                    'Первый урок по Java обычно нужен не для того, чтобы запомнить весь синтаксис, а чтобы увидеть общую модель: есть класс, есть метод main, а внутри него идёт последовательность команд. Когда это становится понятным, читать чужой код уже намного легче.'
                ],
                cards: [
                    { title: 'Главная идея', text: 'Java просит писать код более явно, зато помогает строить устойчивые программы.' },
                    { title: 'На что смотреть', text: 'На типы данных, структуру метода main и порядок выполнения строк.' },
                    { title: 'Где пригодится', text: 'Это база для всех следующих тем: ООП, коллекций, Spring и backend.' }
                ]
            };
        }
        if (title.includes('ооп')) {
            return {
                heading: 'Почему ООП в Java считается базовой темой',
                paragraphs: [
                    'ООП помогает описывать программу через сущности из реального мира: пользователь, задача, заказ, урок, курс. Вместо набора несвязанных переменных мы создаём класс с понятными полями и методами, и код становится ближе к смыслу задачи.',
                    'Когда новичок понимает ООП, он начинает мыслить не строками кода, а моделями: какие данные хранит объект, что он умеет делать и как взаимодействует с другими объектами. Это очень важный шаг от учебных примеров к реальной разработке.'
                ],
                cards: [
                    { title: 'Главная идея', text: 'Класс это шаблон, объект это конкретный экземпляр с данными и поведением.' },
                    { title: 'На что смотреть', text: 'На поля, конструкторы, методы и то, какие обязанности лежат на классе.' },
                    { title: 'Где пригодится', text: 'Практически в любом backend-проекте, особенно в бизнес-логике и API.' }
                ]
            };
        }
        if (title.includes('коллек') || title.includes('stream')) {
            return {
                heading: 'Как думать о коллекциях и Stream API',
                paragraphs: [
                    'Коллекции нужны, когда данных становится больше одного значения. Например, список курсов, набор пользователей или очередь задач. Вместо десятков отдельных переменных мы работаем с одной структурой и управляем ею как единым объектом.',
                    'Stream API помогает не просто хранить данные, а аккуратно их обрабатывать: фильтровать, преобразовывать, сортировать и собирать результат. Это делает код короче, чище и ближе к человеческой логике.'
                ],
                cards: [
                    { title: 'Главная идея', text: 'List хранит порядок, Set убирает дубли, Map связывает ключ и значение.' },
                    { title: 'На что смотреть', text: 'На выбор правильной структуры и на цепочки filter/map/collect.' },
                    { title: 'Где пригодится', text: 'В обработке данных, сервисах, отчётах и любой бизнес-логике.' }
                ]
            };
        }
        if (title.includes('spring')) {
            return {
                heading: 'Что такое Spring простыми словами',
                paragraphs: [
                    'Spring это набор инструментов, который помогает собирать серверные приложения быстрее и чище. Он снимает с разработчика часть рутинной работы: создание зависимостей, настройку приложения, обработку HTTP-запросов и связь с базой данных.',
                    'Для новичка важно понять не все аннотации сразу, а общую схему: контроллер принимает запрос, сервис выполняет логику, репозиторий работает с данными. Когда эта цепочка понятна, Spring перестаёт казаться сложным.'
                ],
                cards: [
                    { title: 'Главная идея', text: 'Spring организует приложение по ролям и помогает писать меньше рутинного кода.' },
                    { title: 'На что смотреть', text: 'На Controller, Service, Repository и поток запроса через приложение.' },
                    { title: 'Где пригодится', text: 'В большинстве современных Java backend-проектов.' }
                ]
            };
        }
        return {
            heading: 'Зачем этот урок нужен в Java-маршруте',
            paragraphs: [
                'Каждая тема в Java не существует отдельно. Даже если сейчас это выглядит как локальное упражнение, позже эти знания соединяются в одну картину: объекты, коллекции, архитектура приложения и работа с сервисами.',
                'Лучший способ понять тему это не просто читать код, а объяснить себе, что делает каждая часть программы и почему автор решил написать именно так.'
            ],
            cards: [
                { title: 'Главная идея', text: 'Не учи тему изолированно, связывай её с прошлым и следующим уроком.' },
                { title: 'На что смотреть', text: 'На смысл каждой конструкции, а не только на синтаксис.' },
                { title: 'Где пригодится', text: 'Это часть общей базы, из которой складывается уверенная Java-разработка.' }
            ]
        };
    }

    if (track === 'Python') {
        if (title.includes('введ') || title.includes('основ')) {
            return {
                heading: 'Как новичку воспринимать Python',
                paragraphs: [
                    'Python ценят за читаемый синтаксис. Здесь меньше служебных слов и визуального шума, поэтому внимание легче держать не на форме записи, а на самой задаче. Для старта это один из самых комфортных языков.',
                    'Но простота синтаксиса не значит поверхностность. Через Python можно изучить важные базовые принципы программирования: переменные, ветвления, циклы, функции и работу с данными.'
                ],
                cards: [
                    { title: 'Главная идея', text: 'Python позволяет быстрее увидеть логику программы без лишней перегрузки.' },
                    { title: 'На что смотреть', text: 'На отступы, имена переменных и читаемость кода.' },
                    { title: 'Где пригодится', text: 'В автоматизации, аналитике данных, backend и скриптах.' }
                ]
            };
        }
        if (title.includes('списк') || title.includes('словар') || title.includes('структур')) {
            return {
                heading: 'Почему структуры данных в Python так важны',
                paragraphs: [
                    'Большая часть полезных программ работает не с одной переменной, а с наборами данных. Именно поэтому списки, словари, множества и кортежи в Python являются фундаментом почти любого практического кода.',
                    'Новичку важно не просто запомнить синтаксис, а научиться чувствовать, когда нужен список, когда словарь, а когда лучше использовать множество для уникальных значений.'
                ],
                cards: [
                    { title: 'Главная идея', text: 'Структура данных выбирается под задачу, а не по привычке.' },
                    { title: 'На что смотреть', text: 'На доступ по индексу, по ключу, на изменяемость и уникальность.' },
                    { title: 'Где пригодится', text: 'Практически в любом Python-коде: от скриптов до data-проектов.' }
                ]
            };
        }
        return {
            heading: 'Как извлечь максимум из этого урока по Python',
            paragraphs: [
                'В Python очень легко перейти от учебного примера к полезному мини-скрипту. Поэтому старайся после чтения темы сразу придумать маленькое применение: посчитать что-то, обработать список, вывести отчёт, прочитать файл.',
                'Чем быстрее ты начнёшь использовать тему в своём примере, тем легче она останется в памяти.'
            ],
            cards: [
                { title: 'Главная идея', text: 'Каждая тема должна быстро превращаться в работающий маленький сценарий.' },
                { title: 'На что смотреть', text: 'На краткость, читаемость и понятные имена.' },
                { title: 'Где пригодится', text: 'В ежедневной автоматизации и как база для роста в Python-направлении.' }
            ]
        };
    }

    if (track === 'Web') {
        return {
            heading: 'Как правильно изучать web-разработку',
            paragraphs: [
                'В web-разработке очень важно видеть связь между структурой, внешним видом и поведением интерфейса. То есть понимать, что HTML отвечает за каркас, CSS за визуальную подачу, а JavaScript за действия и реакцию страницы.',
                'Новичку полезно после каждого урока представлять не абстрактную тему, а конкретный интерфейс: форму входа, карточку курса, модальное окно, кнопку или список материалов.'
            ],
            cards: [
                { title: 'Главная идея', text: 'Любая тема должна отвечать на вопрос: как это влияет на интерфейс?' },
                { title: 'На что смотреть', text: 'На связь разметки, стилей и поведения страницы.' },
                { title: 'Где пригодится', text: 'При создании удобных сайтов, кабинетов и web-приложений.' }
            ]
        };
    }

    if (track === 'DevOps') {
        return {
            heading: 'Как думать о DevOps без лишней сложности',
            paragraphs: [
                'DevOps это не про одну конкретную утилиту, а про способ мышления. Главная цель здесь сделать так, чтобы приложение можно было стабильно собрать, проверить, запустить и сопровождать без постоянного ручного хаоса.',
                'Поэтому темы DevOps лучше воспринимать не как набор команд, а как цепочку: код, сборка, окружение, запуск, мониторинг и поддержка.'
            ],
            cards: [
                { title: 'Главная идея', text: 'DevOps связывает разработку и эксплуатацию в один устойчивый процесс.' },
                { title: 'На что смотреть', text: 'На автоматизацию, повторяемость и предсказуемость действий.' },
                { title: 'Где пригодится', text: 'В командах, где важно быстро и надёжно доставлять изменения.' }
            ]
        };
    }

    if (track === 'Data') {
        return {
            heading: 'Что важно понять в Data-направлении',
            paragraphs: [
                'Работа с данными начинается не с красивых графиков, а с приведения сырой информации в порядок. На практике большинство времени уходит на очистку, нормализацию и подготовку данных к дальнейшему использованию.',
                'Поэтому любой урок по data стоит читать с вопросом: как эта тема помогает сделать данные чище, понятнее и полезнее для анализа или автоматизации.'
            ],
            cards: [
                { title: 'Главная идея', text: 'Качественные данные важнее красивых, но бесполезных отчётов.' },
                { title: 'На что смотреть', text: 'На структуру таблиц, повторения, пропуски и смысл метрик.' },
                { title: 'Где пригодится', text: 'В аналитике, ETL, BI, data-платформах и автоматических отчётах.' }
            ]
        };
    }

    if (track === '1C') {
        return {
            heading: 'Как читать темы по 1C с пониманием',
            paragraphs: [
                '1C лучше всего изучать через реальные бизнес-сценарии. Здесь код и объекты платформы почти всегда связаны не с абстрактными числами, а с документами, справочниками, регистрами и процессами компании.',
                'Поэтому во время чтения темы полезно держать в голове конкретную ситуацию: продажа, склад, учёт, отчёт, движение данных между объектами.'
            ],
            cards: [
                { title: 'Главная идея', text: '1C это не просто язык, а платформа для бизнес-процессов.' },
                { title: 'На что смотреть', text: 'На то, как связаны объекты конфигурации и пользовательские действия.' },
                { title: 'Где пригодится', text: 'В корпоративной автоматизации, учёте и внутренних системах компаний.' }
            ]
        };
    }

    return null;
}

function getReadableTrack(title) {
    const key = String(title || '').toLowerCase();
    if (key.includes('python')) return 'Python';
    if (key.includes('web') || key.includes('javascript')) return 'Web';
    if (key.includes('devops')) return 'DevOps';
    if (key.includes('data')) return 'Data';
    if (key.includes('1c') || key.includes('1с')) return '1C';
    return 'Java';
}

function getComplexityLabel(title, index) {
    const value = String(title || '').toLowerCase();
    if (value.includes('введение') || value.includes('основ')) return 'Легкий старт';
    if (value.includes('ооп') || value.includes('коллек') || value.includes('структур')) return 'База + практика';
    if (value.includes('spring') || value.includes('etl') || value.includes('api') || index > 3) return 'Ближе к практике';
    return 'Учебный раздел';
}

function getSubjectGuide(title) {
    const key = String(title || '').toLowerCase();
    if (key.includes('python')) {
        return {
            cards: [
                { icon: 'bx-code-curly', title: 'Что изучишь', items: ['Синтаксис, функции и структуры данных', 'Работу со скриптами, модулями и автоматизацией', 'Хорошую базу для backend и data-задач'] },
                { icon: 'bx-briefcase-alt-2', title: 'Где применяется', items: ['Автоматизация и внутренние инструменты', 'Data-задачи и аналитика', 'Backend, API, боты и сервисы'] },
                { icon: 'bx-wrench', title: 'Инструменты', items: ['Python, pip, virtualenv', 'VS Code или PyCharm', 'requests, pandas, FastAPI'] }
            ],
            flow: [
                { title: 'Понять синтаксис', text: 'Начни с переменных, условий, циклов и функций.' },
                { title: 'Закрепить на задачах', text: 'Делай короткие упражнения после каждой темы.' },
                { title: 'Собрать мини-проект', text: 'Лучше всего знания закрепляются на своей идее.' },
                { title: 'Выбрать специализацию', text: 'После базы переходи в data, backend или automation.' }
            ]
        };
    }
    if (key.includes('web') || key.includes('javascript')) {
        return {
            cards: [
                { icon: 'bx-layout', title: 'Что изучишь', items: ['Структуру страницы и работу DOM', 'События, формы и поведение интерфейса', 'Основы запросов к API и интерактивного UI'] },
                { icon: 'bx-globe', title: 'Где применяется', items: ['Сайты, лендинги и личные кабинеты', 'Фронтенд web-приложений', 'Интерактивные панели и сервисы'] },
                { icon: 'bx-devices', title: 'Инструменты', items: ['HTML, CSS, JavaScript', 'DevTools браузера', 'React, Vue и компонентный подход'] }
            ],
            flow: [
                { title: 'Сделать основу', text: 'Понять структуру и поведение страницы.' },
                { title: 'Добавить интерактив', text: 'Научиться реагировать на действия пользователя.' },
                { title: 'Работать с данными', text: 'Подключить API и показать результат в интерфейсе.' },
                { title: 'Отполировать UX', text: 'Сделать страницу удобной, понятной и красивой.' }
            ]
        };
    }
    if (key.includes('devops')) {
        return {
            cards: [
                { icon: 'bx-server', title: 'Что изучишь', items: ['Контейнеризацию, CI/CD и конфиги', 'Основы мониторинга и health-check', 'Подход к стабильной инфраструктуре'] },
                { icon: 'bx-cloud', title: 'Где применяется', items: ['Сборка и выкладка сервисов', 'Поддержка окружений и инфраструктуры', 'Автоматизация и надёжность продукта'] },
                { icon: 'bx-terminal', title: 'Инструменты', items: ['Linux, Docker, bash', 'GitHub Actions, CI/CD', 'Nginx, Kubernetes, логирование'] }
            ],
            flow: [
                { title: 'Понять процессы', text: 'Разобраться, как код доходит до продакшна.' },
                { title: 'Автоматизировать', text: 'Убирать ручные шаги через пайплайны.' },
                { title: 'Следить за состоянием', text: 'Уметь быстро видеть проблемы в сервисе.' },
                { title: 'Думать о надёжности', text: 'DevOps это про устойчивость системы.' }
            ]
        };
    }
    if (key.includes('data')) {
        return {
            cards: [
                { icon: 'bx-data', title: 'Что изучишь', items: ['Очистку, агрегацию и подготовку данных', 'Основы SQL и ETL-процессов', 'Логику построения полезных дата-потоков'] },
                { icon: 'bx-line-chart', title: 'Где применяется', items: ['Аналитика и отчётность', 'ETL и подготовка данных', 'Хранилища и дата-платформы'] },
                { icon: 'bx-table', title: 'Инструменты', items: ['SQL, Python, pandas', 'Airflow, Spark, Hadoop', 'PostgreSQL и облачные сервисы'] }
            ],
            flow: [
                { title: 'Собрать данные', text: 'Понять источник и формат информации.' },
                { title: 'Очистить', text: 'Убрать ошибки, пустые значения и шум.' },
                { title: 'Преобразовать', text: 'Сделать данные понятными для анализа.' },
                { title: 'Автоматизировать', text: 'Превратить ручной процесс в pipeline.' }
            ]
        };
    }
    if (key.includes('1c') || key.includes('1с')) {
        return {
            cards: [
                { icon: 'bx-building-house', title: 'Что изучишь', items: ['Объекты конфигурации и формы', 'Логику документов, справочников и регистров', 'Практические сценарии из бизнес-систем'] },
                { icon: 'bx-briefcase', title: 'Где применяется', items: ['Учёт и автоматизация бизнеса', 'Склад, финансы, документы', 'Корпоративные информационные системы'] },
                { icon: 'bx-spreadsheet', title: 'Инструменты', items: ['1С:Предприятие и Конфигуратор', 'Формы, отчёты и обработки', 'Клиент-серверная архитектура'] }
            ],
            flow: [
                { title: 'Понять объекты', text: 'Разобраться, из чего состоит конфигурация.' },
                { title: 'Освоить формы', text: 'Научиться работать с интерфейсом и данными.' },
                { title: 'Добавить бизнес-логику', text: 'Связать документы, регистры и код.' },
                { title: 'Думать сценарием', text: 'Смотреть на задачу глазами компании.' }
            ]
        };
    }
    return {
        cards: [
            { icon: 'bx-code-alt', title: 'Что изучишь', items: ['Синтаксис, ООП и работу с данными', 'Коллекции, архитектуру программы и чистый код', 'Подход к разработке реальных backend-задач'] },
            { icon: 'bx-briefcase-alt', title: 'Где применяется', items: ['Enterprise-системы и backend', 'Микросервисы, API и бизнес-логика', 'Корпоративные и высоконагруженные приложения'] },
            { icon: 'bx-cog', title: 'Инструменты', items: ['JDK, IntelliJ IDEA, Maven/Gradle', 'Spring Boot и тестирование', 'Git и проектная структура'] }
        ],
        flow: [
            { title: 'Освоить базу', text: 'Понять типы, методы, условия и циклы.' },
            { title: 'Перейти к объектам', text: 'Научиться моделировать сущности через классы.' },
            { title: 'Работать с данными', text: 'Использовать коллекции и сервисную логику.' },
            { title: 'Собрать проект', text: 'Применить знания в учебном мини-приложении.' }
        ]
    };
}

function escapeHtmlLite(value) {
    return String(value || '')
        .replace(/&/g, '&amp;')
        .replace(/</g, '&lt;')
        .replace(/>/g, '&gt;')
        .replace(/"/g, '&quot;');
}
