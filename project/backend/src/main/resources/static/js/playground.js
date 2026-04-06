const tracks={
java:{title:'Java разработка',icon:'bx-code-alt',lang:'java',summary:'ООП, коллекции и Spring-практика.',sections:[
{id:'java-intro',title:'Введение в Java',level:'Junior',time:'15 мин',goal:'Базовый синтаксис и main-метод.',task:'Сделайте консольную визитку разработчика: имя, цель обучения и часы в неделю.',list:['Используйте class Main.','Выведите минимум 3 строки.','Добавьте String и int.'],hint:'Соберите короткий profile-output.',code:`public class Main {\n    public static void main(String[] args) {\n        String name = "Student";\n        int weeklyHours = 10;\n        System.out.println("Name: " + name);\n        System.out.println("Goal: become a Java developer");\n        System.out.println("Weekly hours: " + weeklyHours);\n    }\n}`},
{id:'java-oop',title:'ООП в Java',level:'Middle',time:'20 мин',goal:'Классы, поля и методы.',task:'Создайте класс Task c title и priority и выведите описание двух задач.',list:['Сделайте отдельный класс Task.','Используйте конструктор.','Покажите метод describe().'],hint:'Подумайте о high и medium priority.',code:`class Task {\n    private final String title;\n    private final String priority;\n    Task(String title, String priority) { this.title = title; this.priority = priority; }\n    String describe() { return title + " [" + priority + "]"; }\n}\npublic class Main {\n    public static void main(String[] args) {\n        System.out.println(new Task("Refactor auth", "high").describe());\n        System.out.println(new Task("Write tests", "medium").describe());\n    }\n}`},
{id:'java-streams',title:'Коллекции и Stream API',level:'Middle',time:'20 мин',goal:'Фильтрация и среднее значение.',task:'Оставьте оценки >= 80 и посчитайте среднее через Stream API.',list:['Создайте список чисел.','Используйте filter и average.','Выведите результат.'],hint:'Для average пригодится mapToInt.',code:`import java.util.List;\npublic class Main {\n    public static void main(String[] args) {\n        List<Integer> scores = List.of(55, 72, 84, 91, 100, 67);\n        double average = scores.stream().filter(s -> s >= 80).mapToInt(Integer::intValue).average().orElse(0);\n        System.out.println("Average strong score: " + average);\n    }\n}`}
]},
python:{title:'Python разработка',icon:'bx-code-curly',lang:'python',summary:'Синтаксис, функции и автоматизация.',sections:[
{id:'python-intro',title:'Введение в Python',level:'Junior',time:'12 мин',goal:'Переменные и f-string.',task:'Выведите название курса, число уроков и статус обучения.',list:['Используйте 3 переменные.','Сделайте f-string.','Выведите 2 строки.'],hint:'Сделайте маленький progress-report.',code:`course_name = "Python Start"\nlessons_done = 4\nstatus = "learning"\n\nprint(f"Course: {course_name}")\nprint(f"Lessons done: {lessons_done}, status: {status}")`},
{id:'python-data',title:'Списки, словари и циклы',level:'Junior',time:'18 мин',goal:'Работа со структурами данных.',task:'Найдите средний балл и выведите только студентов с результатом 80+.',list:['Создайте dict.','Используйте цикл.','Посчитайте average.'],hint:'Сначала соберите values в отдельный список.',code:`students = {"Anna": 95, "Oleg": 72, "Nina": 88, "Pavel": 64}\nscores = list(students.values())\naverage = sum(scores) / len(scores)\nprint(f"Average score: {average:.1f}")\nfor name, score in students.items():\n    if score >= 80:\n        print(f"{name}: {score}")`},
{id:'python-functions',title:'Функции и модули',level:'Junior',time:'18 мин',goal:'Переиспользуемые функции.',task:'Создайте build_report(name, completed, total) и покажите 2 вызова.',list:['Функция возвращает строку.','Посчитайте процент.','Сделайте 2 примера.'],hint:'Можно округлить через round.',code:`def build_report(name, completed, total):\n    progress = round(completed / total * 100)\n    return f"{name}: {completed}/{total} lessons, {progress}% complete"\n\nprint(build_report("Anna", 7, 10))\nprint(build_report("Roman", 3, 10))`}
]},
web:{title:'Web разработка',icon:'bx-globe',lang:'javascript',summary:'DOM, формы и API на JavaScript.',sections:[
{id:'web-dom',title:'DOM и элементы страницы',level:'Junior',time:'16 мин',goal:'Отрисовка списка тем.',task:'Выведите массив тем как нумерованное меню уроков.',list:['Создайте topics.','Используйте forEach.','Покажите номер и название.'],hint:'Это близко к генерации карточек в DOM.',code:`const topics = ["HTML basics", "CSS layouts", "JavaScript events"];\ntopics.forEach((topic, index) => {\n  console.log(\`\${index + 1}. \${topic}\`);\n});`},
{id:'web-events',title:'События и интерактивность',level:'Junior',time:'18 мин',goal:'State-driven логика.',task:'Сделайте toggleLike(currentState) и покажите 3 последовательных клика.',list:['Используйте boolean.','Функция возвращает новое состояние.','Выведите историю переключений.'],hint:'Подумайте о UI-кнопке Like.',code:`function toggleLike(currentState) {\n  return !currentState;\n}\nlet liked = false;\nfor (let click = 1; click <= 3; click += 1) {\n  liked = toggleLike(liked);\n  console.log(\`Click \${click}: \${liked ? "Liked" : "Like"}\`);\n}`},
{id:'web-api',title:'Работа с API',level:'Middle',time:'22 мин',goal:'Подготовка данных к рендеру.',task:'Из массива уроков выведите только опубликованные элементы с длительностью.',list:['Создайте массив объектов.','Используйте filter + map.','Выведите строки.'],hint:'Соберите красивый console output.',code:`const lessons = [\n  { title: "Intro", published: true, minutes: 8 },\n  { title: "Flexbox", published: false, minutes: 14 },\n  { title: "Fetch API", published: true, minutes: 19 }\n];\nlessons.filter((lesson) => lesson.published).map((lesson) => \`\${lesson.title} - \${lesson.minutes} min\`).forEach((line) => console.log(line));`}
]},
data:{title:'Data Engineer',icon:'bx-data',lang:'python',summary:'Очистка данных, ETL и агрегация.',sections:[
{id:'data-clean',title:'Очистка данных',level:'Junior',time:'20 мин',goal:'Фильтрация и нормализация.',task:'Оставьте только положительные значения и выведите сумму.',list:['Используйте raw_values.','Сделайте cleaned list.','Покажите total.'],hint:'Это первый шаг почти любого ETL.',code:`raw_values = [120, 0, -4, 87, 150, -12, 33]\nclean_values = [value for value in raw_values if value > 0]\nprint("Clean values:", clean_values)\nprint("Total:", sum(clean_values))`},
{id:'data-agg',title:'Агрегация метрик',level:'Junior',time:'20 мин',goal:'Группировка и подсчёт.',task:'Посчитайте общее количество событий по каждому отделу.',list:['Используйте список словарей.','Соберите summary dict.','Выведите отдел и total.'],hint:'Подойдёт dict.get.',code:`events = [\n    {"team": "sales", "count": 4},\n    {"team": "marketing", "count": 3},\n    {"team": "sales", "count": 5},\n    {"team": "analytics", "count": 2}\n]\nsummary = {}\nfor event in events:\n    team = event["team"]\n    summary[team] = summary.get(team, 0) + event["count"]\nfor team, total in summary.items():\n    print(team, total)`},
{id:'data-etl',title:'Мини ETL-пайплайн',level:'Middle',time:'25 мин',goal:'Extract-transform-load на примере.',task:'Очистите имена товаров, переведите в нижний регистр и добавьте префикс product_.',list:['Создайте names list.','Сделайте transform через comprehension.','Выведите ready_records.'],hint:'Сделайте преобразование последовательным.',code:`names = ["  Keyboard ", "Mouse", " MONITOR", "Laptop  "]\nready_records = ["product_" + name.strip().lower() for name in names]\nprint(ready_records)`}
]},
devops:{title:'DevOps инженер',icon:'bx-server',lang:'javascript',summary:'Автоматизация, конфиги и health-check.',sections:[
{id:'devops-pipeline',title:'Автоматизация скриптов',level:'Junior',time:'16 мин',goal:'Мыслить шагами pipeline.',task:'Выведите список стадий деплоя как mini pipeline.',list:['Используйте stages array.','Пронумеруйте шаги.','Добавьте final message.'],hint:'Хорошее упражнение на мышление процессом.',code:`const stages = ["Build", "Test", "Package", "Deploy"];\nstages.forEach((stage, index) => {\n  console.log(\`Step \${index + 1}: \${stage}\`);\n});\nconsole.log("Pipeline complete");`},
{id:'devops-health',title:'Мониторинг и health-check',level:'Junior',time:'18 мин',goal:'Проверка состояния сервиса.',task:'Сделайте getServiceStatus(cpu, memory), которая возвращает healthy или warning.',list:['Используйте if/ternary.','Верните строку статуса.','Проверьте пару кейсов.'],hint:'Такая логика лежит в алертах и health-check утилитах.',code:`function getServiceStatus(cpu, memory) {\n  return cpu < 80 && memory < 80 ? "healthy" : "warning";\n}\nconsole.log(getServiceStatus(45, 63));\nconsole.log(getServiceStatus(82, 61));`},
{id:'devops-config',title:'Конфигурации и env',level:'Middle',time:'18 мин',goal:'Понять defaults в конфиге.',task:'Сделайте buildConfig(env), которая подставляет host, port и mode по умолчанию.',list:['Используйте значения по умолчанию.','Верните новый объект.','Проверьте 2 сценария.'],hint:'Это почти staging/prod-конфигурация.',code:`function buildConfig(env) {\n  return {\n    host: env.host || "localhost",\n    port: env.port || 8080,\n    mode: env.mode || "dev"\n  };\n}\nconsole.log(buildConfig({ host: "api.local", port: 9090, mode: "staging" }));\nconsole.log(buildConfig({ mode: "prod" }));`}
]}
};

