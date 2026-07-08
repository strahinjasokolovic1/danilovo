import { useState } from 'react';
import { NavLink, Link, useNavigate } from 'react-router-dom';
import { useAuth } from '../context/AuthContext';
import Icon from './ui/Icon';
import Button from './ui/Button';

// gornja navigacija (gost / kandidat) — mobilni meni na React state, bez Bootstrap JS
export default function Navbar() {
  const { korisnik, jeKandidat, logout } = useAuth();
  const navigate = useNavigate();
  const [otvoren, setOtvoren] = useState(false);

  const odjaviSe = () => {
    logout();
    setOtvoren(false);
    navigate('/login');
  };

  // stil linka: aktivna stavka dobija donju navy liniju
  const linkKlasa = ({ isActive }) =>
    `font-label-md text-label-md h-16 hidden md:flex items-center border-b-2 transition-colors ${
      isActive
        ? 'text-primary border-primary font-bold'
        : 'text-secondary border-transparent hover:text-primary'
    }`;

  const mobLinkKlasa = ({ isActive }) =>
    `block px-gutter py-sm font-label-md text-label-md ${
      isActive ? 'text-primary bg-secondary-container' : 'text-secondary hover:bg-surface-container-low'
    }`;

  const linkovi = (klasa, naZatvori) => (
    <>
      <NavLink to="/" end className={klasa} onClick={naZatvori}>
        Početna
      </NavLink>
      {jeKandidat && (
        <>
          <NavLink to="/nova-prijava" className={klasa} onClick={naZatvori}>
            Nova prijava
          </NavLink>
          <NavLink to="/moje-prijave" className={klasa} onClick={naZatvori}>
            Moje prijave
          </NavLink>
        </>
      )}
    </>
  );

  return (
    <nav className="bg-surface-container-lowest border-b border-outline-variant w-full sticky top-0 z-50">
      <div className="flex justify-between items-center w-full px-gutter max-w-container-max mx-auto h-16">
        <div className="flex items-center gap-lg">
          <Link
            to="/"
            className="text-headline-md font-headline-md font-bold text-primary tracking-tight"
          >
            FON
          </Link>
          <div className="hidden md:flex gap-md items-center">{linkovi(linkKlasa)}</div>
        </div>

        <div className="flex items-center gap-sm">
          {korisnik ? (
            <>
              <span className="hidden sm:inline font-body-md text-body-md text-on-surface-variant">
                {korisnik.ime} {korisnik.prezime}
              </span>
              <Button variant="outline" size="sm" icon="logout" onClick={odjaviSe}>
                Odjava
              </Button>
            </>
          ) : (
            <>
              <NavLink
                to="/login"
                className="hidden md:inline font-label-md text-label-md text-secondary hover:text-primary transition-colors"
              >
                Prijava
              </NavLink>
              <Button variant="primary" size="sm" onClick={() => navigate('/registracija')}>
                Registruj se
              </Button>
            </>
          )}
          <button
            className="md:hidden text-primary p-xs rounded-full hover:bg-surface-container-low transition-colors"
            aria-label="Meni"
            onClick={() => setOtvoren((v) => !v)}
          >
            <Icon name={otvoren ? 'close' : 'menu'} />
          </button>
        </div>
      </div>

      {/* mobilni meni */}
      {otvoren && (
        <div className="md:hidden border-t border-outline-variant bg-surface-container-lowest py-sm">
          {linkovi(mobLinkKlasa, () => setOtvoren(false))}
          {!korisnik && (
            <NavLink
              to="/login"
              className={mobLinkKlasa}
              onClick={() => setOtvoren(false)}
            >
              Prijava
            </NavLink>
          )}
        </div>
      )}
    </nav>
  );
}
