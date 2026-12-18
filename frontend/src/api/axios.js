import axios from 'axios';

export const TOKEN_KEY = 'sq_token';

const api = axios.create({
  baseURL: import.meta.env.VITE_API_URL || 'http://localhost:8080/api',
  headers: { 'Content-Type': 'application/json' },
});

// Attach the JWT to every request.
api.interceptors.request.use((config) => {
  const token = localStorage.getItem(TOKEN_KEY);
  if (token) config.headers.Authorization = `Bearer ${token}`;
  return config;
});

// An expired or invalid token sends the user back to the login page.
api.interceptors.response.use(
  (response) => response,
  (error) => {
    const url = error.config?.url || '';
    if (error.response?.status === 401 && !url.includes('/auth/')) {
      localStorage.removeItem(TOKEN_KEY);
      localStorage.removeItem('sq_user');
      if (window.location.pathname !== '/login') window.location.href = '/login';
    }
    return Promise.reject(error);
  }
);

/** Turns an Axios error into a readable message, including field validation errors. */
export function errorMessage(error) {
  const data = error.response?.data;
  if (data?.fieldErrors) {
    return Object.values(data.fieldErrors).join('. ');
  }
  if (data?.message) return data.message;
  if (error.code === 'ERR_NETWORK') return 'Cannot reach the server. Is the backend running on port 8080?';
  return error.message || 'Something went wrong';
}

export default api;
