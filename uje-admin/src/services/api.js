import axios from 'axios';

// Create axios instance with base configuration
const baseURL = import.meta.env.VITE_API_BASE_URL || '/api/v1';

const api = axios.create({
    baseURL,
    headers: {
        'Content-Type': 'application/json',
        'Accept': 'application/json',
    },
});

// Flag to prevent multiple redirects
let isRedirecting = false;

// Request interceptor to add auth token
api.interceptors.request.use(
    (config) => {
        const token = localStorage.getItem('admin_token');
        if (token) {
            config.headers.Authorization = `Bearer ${token}`;
        }
        return config;
    },
    (error) => Promise.reject(error)
);

// Response interceptor to handle auth errors
api.interceptors.response.use(
    (response) => response,
    (error) => {
        // Only redirect on 401 if we're not already redirecting and not on auth check
        if (error.response?.status === 401 && !isRedirecting) {
            // Don't auto-redirect for the /users/me call - let AuthContext handle it
            const isAuthCheck = error.config?.url?.includes('/users/me');
            if (!isAuthCheck) {
                isRedirecting = true;
                localStorage.removeItem('admin_token');
                window.location.href = '/login';
            }
        }
        return Promise.reject(error);
    }
);

export default api;

// Auth API
export const authApi = {
    login: (email, password) => api.post('/auth/login', { email, password }),
    logout: () => api.post('/auth/logout'),
    me: () => api.get('/users/me'),
    forgotPassword: (email) => api.post('/auth/forgot-password', { email }),
    resetPassword: (token, email, password, password_confirmation) =>
        api.post('/auth/reset-password', { token, email, password, password_confirmation }),
};

// Admin Dashboard API
export const dashboardApi = {
    getStats: (days = 30) => api.get('/admin/stats', { params: { days } }),
    getRevenueReport: (period, days) => api.get('/admin/reports/revenue', { params: { period, days } }),
};

// Admin Users API
export const usersApi = {
    getAll: (params = {}) => api.get('/admin/users', { params }),
    getById: (id) => api.get(`/admin/users/${id}`),
    create: (data) => api.post('/admin/users', data),
    update: (id, data) => api.put(`/admin/users/${id}`, data),
    delete: (id) => api.delete(`/admin/users/${id}`),
    toggleBan: (id, reason) => api.post(`/admin/users/${id}/ban`, { reason }),
    adjustBalance: (id, data) => api.post(`/admin/users/${id}/adjust-balance`, data),
    bulkBan: (userIds, reason) => api.post('/admin/users/bulk-ban', { user_ids: userIds, reason }),
    export: () => api.get('/admin/users/export'),
};

// Admin Books API
export const booksApi = {
    getAll: (params = {}) => api.get('/admin/books', { params }),
    getById: (id) => api.get(`/admin/books/${id}`),
    create: (data) => api.post('/admin/books', data),
    update: (id, data) => api.put(`/admin/books/${id}`, data),
    delete: (id) => api.delete(`/admin/books/${id}`),
    toggleFeatured: (id) => api.post(`/admin/books/${id}/toggle-featured`),
    toggleTrending: (id) => api.post(`/admin/books/${id}/toggle-trending`),
    getGenres: () => api.get('/admin/books/genres'),
};

// Admin Chapters API
export const chaptersApi = {
    getAll: (bookId) => api.get(`/admin/books/${bookId}/chapters`),
    getById: (bookId, chapterId) => api.get(`/admin/books/${bookId}/chapters/${chapterId}`),
    create: (bookId, data) => api.post(`/admin/books/${bookId}/chapters`, data),
    update: (bookId, chapterId, data) => api.put(`/admin/books/${bookId}/chapters/${chapterId}`, data),
    delete: (bookId, chapterId) => api.delete(`/admin/books/${bookId}/chapters/${chapterId}`),
    reorder: (bookId, chapterIds) => api.post(`/admin/books/${bookId}/chapters/reorder`, { chapter_ids: chapterIds }),
    toggleLock: (bookId, chapterId) => api.post(`/admin/books/${bookId}/chapters/${chapterId}/toggle-lock`),
    updatePrice: (bookId, chapterId, price) => api.put(`/admin/books/${bookId}/chapters/${chapterId}/price`, { coin_price: price }),
};

