document.addEventListener('DOMContentLoaded', () => {
    const badge = document.getElementById('friendRequestsBadge');
    const iconWrapper = document.getElementById('friendRequestsIcon');
    const requestsLink = document.getElementById('friendRequestsLink');

    if (!badge) {
        return;
    }

    if (!isLoggedIn()) {
        if (iconWrapper) iconWrapper.style.display = 'none';
        if (requestsLink) badge.style.display = 'none';
        return;
    }

    const userId = localStorage.getItem('userId');
    if (!userId) {
        if (iconWrapper) iconWrapper.style.display = 'none';
        if (requestsLink) badge.style.display = 'none';
        return;
    }

    const updateBadge = async () => {
        try {
            const res = await api.get(`/api/friends/requests/incoming/${userId}/count`);
            const count = res && typeof res.count === 'number' ? res.count : 0;
            if (count > 0) {
                badge.textContent = count > 99 ? '99+' : String(count);
                badge.style.display = 'inline-flex';
            } else {
                badge.style.display = 'none';
            }
        } catch (e) {
            badge.style.display = 'none';
        }
    };

    updateBadge();
    setInterval(updateBadge, 30000);
});

