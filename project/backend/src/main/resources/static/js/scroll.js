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
        target.scrollIntoView({ behavior: 'smooth' });
    });
});