const fallbackLangs=[
{id:'java',displayName:'Java',available:true,statusMessage:'Ready to run',starterCode:`public class Main {\n    public static void main(String[] args) {\n        System.out.println("Hello from IT BOOK Java Playground!");\n    }\n}`},
{id:'python',displayName:'Python',available:false,statusMessage:'Python runtime is not available on this server yet.',starterCode:`print("Hello from IT BOOK Python Playground!")`},
{id:'javascript',displayName:'JavaScript',available:false,statusMessage:'JavaScript runtime is not available on this server yet.',starterCode:`console.log("Hello from IT BOOK JavaScript Playground!");`}
];

const state={track:'java',section:'java-intro',language:'java',languages:[],running:false};

document.addEventListener('DOMContentLoaded',async()=>{
    updateAuthLink();
    renderTracks();
    renderSections();
    renderMain();
    bindStatic();
    await loadLanguages();
});

function bindStatic(){
    const trackBox=document.getElementById('playgroundTrackList');
    const sectionBox=document.getElementById('playgroundSectionList');
    const taskBox=document.getElementById('taskBody');
    if(trackBox&&!trackBox.dataset.bound){trackBox.dataset.bound='1';trackBox.addEventListener('click',(e)=>{const btn=e.target.closest('[data-track]');if(!btn)return;state.track=btn.dataset.track;state.section=currentTrack().sections[0].id;renderTracks();renderSections();renderMain();});}
    if(sectionBox&&!sectionBox.dataset.bound){sectionBox.dataset.bound='1';sectionBox.addEventListener('click',(e)=>{const btn=e.target.closest('[data-section]');if(!btn)return;state.section=btn.dataset.section;renderSections();renderMain();});}
    if(taskBox&&!taskBox.dataset.bound){taskBox.dataset.bound='1';taskBox.addEventListener('click',async(e)=>{const btn=e.target.closest('[data-action]');if(!btn)return;const a=btn.dataset.action;if(a==='load-task')loadTask();if(a==='go-course')window.location.href='index.html#sec';if(a==='run')await runCode();if(a==='reset')resetEditor();if(a==='base')loadBase();if(a==='topic')loadTask();if(a==='language'){state.language=btn.dataset.language;renderLanguageButtons();syncEditorHint();}});}
}

