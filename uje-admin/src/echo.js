import Echo from 'laravel-echo';
import Pusher from 'pusher-js';

window.Pusher = Pusher;

const apiBaseUrl = import.meta.env.VITE_API_BASE_URL || 'http://localhost:8000/api/v1';
const backendBaseUrl = apiBaseUrl.replace(/\/api\/v1\/?$/, '');
const pusherKey = import.meta.env.VITE_PUSHER_APP_KEY;
const pusherCluster = import.meta.env.VITE_PUSHER_APP_CLUSTER;

const echo = new Echo({
    broadcaster: 'pusher',
    key: pusherKey,
    cluster: pusherCluster,
    forceTLS: true,
    authEndpoint: `${backendBaseUrl}/broadcasting/auth`,
    auth: {
        headers: {
            Authorization: `Bearer ${localStorage.getItem('admin_token') || ''}`,
        },
    },
    // If using Reverb or specific host:
    // wsHost: window.location.hostname,
    // wsPort: 6001,
    // wssPort: 6001,
    // disableStats: true,
    // enabledTransports: ['ws', 'wss'],
});

export default echo;
