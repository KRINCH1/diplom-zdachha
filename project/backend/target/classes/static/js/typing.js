document.addEventListener('DOMContentLoaded', function() {
    const dynamicText = document.querySelector('.dynamic-text');
    if (!dynamicText) return;

    let words = [];
    try {
        words = JSON.parse(dynamicText.getAttribute('data-words') || '[]');
    } catch {
        words = [];
    }
    if (!Array.isArray(words) || words.length === 0) return;

    let wordIndex = 0;
    let charIndex = 0;
    let isDeleting = false;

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
                return;
            }
            typeSpeed = 1000;
            isDeleting = true;
        } else if (isDeleting && charIndex === 0) {
            isDeleting = false;
            wordIndex++;
            if (wordIndex === words.length) wordIndex = 0;
        }

        setTimeout(typeEffect, typeSpeed);
    };

    typeEffect();
});