async function loadLanguages(){
    let langs=fallbackLangs;
    try{const res=await api.playground.getLanguages();if(Array.isArray(res)&&res.length)langs=res;}catch(_){setStatus('warning','API недоступно','Список рантаймов временно не загрузился, поэтому используется fallback-конфигурация.');setOutput('$ Playground API is temporarily unavailable. Fallback language list loaded.',false,0);}
    state.languages=langs;
    if(!langs.some((l)=>l.id===state.language))state.language=langs[0]?.id||'java';
    renderLanguageButtons();
    loadBase();
    syncRuntime();
    syncEditorHint();
}

function renderTracks(){
    document.getElementById('playgroundTrackList').innerHTML=Object.entries(tracks).map(([id,track])=>`<button type="button" class="track-card ${state.track===id?'is-active':''}" data-track="${id}"><div class="track-card-head"><span class="track-card-icon"><i class='bx ${track.icon}'></i></span><span class="playground-count-chip">${track.sections.length} разделов</span></div><div class="track-card-title" style="margin-top:14px;">${esc(track.title)}</div><div class="track-card-meta">${esc(track.summary)}</div></button>`).join('');
}

function renderSections(){
    const track=currentTrack();
    document.getElementById('sectionCountChip').textContent=`${track.sections.length} тем`;
    document.getElementById('playgroundSectionList').innerHTML=track.sections.map((s,i)=>`<button type="button" class="section-card ${state.section===s.id?'is-active':''}" data-section="${s.id}"><div class="section-card-head"><span class="section-card-number">${i+1}</span><span class="playground-count-chip">${esc(s.time)}</span></div><div class="section-card-title" style="margin-top:14px;">${esc(s.title)}</div><div class="section-card-meta">${esc(s.goal)}</div></button>`).join('');
}

