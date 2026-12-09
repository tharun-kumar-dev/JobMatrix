import axios from 'axios';

// Support both REACT_APP_API_URL and default to localhost:8083 (matching backend port)
const API_BASE_URL = process.env.REACT_APP_API_URL || 'http://localhost:8083/api';

const api = axios.create({
  baseURL: API_BASE_URL,
  headers: {
    'Content-Type': 'application/json'
  }
});

api.interceptors.request.use(
  (config) => {
    try {
      const user = JSON.parse(localStorage.getItem('user'));
      if (user && user.token) {
        config.headers['Authorization'] = 'Bearer ' + user.token;
      }
    } catch (e) {
      // Invalid JSON in localStorage, clear it
      localStorage.removeItem('user');
    }
    return config;
  },
  (error) => {
    return Promise.reject(error);
  }
);

// Response interceptor for better error handling
api.interceptors.response.use(
  (response) => response,
  (error) => {
    // Handle 401 Unauthorized - token expired or invalid
    if (error.response?.status === 401) {
      localStorage.removeItem('user');
      // Only redirect if not already on login page
      if (window.location.pathname !== '/login') {
        window.location.href = '/login';
      }
    }
    // Handle 403 Forbidden - access denied
    if (error.response?.status === 403) {
      console.error('Access forbidden - insufficient permissions');
    }
    // Handle 500 Server Error
    if (error.response?.status === 500) {
      console.error('Server error - please try again later');
    }
    // Handle network errors (backend unavailable)
    if (!error.response) {
      console.error('Network error - backend server may be unavailable');
    }
    return Promise.reject(error);
  }
);

export default api;