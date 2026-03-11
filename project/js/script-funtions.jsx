// Дополнительные функции для работы с интерфейсом

function showTab(tabName) {
    const tabs = ['theory', 'practice', 'playground'];
    tabs.forEach(tab => {
        const element = document.getElementById(tab);
        if (tab === tabName) {
            element.classList.remove('hidden');
        } else {
            element.classList.add('hidden');
        }
    });
}

function showTopicContent(courseId, chapterTitle, topicName) {
    const course = courseData[courseId];
    const chapter = course.chapters.find(ch => ch.title === chapterTitle);
    const topic = chapter.topics.find(t => t.name === topicName);
    
    const content = document.getElementById('theory');
    content.innerHTML = `
        <button onclick="showCourseInfo('${courseId}')">← Назад</button>
        <h3>${topic.name}</h3>
        <div class="theory-content">
            <h4>Теория:</h4>
            <div class="theory-text">${topic.theory}</div>
            
            <h4>Синтаксис:</h4>
            <pre><code>${topic.syntax}</code></pre>
            
            <h4>Практическое задание:</h4>
            <div class="practice-task">
                <p>${topic.practice.task}</p>
                <button onclick="toggleSolution(this, '${topicName}')">
                    Показать решение
                </button>
                <pre class="solution hidden"><code>${topic.practice.solution}</code></pre>
            </div>
        </div>
    `;
}

function toggleSolution(button, topicName) {
    const solution = button.nextElementSibling;
    if (solution.classList.contains('hidden')) {
        solution.classList.remove('hidden');
        button.textContent = 'Скрыть решение';
    } else {
        solution.classList.add('hidden');
        button.textContent = 'Показать решение';
    }
}

function runCode(button) {
    const codeInput = button.previousElementSibling;
    const outputDiv = button.parentElement.nextElementSibling;
    
    // В реальном приложении здесь был бы код для выполнения кода
    // через API или встроенный интерпретатор
    outputDiv.innerHTML = `
        <p>Результат выполнения:</p>
        <pre>Код выполнен успешно!</pre>
    `;
}
//набор функций для управления интерфейсом учебного приложения или платформы, где пользователи могут изучать теорию, выполнять практические задания и тестировать код