function renderMain(){
    const track=currentTrack();
    const section=currentSection();
    document.getElementById('taskPanelTitle').textContent=track.title;
    document.getElementById('taskPanelSubtitle').textContent=`Практика по разделам • ${track.title}`;
    document.getElementById('taskBody').innerHTML=`<div class="task-kicker"><i class='bx bx-bulb'></i> Практика по разделу</div><div class="task-title">${esc(section.title)}</div><div class="task-goal">${esc(section.goal)}</div><div class="task-card-grid"><div class="task-mini-card"><span class="task-mini-label">Направление</span><span class="task-mini-value">${esc(track.title)}</span></div><div class="task-mini-card"><span class="task-mini-label">Рекомендуемый язык</span><span class="task-mini-value">${esc(langName(track.lang))}</span></div><div class="task-mini-card"><span class="task-mini-label">Сложность</span><span class="task-mini-value">${esc(section.level)}</span></div><div class="task-mini-card"><span class="task-mini-label">Время</span><span class="task-mini-value">${esc(section.time)}</span></div></div><div class="task-description"><h4>Что нужно сделать</h4><p>${esc(section.task)}</p></div><div class="task-checklist"><h4>Что должно быть в решении</h4><ul>${section.list.map((item)=>`<li>${esc(item)}</li>`).join('')}</ul></div><div class="task-hints"><h4>Подсказка</h4><p>${esc(section.hint)}</p></div><div class="task-actions"><button type="button" class="task-btn task-btn-primary" data-action="load-task"><i class='bx bx-code-block'></i> Загрузить задание в редактор</button><button type="button" class="task-btn task-btn-secondary" data-action="go-course"><i class='bx bx-book-open'></i> Вернуться к теории</button></div><div class="editor-shell"><div class="editor-topbar"><div class="editor-dots"><span></span><span></span><span></span></div><strong id="editorTopTitle">Свободный редактор</strong><span class="editor-status" id="editorHint">Выберите язык и запускайте код.</span></div><div class="editor-lang-row" id="playgroundLanguageRow"></div><div class="editor-area-wrap"><textarea id="playgroundEditor" class="editor-area" spellcheck="false"></textarea></div><div class="editor-toolbar"><div class="editor-actions"><button type="button" class="editor-btn editor-btn-primary" data-action="run"><i class='bx bx-play'></i> Запустить</button><button type="button" class="editor-btn editor-btn-secondary" data-action="reset"><i class='bx bx-reset'></i> Сбросить</button></div><div class="editor-quick-actions"><button type="button" class="editor-btn editor-btn-chip" data-action="base"><i class='bx bx-layer'></i> Базовый шаблон</button><button type="button" class="editor-btn editor-btn-chip" data-action="topic"><i class='bx bx-bookmark'></i> Пример по теме</button></div></div></div>`;
    bindStatic();
    renderLanguageButtons();
    const editor=document.getElementById('playgroundEditor');
    if(editor&&!editor.value) editor.value=currentLanguage().starterCode||'';
    syncEditorHint();
}

