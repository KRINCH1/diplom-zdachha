// Smooth scroll only for in-page anchor links.
// Important: some links are initialized with href="#" and later changed dynamically.
// We must check the href at click time; otherwise we can accidentally block normal navigation.
document.querySelectorAll('a').forEach(anchor => {
    anchor.addEventListener('click', function (e) {
        const href = this.getAttribute('href') || '';
        if (!href.startsWith('#')) return;
        if (href === '#') return; // allow "placeholder" links to behave normally if needed

        e.preventDefault();
        const target = document.querySelector(href);
        if (!target) return;
        target.scrollIntoView({
            behavior: 'smooth'
        });
    });
});
//для плавного скрола .
//Этот код делает следующее:
//Находит все ссылки, которые ведут на якоря внутри страницы.
//Для каждой такой ссылки добавляет обработчик события click.
//При клике на ссылку отменяет стандартное поведение (мгновенный переход к якорю).
//Плавно прокручивает страницу до элемента, на который ссылается якорь.