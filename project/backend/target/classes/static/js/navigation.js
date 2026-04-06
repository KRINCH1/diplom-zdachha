document.addEventListener('DOMContentLoaded', () => {
    ensureFavicon();
    ensureAmbientScene();
    initMotionReveals();

    const header = document.querySelector('header');
    if (!header) return;
    ensurePlaygroundLink();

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

function ensureFavicon() {
    const head = document.head;
    if (!head) return;

    let icon = head.querySelector('link[rel="icon"]');
    if (!icon) {
        icon = document.createElement('link');
        icon.rel = 'icon';
        head.appendChild(icon);
    }

    icon.type = 'image/svg+xml';
    icon.href = 'favicon.svg';
}

function ensureAmbientScene() {
    if (document.querySelector('.site-ambient')) {
        return;
    }

    const ambient = document.createElement('div');
    ambient.className = 'site-ambient';
    ambient.setAttribute('aria-hidden', 'true');

    const gradient = document.createElement('div');
    gradient.className = 'site-ambient__gradient';

    const grid = document.createElement('div');
    grid.className = 'site-ambient__grid';

    const waves = document.createElement('div');
    waves.className = 'site-ambient__waves';

    const particles = document.createElement('div');
    particles.className = 'site-ambient__particles';

    const code = document.createElement('div');
    code.className = 'site-ambient__code';

    const codeLines = [
        'const lesson = modules.find((item) => item.ready);',
        'function renderCard(title, level) { return `${title} - ${level}`; }',
        'SELECT title, difficulty FROM tasks WHERE published = true;',
        'stream().filter(score -> score >= 80).forEach(System.out::println);',
        'docker compose up --build',
        'def build_report(name, done, total): return f"{name}: {done}/{total}"',
        'fetch("/api/courses").then((response) => response.json())',
        'Map<String, Integer> stats = new HashMap<>();'
    ];
    const lineOffsets = ['8%', '19%', '31%', '44%', '56%', '67%', '78%', '88%'];

    codeLines.forEach((text, index) => {
        const line = document.createElement('span');
        line.className = 'ambient-code-line';
        line.textContent = text;
        line.style.left = lineOffsets[index] || `${12 + index * 10}%`;
        line.style.animationDelay = `${index * -2.4}s`;
        line.style.animationDuration = `${20 + index * 1.5}s`;
        code.appendChild(line);
    });

    const particleCount = 18;
    for (let index = 0; index < particleCount; index += 1) {
        const particle = document.createElement('span');
        particle.className = 'ambient-particle';
        particle.style.left = `${4 + index * 5.3}%`;
        particle.style.top = `${8 + (index % 6) * 14}%`;
        particle.style.animationDelay = `${index * -1.2}s`;
        particle.style.animationDuration = `${14 + (index % 5) * 2.3}s`;
        particle.style.width = `${6 + (index % 4) * 3}px`;
        particle.style.height = particle.style.width;
        particles.appendChild(particle);
    }

    const figures = document.createElement('div');
    figures.className = 'site-ambient__figures';

    const figureConfigs = [
        { type: 'triangle', top: '14%', left: '8%', delay: '-1s', duration: '18s' },
        { type: 'diamond', top: '24%', left: '82%', delay: '-5s', duration: '20s' },
        { type: 'ring', top: '68%', left: '12%', delay: '-2s', duration: '16s' },
        { type: 'square', top: '72%', left: '84%', delay: '-8s', duration: '22s' },
        { type: 'diamond', top: '52%', left: '62%', delay: '-3s', duration: '19s' },
        { type: 'triangle', top: '82%', left: '46%', delay: '-6s', duration: '21s' }
    ];

    figureConfigs.forEach((config) => {
        const figure = document.createElement('span');
        figure.className = `ambient-figure is-${config.type}`;
        figure.style.top = config.top;
        figure.style.left = config.left;
        figure.style.animationDelay = config.delay;
        figure.style.animationDuration = config.duration;
        figures.appendChild(figure);
    });

    ambient.appendChild(gradient);
    ambient.appendChild(grid);
    ambient.appendChild(waves);
    ambient.appendChild(particles);
    ambient.appendChild(code);
    ambient.appendChild(figures);
    document.body.prepend(ambient);
}

function initMotionReveals() {
    const targets = Array.from(document.querySelectorAll([
        'main section',
        '.course-card',
        '.playground-panel',
        '.auth-copy',
        '.auth-panel',
        '.profile-box',
        '.feature-item',
        '.program-item',
        '.course-intro',
        '.section',
        '.course-content',
        '.modal-content',
        '.course-modal-content'
    ].join(',')));

    if (!targets.length) {
        return;
    }

    const reducedMotion = window.matchMedia('(prefers-reduced-motion: reduce)').matches;
    if (reducedMotion || typeof IntersectionObserver === 'undefined') {
        targets.forEach((target) => {
            target.classList.add('motion-reveal', 'is-visible');
        });
        return;
    }

    const observer = new IntersectionObserver((entries) => {
        entries.forEach((entry) => {
            if (!entry.isIntersecting) {
                return;
            }
            entry.target.classList.add('is-visible');
            observer.unobserve(entry.target);
        });
    }, { threshold: 0.16, rootMargin: '0px 0px -8% 0px' });

    targets.forEach((target, index) => {
        if (target.closest('header') || target.classList.contains('motion-reveal')) {
            return;
        }
        target.classList.add('motion-reveal');
        target.style.transitionDelay = `${Math.min(index % 6, 5) * 45}ms`;
        observer.observe(target);
    });
}

function ensurePlaygroundLink() {
    const navList = document.querySelector('header nav ul');
    if (!navList || navList.querySelector('[data-nav-playground]')) {
        return;
    }

    const playgroundItem = document.createElement('li');
    const playgroundLink = document.createElement('a');
    playgroundLink.href = 'playground.html';
    playgroundLink.textContent = 'Компилятор';
    playgroundLink.setAttribute('data-nav-playground', 'true');

    const path = window.location.pathname || '';
    if (path.endsWith('/playground.html') || path.endsWith('playground.html')) {
        playgroundLink.classList.add('active');
    }

    playgroundItem.appendChild(playgroundLink);

    const mainLinkItem = Array.from(navList.children).find((item) => {
        const link = item.querySelector('a');
        return link && link.getAttribute('href') === 'index.html';
    });

    if (mainLinkItem && mainLinkItem.nextSibling) {
        navList.insertBefore(playgroundItem, mainLinkItem.nextSibling);
    } else {
        navList.appendChild(playgroundItem);
    }
}

function readUserFromStorage() {
    try {
        return JSON.parse(localStorage.getItem('user') || 'null');
    } catch (e) {
        return null;
    }
}
