document.querySelectorAll('a[href^="#"]').forEach(anchor => {
    anchor.addEventListener('click', function (e) {
        e.preventDefault();
        document.querySelector(this.getAttribute('href')).scrollIntoView({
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