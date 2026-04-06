/**
 * API клиент для IT BOOK - информационного сайта по программированию
 */
const API_BASE = window.location.origin;

const api = {
    async request(url, options = {}) {
        const headers = {
            'Content-Type': 'application/json',
            ...options.headers
        };
        const token = localStorage.getItem('token');
        if (token) headers['Authorization'] = `Bearer ${token}`;
        const res = await fetch(API_BASE + url, { ...options, headers });
        const text = await res.text();
        let data;
        try { data = text ? JSON.parse(text) : null; } catch { data = text; }
        if (!res.ok) throw { status: res.status, data };
        return data;
    },
    get(url) { return this.request(url, { method: 'GET' }); },
    post(url, body) { return this.request(url, { method: 'POST', body: JSON.stringify(body) }); },
    put(url, body) { return this.request(url, { method: 'PUT', body: JSON.stringify(body) }); },
    delete(url) { return this.request(url, { method: 'DELETE' }); },

    auth: {
        async login(email, password) {
            return api.post('/api/auth/login', { email, password });
        },
        async register(email, password, fullName, phoneNumber) {
            return api.post('/api/auth/register', { email, password, fullName, phoneNumber });
        }
    },
    courses: {
        getAll() { return api.get('/api/courses'); },
        getById(id) { return api.get(`/api/courses/${id}`); },
        getByCategory(cat) { return api.get(`/api/courses/category/${encodeURIComponent(cat)}`); }
    },
    articles: {
        getAll() { return api.get('/api/articles'); },
        getApproved() { return api.get('/api/articles/approved'); },
        getByCategory(cat) { return api.get(`/api/articles/category/${encodeURIComponent(cat)}`); },
        getByAuthor(authorId) { return api.get(`/api/articles/author/${authorId}`); },
        create(article) { return api.post('/api/articles', article); },
        update(id, article) { return api.put(`/api/articles/${id}`, article); },
        delete(id) { return api.delete(`/api/articles/${id}`); }
    },
    playground: {
        getLanguages() { return api.get('/api/code-playground/languages'); },
        execute(language, code) { return api.post('/api/code-playground/execute', { language, code }); }
    }
};

function isLoggedIn() {
    return !!localStorage.getItem('token');
}
function getCurrentUser() {
    try {
        return JSON.parse(localStorage.getItem('user') || '{}');
    } catch { return {}; }
}
function setAuth(data) {
    if (data.token) localStorage.setItem('token', data.token);
    if (data.userId) localStorage.setItem('userId', data.userId);
    localStorage.setItem('user', JSON.stringify({
        userId: data.userId, email: data.email, fullName: data.fullName, role: data.role
    }));
}
function logout() {
    localStorage.removeItem('token');
    localStorage.removeItem('userId');
    localStorage.removeItem('user');
}
