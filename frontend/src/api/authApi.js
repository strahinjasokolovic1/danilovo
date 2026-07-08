import api from './axios';

// POST /api/auth/register - body: {ime, prezime, email, username, password}
export async function registruj(podaci) {
  const response = await api.post('/auth/register', podaci);
  return response.data;
}

// POST /api/auth/login - vraca {token, idKorisnik, ime, prezime, username, uloga}
export async function login(kredencijali) {
  const response = await api.post('/auth/login', kredencijali);
  return response.data;
}
