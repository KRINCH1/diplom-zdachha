document.addEventListener('DOMContentLoaded', () => {
    const form = document.querySelector('form');
    if (!form) return;

    form.addEventListener('submit', (e) => {
        e.preventDefault();

        const inputs = form.querySelectorAll('input, textarea');
        let isValid = true;

        inputs.forEach(input => {
            if (!input.value.trim()) {
                isValid = false;
                showError(input, 'Это поле обязательно');
            } else {
                removeError(input);
            }

            if (input.type === 'email') {
                const emailRegex = /^[^\s@]+@[^\s@]+\.[^\s@]+$/;
                if (!emailRegex.test(input.value)) {
                    isValid = false;
                    showError(input, 'Введите корректный email');
                }
            }
        });

        if (isValid) {
            showSuccess('Сообщение отправлено!');
            form.reset();
        }
    });

    function showError(input, message) {
        const formGroup = input.closest('.form-group') || input.parentElement;
        if (!formGroup) return;
        const error = formGroup.querySelector('.error-message') || document.createElement('div');
        error.className = 'error-message';
        error.textContent = message;
        if (!formGroup.querySelector('.error-message')) {
            formGroup.appendChild(error);
        }
        formGroup.classList.add('error');
    }

    function removeError(input) {
        const formGroup = input.closest('.form-group') || input.parentElement;
        if (!formGroup) return;
        const error = formGroup.querySelector('.error-message');
        if (error) error.remove();
        formGroup.classList.remove('error');
    }

    function showSuccess(message) {
        const successMessage = document.createElement('div');
        successMessage.className = 'success-message';
        successMessage.textContent = message;
        form.insertAdjacentElement('beforebegin', successMessage);
        setTimeout(() => successMessage.remove(), 3000);
    }
});