function renderLanguageButtons(){
    const row=document.getElementById('playgroundLanguageRow');
    if(!row)return;
    row.innerHTML=state.languages.map((l)=>`<button type="button" class="editor-lang-btn ${state.language===l.id?'is-active':''} ${l.available?'':'is-disabled'}" data-action="language" data-language="${l.id}">${esc(l.displayName)}<small>${esc(l.available?'Готов к запуску':'Недоступен на сервере')}</small></button>`).join('');
}

function loadTask(){state.language=currentTrack().lang;renderLanguageButtons();const editor=document.getElementById('playgroundEditor');if(editor)editor.value=currentSection().code;setStatus('success','Задание загружено',`В редактор помещён шаблон для раздела "${currentSection().title}".`);setOutput('$ Task starter loaded. Edit the code and run it.',false,0);syncEditorHint();}
function loadBase(){const editor=document.getElementById('playgroundEditor');const language=currentLanguage();if(editor&&language)editor.value=language.starterCode||'';syncEditorHint();}
function resetEditor(){loadBase();setStatus('success','Редактор очищен',`Возвращён стартовый шаблон ${langName(state.language)}.`);setOutput('$ Editor reset to the base template.',false,0);}

async function runCode(){
    if(state.running)return;
    const editor=document.getElementById('playgroundEditor');
    const button=document.querySelector('[data-action="run"]');
    const language=currentLanguage();
    if(!editor||!button||!language)return;
    if(!language.available){setStatus('warning',`${language.displayName} пока недоступен`,language.statusMessage||'Рантайм ещё не установлен на сервере.');setOutput(`$ ${language.displayName} runtime is unavailable on this server.`,true,0);return;}
    state.running=true;button.disabled=true;button.classList.add('playground-pulse');button.innerHTML="<i class='bx bx-loader-alt bx-spin'></i> Выполняется";setStatus('warning',`Запуск ${language.displayName}`,'Код отправлен в playground API, ждём результат выполнения.');setOutput(`$ Running ${language.displayName} code...\n`,false,0);
    try{const result=await api.playground.execute(language.id,editor.value);showResult(result);}catch(error){const message=error?.data?.error||'Сервис выполнения временно недоступен.';setStatus('error','Ошибка выполнения',message);setOutput(`$ Request failed\n${message}`,true,0);}finally{state.running=false;button.disabled=false;button.classList.remove('playground-pulse');button.innerHTML="<i class='bx bx-play'></i> Запустить";}
}

