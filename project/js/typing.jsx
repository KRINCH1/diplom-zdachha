document.addEventListener('DOMContentLoaded', function() {
    const dynamicText = document.querySelector('.dynamic-text');
    const words = JSON.parse(dynamicText.getAttribute('data-words'));
    let wordIndex = 0;
    let charIndex = 0;
    let isDeleting = false;
    let isLastWord = false;

    const typeEffect = () => {
        const currentWord = words[wordIndex];
        
        if (isDeleting) {
            dynamicText.textContent = currentWord.substring(0, charIndex - 1);
            charIndex--;
        } else {
            dynamicText.textContent = currentWord.substring(0, charIndex + 1);
            charIndex++;
        }

        dynamicText.classList.add('typing');

        let typeSpeed = isDeleting ? 100 : 200;

        if (!isDeleting && charIndex === currentWord.length) {
            if (currentWord === 'книги') {
                return; // Останавливаем анимацию на слове "книги"
            }
            typeSpeed = 1000;
            isDeleting = true;
        } else if (isDeleting && charIndex === 0) {
            isDeleting = false;
            wordIndex++;
            if (wordIndex === words.length) {
                wordIndex = 0;
            }
        }

        setTimeout(typeEffect, typeSpeed);
    };

    typeEffect();
});
//Выбирает элемент с текстом
//Анимация печатания и удаления
//Скорость

