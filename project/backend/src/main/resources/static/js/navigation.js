document.addEventListener('DOMContentLoaded', () => {
    const header = document.querySelector('header');
    if (!header) return;

    const authLink = document.getElementById('navAuth') || document.getElementById('authLink');
    const logoutLink = document.getElementById('logoutLink');
    const storedUser = readUserFromStorage();
    const hasToken = !!localStorage.getItem('token');

    if (authLink) {
        if (storedUser && hasToken) {
            authLink.textContent = storedUser.fullName || 'Профиль';
            authLink.href = 'profile.html';
        } else {
            authLink.textContent = 'Войти';
            authLink.href = 'login.html';
        }
    }

    if (logoutLink) {
        logoutLink.style.display = storedUser && hasToken ? '' : 'none';
        logoutLink.addEventListener('click', (e) => {
            e.preventDefault();
            localStorage.removeItem('token');
            localStorage.removeItem('userId');
            localStorage.removeItem('user');
            window.location.href = 'index.html';
        });
    }

    let lastScroll = 0;
    window.addEventListener('scroll', () => {
        const currentScroll = window.pageYOffset;

        if (currentScroll > lastScroll && currentScroll > 100) {
            header.classList.add('header-hidden');
        } else {
            header.classList.remove('header-hidden');
        }

        if (currentScroll > 50) {
            header.classList.add('header-scrolled');
        } else {
            header.classList.remove('header-scrolled');
        }

        lastScroll = currentScroll;
    });
});

function readUserFromStorage() {
    try {
        return JSON.parse(localStorage.getItem('user') || 'null');
    } catch (e) {
        return null;
    }
}