// Admin Quests API
export const questsApi = {
    getAll: (params = {}) => api.get('/admin/quests', { params }),
    getById: (id) => api.get(`/admin/quests/${id}`),
    create: (data) => api.post('/admin/quests', data),
    update: (id, data) => api.put(`/admin/quests/${id}`, data),
    delete: (id) => api.delete(`/admin/quests/${id}`),
    toggleActive: (id) => api.post(`/admin/quests/${id}/toggle-active`),
    duplicate: (id) => api.post(`/admin/quests/${id}/duplicate`),
    getStats: () => api.get('/admin/quests/stats'),
};

// Admin Achievements API
export const achievementsApi = {
    getAll: (params = {}) => api.get('/admin/achievements', { params }),
    getById: (id) => api.get(`/admin/achievements/${id}`),
    create: (data) => api.post('/admin/achievements', data),
    update: (id, data) => api.put(`/admin/achievements/${id}`, data),
    delete: (id) => api.delete(`/admin/achievements/${id}`),
    getTypes: () => api.get('/admin/achievements/types'),
    getIcons: () => api.get('/admin/achievements/icons'),
};

// Admin Coin Packages API
export const coinPackagesApi = {
    getAll: (params = {}) => api.get('/admin/coin-packages', { params }),
    getById: (id) => api.get(`/admin/coin-packages/${id}`),
    create: (data) => api.post('/admin/coin-packages', data),
    update: (id, data) => api.put(`/admin/coin-packages/${id}`, data),
    delete: (id) => api.delete(`/admin/coin-packages/${id}`),
    togglePopular: (id) => api.post(`/admin/coin-packages/${id}/toggle-popular`),
};

// Quota Packages API removed - quota system no longer used

// Admin Rewards API
export const rewardsApi = {
    getAll: (params = {}) => api.get('/admin/rewards', { params }),
    getById: (id) => api.get(`/admin/rewards/${id}`),
    create: (data) => api.post('/admin/rewards', data),
    update: (id, data) => api.put(`/admin/rewards/${id}`, data),
    delete: (id) => api.delete(`/admin/rewards/${id}`),
    updateStock: (id, stock) => api.put(`/admin/rewards/${id}/stock`, { stock }),
    getTypes: () => api.get('/admin/rewards/types'),
    getLowStock: () => api.get('/admin/rewards/low-stock'),
};

// Admin Queues API
export const queuesApi = {
    getAll: (params = {}) => api.get('/admin/queues', { params }),
    getByBook: (bookId) => api.get(`/admin/queues/book/${bookId}`),
    bump: (queueId) => api.post(`/admin/queues/${queueId}/bump`),
    remove: (queueId) => api.delete(`/admin/queues/${queueId}`),
    clearBook: (bookId) => api.delete(`/admin/queues/book/${bookId}/clear`),
    getStats: () => api.get('/admin/queues/stats'),
};

// Admin Transactions API
export const transactionsApi = {
    getAll: (params = {}) => api.get('/admin/transactions', { params }),
    getById: (id) => api.get(`/admin/transactions/${id}`),
    getStats: (days) => api.get('/admin/transactions/stats', { params: { days } }),
    getTypes: () => api.get('/admin/transactions/types'),
    export: (params = {}) => api.get('/admin/transactions/export', { params }),
};

// Admin Content Moderation API
export const moderationApi = {
    getQueue: (params = {}) => api.get('/admin/moderation/queue', { params }),
    getStats: () => api.get('/admin/moderation/stats'),
    getById: (id) => api.get(`/admin/moderation/${id}`),
    approve: (id, ratingId = null) => api.post(`/admin/moderation/${id}/approve`, { rating_id: ratingId }),
    reject: (id, reason) => api.post(`/admin/moderation/${id}/reject`, { reason }),
    getCategories: () => api.get('/admin/moderation/categories'),
    getRatings: () => api.get('/admin/moderation/ratings'),
    getReports: (params = {}) => api.get('/admin/moderation/reports', { params }),
    resolveReport: (id, action, note, takeAction = false) =>
        api.post(`/admin/reports/${id}/resolve`, { action, note, take_action: takeAction }),
};

// Admin Notifications API
export const notificationsApi = {
    getAll: (params = {}) => api.get('/admin/notifications', { params }),
    getUnreadCount: () => api.get('/admin/notifications/unread-count'),
    markAllRead: () => api.post('/admin/notifications/mark-all-read'),
    markRead: (id) => api.post(`/admin/notifications/${id}/read`),
    clearAll: () => api.delete('/admin/notifications/clear-all'),
    delete: (id) => api.delete(`/admin/notifications/${id}`),
};
