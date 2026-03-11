if (!isLoggedIn()) {
    window.location.href = 'login.html';
}

document.addEventListener('DOMContentLoaded', () => {
    const userId = localStorage.getItem('userId');
    const friendsListEl = document.getElementById('friendsList');
    const friendsEmptyEl = document.getElementById('friendsEmpty');
    const friendsCountEl = document.getElementById('friendsCount');
    const searchInput = document.getElementById('searchInput');

    const logoutBtn = document.getElementById('logoutBtn');
    if (logoutBtn) {
        logoutBtn.addEventListener('click', (e) => {
            e.preventDefault();
            logout();
            window.location.href = 'index.html';
        });
    }

    let friends = [];

    const renderFriends = () => {
        const term = (searchInput.value || '').toLowerCase();
        friendsListEl.innerHTML = '';

        const filtered = friends.filter(f => {
            const name = (f.fullName || '').toLowerCase();
            const email = (f.email || '').toLowerCase();
            return !term || name.includes(term) || email.includes(term);
        });

        friendsCountEl.textContent = String(friends.length);

        if (filtered.length === 0) {
            friendsEmptyEl.style.display = 'block';
            return;
        } else {
            friendsEmptyEl.style.display = 'none';
        }

        filtered.forEach(friend => {
            const card = document.createElement('div');
            card.className = 'friend-card fade-in';

            const avatar = document.createElement('div');
            avatar.className = 'friend-avatar';
            const initials = (friend.fullName || friend.email || '?')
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
            nameEl.textContent = friend.fullName || 'Пользователь';

            const emailEl = document.createElement('div');
            emailEl.className = 'friend-email';
            emailEl.textContent = friend.email || '';

            info.appendChild(nameEl);
            info.appendChild(emailEl);

            const actions = document.createElement('div');
            actions.className = 'friend-actions';

            const messageBtn = document.createElement('a');
            messageBtn.className = 'btn btn-outline';
            messageBtn.textContent = 'Написать';
            if (friend.email) {
                messageBtn.href = `mailto:${friend.email}`;
            } else {
                messageBtn.href = '#';
            }

            const removeBtn = document.createElement('button');
            removeBtn.className = 'btn btn-danger';
            removeBtn.textContent = 'Удалить';
            removeBtn.addEventListener('click', async () => {
                if (!confirm(`Удалить ${friend.fullName || 'пользователя'} из друзей?`)) return;
                try {
                    await api.delete(`/api/friends/${userId}/${friend.id}`);
                    friends = friends.filter(f => f.id !== friend.id);
                    renderFriends();
                } catch (e) {
                    alert('Не удалось удалить из друзей');
                }
            });

            actions.appendChild(messageBtn);
            actions.appendChild(removeBtn);

            card.appendChild(avatar);
            card.appendChild(info);
            card.appendChild(actions);

            friendsListEl.appendChild(card);
        });
    };

    const loadFriends = async () => {
        try {
            const data = await api.get(`/api/friends/${userId}`);
            friends = Array.isArray(data) ? data : [];
            renderFriends();
        } catch (e) {
            friends = [];
            renderFriends();
        }
    };

    if (searchInput) {
        searchInput.addEventListener('input', () => {
            renderFriends();
        });
    }

    loadFriends();
});

