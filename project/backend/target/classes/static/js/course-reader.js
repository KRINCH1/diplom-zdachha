document.addEventListener('DOMContentLoaded', () => {
    const params = new URLSearchParams(window.location.search);
    const chapterId = params.get('chapterId');
    const page = Number(params.get('page') || '1');

    const readerBox = document.getElementById('readerBox');
    const pageCounter = document.getElementById('pageCounter');
    const backToCourse = document.getElementById('backToCourse');

    if (!chapterId) {
        readerBox.innerHTML = '<div style="color:#ff6b6b;">Не указана глава</div>';
        return;
    }

    updateAuthUI();

    api.get(`/api/course-book/chapters/${chapterId}/pages/${page}`)
        .then((dto) => {
            const total = dto && typeof dto.totalPages === 'number' ? dto.totalPages : 1;
            const title = dto && dto.title ? dto.title : `Страница ${page}`;
            const content = dto && dto.content ? dto.content : '';

            pageCounter.textContent = `Страница ${page} из ${total}`;

            // try infer course id to link back (via pages list -> chapter->course not included)
            // fallback to previous page: use history
            if (backToCourse) {
                backToCourse.addEventListener('click', (e) => {
                    if (document.referrer && document.referrer.includes('course.html')) return;
                    e.preventDefault();
                    window.history.length > 1 ? window.history.back() : (window.location.href = 'index.html');
                });
            }

            const prevPage = page - 1;
            const nextPage = page + 1;

            readerBox.innerHTML = `
                <div class="panel">
                    <div class="title">${escapeHtml(title)}</div>
                    <div class="sub">Глава ${escapeHtml(String(chapterId))}</div>
                    <div class="prose">${formatRichText(content)}</div>
                    <div class="nav-row">
                        <a class="nav-btn" id="prevBtn" href="course-reader.html?chapterId=${encodeURIComponent(chapterId)}&page=${prevPage}">
                            <i class='bx bx-left-arrow-alt'></i> Предыдущая
                        </a>
                        <a class="nav-btn" id="nextBtn" href="course-reader.html?chapterId=${encodeURIComponent(chapterId)}&page=${nextPage}">
                            Следующая <i class='bx bx-right-arrow-alt'></i>
                        </a>
                    </div>
                </div>
            `;

            const prevBtn = document.getElementById('prevBtn');
            const nextBtn = document.getElementById('nextBtn');
            if (prevBtn && page <= 1) prevBtn.setAttribute('aria-disabled', 'true');
            if (nextBtn && page >= total) nextBtn.setAttribute('aria-disabled', 'true');
        })
        .catch(() => {
            readerBox.innerHTML = '<div style="color:#ff6b6b;">Не удалось загрузить страницу</div>';
        });
});

function escapeHtml(s) {
    return String(s || '')
        .replace(/&/g, '&amp;')
        .replace(/</g, '&lt;')
        .replace(/>/g, '&gt;')
        .replace(/"/g, '&quot;');
}

// Same mini rich-text formatter as in course.html: paragraphs + ```fences```.
function formatRichText(input) {
    const raw = String(input || '');
    if (!raw.trim()) return '<p>Материал добавляется…</p>';

    const parts = raw.split(/```/g);
    let html = '';
    for (let i = 0; i < parts.length; i++) {
        const chunk = parts[i];
        if (i % 2 === 1) {
            const lines = chunk.replace(/\r\n/g, '\n').split('\n');
            let lang = lines[0].trim();
            const code = (lines.length > 1 ? lines.slice(1).join('\n') : chunk).trimEnd();
            if (!lang || lang.includes(' ') || lang.length > 20) lang = 'code';
            html += `<div class="code-block"><div class="code-top"><span class="lang">${escapeHtml(lang)}</span><span></span></div><pre><code>${escapeHtml(code)}</code></pre></div>`;
        } else {
            const safe = escapeHtml(chunk).replace(/\r\n/g, '\n');
            const blocks = safe.split(/\n\s*\n/g).map(p => p.trim()).filter(Boolean);
            html += blocks.map(block => renderTextBlock(block)).join('');
        }
    }
    return html || '<p>Материал добавляется…</p>';
}

function renderTextBlock(block) {
    const lines = String(block || '').split('\n').map(l => l.trimEnd());
    const nonEmpty = lines.filter(l => l.trim().length > 0);
    if (nonEmpty.length === 0) return '';

    const first = nonEmpty[0].trim();
    if (/^#{2,3}\s+/.test(first)) {
        const title = first.replace(/^#{2,3}\s+/, '').trim();
        const rest = nonEmpty.slice(1).join('\n').trim();
        return `<h3>${escapeHtml(title)}</h3>` + (rest ? renderTextBlock(rest) : '');
    }
    if (/^[^:]{3,80}:\s*$/.test(first) && nonEmpty.length > 1) {
        const title = first.replace(/:\s*$/, '');
        const rest = nonEmpty.slice(1).join('\n').trim();
        return `<h3>${escapeHtml(title)}</h3>` + (rest ? renderTextBlock(rest) : '');
    }

    const isUl = nonEmpty.every(l => /^(-|\u2022)\s+/.test(l.trim()));
    if (isUl) {
        const items = nonEmpty.map(l => l.trim().replace(/^(-|\u2022)\s+/, '')).filter(Boolean);
        return `<ul>${items.map(it => `<li>${escapeInline(it)}</li>`).join('')}</ul>`;
    }

    const isOl = nonEmpty.every(l => /^\d+(\)|\.)\s+/.test(l.trim()));
    if (isOl) {
        const items = nonEmpty.map(l => l.trim().replace(/^\d+(\)|\.)\s+/, '')).filter(Boolean);
        return `<ol>${items.map(it => `<li>${escapeInline(it)}</li>`).join('')}</ol>`;
    }

    return `<p>${escapeInline(nonEmpty.join('\n')).replace(/\n/g, '<br>')}</p>`;
}

function escapeInline(text) {
    const safe = escapeHtml(text);
    return safe.replace(/`([^`]+)`/g, (_, c) => `<code>${escapeHtml(c)}</code>`);
}

function updateAuthUI() {
    try {
        if (typeof isLoggedIn === 'function' && isLoggedIn()) {
            const u = (typeof getCurrentUser === 'function') ? getCurrentUser() : {};
            const navAuth = document.getElementById('navAuth');
            if (navAuth) {
                navAuth.textContent = u.fullName || 'Профиль';
                navAuth.href = 'profile.html';
            }
        }
    } catch (_) {
        // ignore
    }
}