function showResult(result){
    const stateName=result?.status==='success'?'success':(result?.status==='timeout'||result?.status==='unavailable'?'warning':'error');
    const title=stateName==='success'?'Код выполнен успешно':(stateName==='warning'?'Нужно внимание':'Код завершился с ошибкой');
    const output=[String(result?.stdout||'').trim(),String(result?.stderr||'').trim()].filter(Boolean).join('\n\n');
    setStatus(stateName,title,result?.message||'Результат получен.');
    setOutput(output||`$ ${result?.message||'Execution finished without output.'}`,stateName==='error',Number(result?.executionTimeMs||0));
}

function setStatus(kind,title,text){
    const box=document.getElementById('consoleStatus');
    if(!box)return;
    box.classList.remove('is-success','is-warning','is-error');
    if(kind==='success')box.classList.add('is-success');
    if(kind==='warning')box.classList.add('is-warning');
    if(kind==='error')box.classList.add('is-error');
    document.getElementById('consoleStatusTitle').textContent=title;
    document.getElementById('consoleStatusText').textContent=text;
}

function setOutput(text,isError,timing){
    const out=document.getElementById('consoleOutput');
    if(!out)return;
    out.textContent=text;
    out.classList.toggle('has-error',Boolean(isError));
    document.getElementById('consoleTiming').textContent=`${timing} ms`;
    document.getElementById('consoleLabel').textContent=isError?'stderr / diagnostics':'stdout / result';
}

function syncRuntime(){
    const ready=state.languages.filter((l)=>l.available).length;
    document.getElementById('runtimeValue').textContent=`${ready}/${state.languages.length} ready`;
    const lang=currentLanguage();
    document.getElementById('consoleNote').textContent=lang.available?`${lang.displayName} можно запускать прямо сейчас. Для Python и JavaScript playground автоматически начнёт выполнять код, как только эти рантаймы будут установлены на сервере.`:`${lang.displayName} уже доступен в интерфейсе свободного редактора, но для выполнения нужен соответствующий рантайм на сервере.`;
}

function syncEditorHint(){
    const section=currentSection();
    const lang=currentLanguage();
    const top=document.getElementById('editorTopTitle');
    const hint=document.getElementById('editorHint');
    if(top&&lang)top.textContent=`${lang.displayName} Editor`;
    if(hint&&lang&&section)hint.textContent=`${lang.displayName} • раздел "${section.title}" • ${lang.available?'можно запускать':'ожидает runtime'}`;
    if(document.getElementById('runtimeValue'))syncRuntime();
}

function currentTrack(){return tracks[state.track];}
function currentSection(){return currentTrack().sections.find((s)=>s.id===state.section)||currentTrack().sections[0];}
function currentLanguage(){return state.languages.find((l)=>l.id===state.language)||fallbackLangs[0];}
function langName(id){return(state.languages.find((l)=>l.id===id)||fallbackLangs.find((l)=>l.id===id)||fallbackLangs[0]).displayName;}
function esc(v){return String(v||'').replace(/&/g,'&amp;').replace(/</g,'&lt;').replace(/>/g,'&gt;').replace(/"/g,'&quot;');}

function updateAuthLink(){
    try{
        if(typeof isLoggedIn==='function'&&isLoggedIn()){
            const user=typeof getCurrentUser==='function'?getCurrentUser():{};
            const navAuth=document.getElementById('navAuth');
            if(navAuth){navAuth.textContent=user.fullName||'Профиль';navAuth.href='profile.html';}
        }
    }catch(_){
        // ignore
    }
}
