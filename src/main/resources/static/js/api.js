const BASE_URL = '/api';

async function fetchWithAuth(endpoint, options = {}) {
    const token = localStorage.getItem('jwt_token');

    const headers = {
        'Content-Type': 'application/json',
        ...options.headers
    };

    if (token) {
        headers['Authorization'] = `Bearer ${token}`;
    }

    const config = {
        ...options,
        headers
    };

    try {
        const response = await fetch(`${BASE_URL}${endpoint}`, config);

        if (response.status === 401) {
            localStorage.removeItem('jwt_token');
            window.location.href = 'index.html';
            return null;
        }

        return response;
    } catch (error) {
        throw error;
    }
}