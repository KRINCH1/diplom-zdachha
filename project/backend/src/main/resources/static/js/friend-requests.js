if (!isLoggedIn()) {
    window.location.href = 'login.html';
}

document.addEventListener('DOMContentLoaded', () => {
    const userId = localStorage.getItem('userId');

    const incomingListEl = document.getElementById('incomingList');
    const outgoingListEl = document.getElementById('outgoingList');
    const incomingEmptyEl = document.getElementById('incomingEmpty');
    const outgoingEmptyEl = document.getElementById('outgoingEmpty');
    const incomingCountEl = document.getElementById('incomingCount');

    const tabs = document.querySelectorAll('.tab');
    const incomingSection = document.getElementById('incomingSection');
    const outgoingSection = document.getElementById('outgoingSection');

    const logoutBtn = document.getElementById('logoutBtn');
    if (logoutBtn) {
        logoutBtn.addEventListener('click', (e) => {
            e.preventDefault();
            logout();
            window.location.href = 'index.html';
        });
    }

    let incoming = [];
    let outgoing = [];

    tabs.forEach(tab => {
        tab.addEventListener('click', () => {
            tabs.forEach(t => t.classList.remove('active'));
            tab.classList.add('active');
            const target = tab.getAttribute('data-tab');
            if (target === 'incoming') {
                incomingSection.style.display = '';
                outgoingSection.style.display = 'none';
            } else {
                outgoingSection.style.display = '';
                incomingSection.style.display = 'none';
            }
        });
    });

    const renderIncoming = () => {
        incomingListEl.innerHTML = '';

        if (!incoming.length) {
            incomingEmptyEl.style.display = 'block';
            incomingCountEl.style.display = 'none';
        } else {
            incomingEmptyEl.style.display = 'none';
            incomingCountEl.style.display = 'inline-flex';
            incomingCountEl.textContent = String(incoming.length);
        }

        incoming.forEach(req => {
            const sender = req.sender || {};

            const card = document.createElement('div');
            card.className = 'friend-card fade-in';

            const avatar = document.createElement('div');
            avatar.className = 'friend-avatar';
            const initials = (sender.fullName || sender.email || '?')
                .split(' ')
                .map(s => s[0])
                .join('')
                .toUpperCase()
                .slice(0, 2);
            avatar.textContent = initials || '?';

            const info = document.createElement('div');
            info.className = 'friend-info';

            const nameEl = document.createElement('div');
            nameEl.className = 'friend-name';
            nameEl.textContent = sender.fullName || 'Пользователь';

            const emailEl = document.createElement('div');
            emailEl.className = 'friend-email';
            emailEl.textContent = sender.email || '';

            info.appendChild(nameEl);
            info.appendChild(emailEl);

            const actions = document.createElement('div');
            actions.className = 'friend-actions';

            const acceptBtn = document.createElement('button');
            acceptBtn.className = 'btn btn-outline';
            acceptBtn.textContent = 'Принять';
            acceptBtn.addEventListener('click', async () => {
                try {
                    await api.post(`/api/friends/requests/${req.id}/accept?userId=${userId}`);
                    incoming = incoming.filter(r => r.id !== req.id);
                    renderIncoming();
                } catch (e) {
                    alert('Не удалось принять заявку');
                }
            });

            const rejectBtn = document.createElement('button');
            rejectBtn.className = 'btn btn-danger';
            rejectBtn.textContent = 'Отклонить';
            rejectBtn.addEventListener('click', async () => {
                try {
                    await api.post(`/api/friends/requests/${req.id}/reject?userId=${userId}`);
                    incoming = incoming.filter(r => r.id !== req.id);
                    renderIncoming();
                } catch (e) {
                    alert('Не удалось отклонить заявку');
                }
            });

            actions.appendChild(acceptBtn);
            actions.appendChild(rejectBtn);

            card.appendChild(avatar);
            card.appendChild(info);
            card.appendChild(actions);

            incomingListEl.appendChild(card);
        });
    };

    const renderOutgoing = () => {
        outgoingListEl.innerHTML = '';

        if (!outgoing.length) {
            outgoingEmptyEl.style.display = 'block';
        } else {
            outgoingEmptyEl.style.display = 'none';
        }

        outgoing.forEach(req => {
            const receiver = req.receiver || {};

            const card = document.createElement('div');
            card.className = 'friend-card fade-in';

            const avatar = document.createElement('div');
            avatar.className = 'friend-avatar';
            const initials = (receiver.fullName || receiver.email || '?')
                .split(' ')
                .map(s => s[0])
                .join('')
                .toUpperCase()
                .slice(0, 2);
            avatar.textContent = initials || '?';

            const info = document.createElement('div');
            info.className = 'friend-info';

            const nameEl = document.createElement('div');
            nameEl.className = 'friend-name';
            nameEl.textContent = receiver.fullName || 'Пользователь';

            const emailEl = document.createElement('div');
            emailEl.className = 'friend-email';
            emailEl.textContent = receiver.email || '';

            info.appendChild(nameEl);
            info.appendChild(emailEl);

            const actions = document.createElement('div');
            actions.className = 'friend-actions';

            const cancelBtn = document.createElement('button');
            cancelBtn.className = 'btn btn-danger';
            cancelBtn.textContent = 'Отменить';
            cancelBtn.addEventListener('click', async () => {
                try {
                    await api.delete(`/api/friends/requests/${req.id}?userId=${userId}`);
                    outgoing = outgoing.filter(r => r.id !== req.id);
                    renderOutgoing();
                } catch (e) {
                    alert('Не удалось отменить заявку');
                }
            });

            actions.appendChild(cancelBtn);

            card.appendChild(avatar);
            card.appendChild(info);
            card.appendChild(actions);

            outgoingListEl.appendChild(card);
        });
    };

    const loadRequests = async () => {
        try {
            const [incomingData, outgoingData] = await Promise.all([
                api.get(`/api/friends/requests/incoming/${userId}`),
                api.get(`/api/friends/requests/outgoing/${userId}`)
            ]);
            incoming = Array.isArray(incomingData) ? incomingData : [];
            outgoing = Array.isArray(outgoingData) ? outgoingData : [];
        } catch (e) {
            incoming = [];
            outgoing = [];
        }
        renderIncoming();
        renderOutgoing();
    };

    loadRequests();
});

