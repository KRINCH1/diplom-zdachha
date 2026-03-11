document.addEventListener('DOMContentLoaded', function() {
    const loginForm = document.querySelector('.login-form');
    
    loginForm.addEventListener('submit', function(e) {
        e.preventDefault();
        
        const email = document.getElementById('email').value;
        const password = document.getElementById('password').value;
        
        // Здесь можно добавить валидацию и отправку данных на сервер
        console.log('Попытка входа:', { email, password });
        
        // Пример анимации кнопки при нажатии
        const button = document.querySelector('.login-btn');
        button.style.transform = 'scale(0.95)';
        setTimeout(() => {
            button.style.transform = 'scale(1)';
        }, 100);
    });
});
//обработчик события на форму входа (login-form), который срабатывает, когда страница полностью загружена (DOMContentLoaded).