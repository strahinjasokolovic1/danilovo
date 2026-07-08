import { createContext, useContext, useState } from 'react';

// globalno stanje autentifikacije: token zivi u localStorage (cita ga axios
// interceptor), a podaci o korisniku i ovde da bi UI reagovao na login/logout
const AuthContext = createContext(null);

function ucitajKorisnika() {
  try {
    const sacuvan = localStorage.getItem('korisnik');
    return sacuvan ? JSON.parse(sacuvan) : null;
  } catch {
    // ostecen zapis u localStorage - tretiraj kao da korisnik nije ulogovan
    localStorage.removeItem('korisnik');
    localStorage.removeItem('token');
    return null;
  }
}

export function AuthProvider({ children }) {
  const [korisnik, setKorisnik] = useState(ucitajKorisnika);

  // odgovor je LoginResponseDTO: {token, idKorisnik, ime, prezime, username, uloga}
  const login = (odgovor) => {
    const { token, ...podaci } = odgovor;
    localStorage.setItem('token', token);
    localStorage.setItem('korisnik', JSON.stringify(podaci));
    setKorisnik(podaci);
  };

  const logout = () => {
    localStorage.removeItem('token');
    localStorage.removeItem('korisnik');
    setKorisnik(null);
  };

  const vrednost = {
    korisnik,
    login,
    logout,
    jeAdmin: korisnik?.uloga === 'ADMINISTRATOR',
    jeKandidat: korisnik?.uloga === 'KANDIDAT',
  };

  return <AuthContext.Provider value={vrednost}>{children}</AuthContext.Provider>;
}

export function useAuth() {
  return useContext(AuthContext);
}
