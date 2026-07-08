import axios from 'axios';

const api = axios.create({
  baseURL: 'http://localhost:8080/api',
});

// svaki zahtev nosi JWT ako je korisnik ulogovan
api.interceptors.request.use((config) => {
  const token = localStorage.getItem('token');
  if (token) {
    config.headers.Authorization = `Bearer ${token}`;
  }
  return config;
});

// istekao/nevazeci token -> ocisti nalog i vrati na login;
// 401 sa samog logina se ne presrece da bi forma prikazala poruku
api.interceptors.response.use(
  (response) => response,
  (greska) => {
    const url = greska.config?.url ?? '';
    const imaToken = Boolean(localStorage.getItem('token'));
    if (greska.response?.status === 401 && imaToken && !url.startsWith('/auth')) {
      localStorage.removeItem('token');
      localStorage.removeItem('korisnik');
      window.location.href = '/login';
    }
    return Promise.reject(greska);
  },
);

export default api;
