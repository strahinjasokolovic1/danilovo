import { NavLink, useNavigate } from 'react-router-dom';
import { useAuth } from '../context/AuthContext';
import Icon from './ui/Icon';

// stavke admin navigacije
const STAVKE = [
  { to: '/admin/statistika', ikona: 'bar_chart', tekst: 'Statistika' },
  { to: '/admin/termini', ikona: 'calendar_today', tekst: 'Termini' },
  { to: '/admin/cenovnik', ikona: 'payments', tekst: 'Cenovnik' },
  { to: '/admin/prijave', ikona: 'groups', tekst: 'Prijave' },
  { to: '/admin/spisak', ikona: 'checklist', tekst: 'Spisak po terminu' },
];

// bočna navigacija admin panela; `onNavigate` zatvara mobilni drawer po kliku
export default function Sidebar({ onNavigate }) {
  const { korisnik, logout } = useAuth();
  const navigate = useNavigate();

  const odjaviSe = () => {
    logout();
    navigate('/login');
  };

  const linkKlasa = ({ isActive }) =>
    `px-sm py-sm rounded-lg flex items-center gap-sm font-label-md text-label-md transition-colors ${
      isActive
        ? 'bg-secondary-container text-on-secondary-container'
        : 'text-on-surface-variant hover:bg-surface-container-high'
    }`;

  return (
    <aside className="bg-surface-container-low border-r border-outline-variant h-full w-64 flex flex-col py-md px-sm shrink-0">
      {/* Zaglavlje */}
      <div className="mb-lg px-sm">
        <div className="flex items-center gap-sm mb-md">
          <div className="w-10 h-10 rounded-[9999px] bg-primary-container text-on-primary flex items-center justify-center font-headline-md font-bold shrink-0">
            {korisnik?.ime?.[0] ?? 'A'}
          </div>
          <div className="min-w-0">
            <h2 className="text-headline-md font-headline-md font-bold text-primary leading-tight truncate">
              Admin Panel
            </h2>
            <p className="font-caption text-caption text-on-surface-variant truncate">
              Upravljanje ispitima
            </p>
          </div>
        </div>
        <NavLink
          to="/admin/termini"
          onClick={onNavigate}
          className="w-full bg-primary-container text-on-primary font-label-md text-label-md py-sm px-md rounded-lg hover:opacity-90 transition-opacity shadow-sm flex items-center justify-center gap-base"
        >
          <Icon name="add" />
          Novi termin
        </NavLink>
      </div>

      {/* Navigacija */}
      <nav className="flex-1 flex flex-col gap-xs">
        {STAVKE.map((stavka) => (
          <NavLink key={stavka.to} to={stavka.to} onClick={onNavigate} className={linkKlasa}>
            <Icon name={stavka.ikona} />
            {stavka.tekst}
          </NavLink>
        ))}
      </nav>

      {/* Podnožje */}
      <div className="mt-auto pt-md border-t border-outline-variant">
        <button
          onClick={odjaviSe}
          className="w-full text-on-surface-variant hover:bg-surface-container-high px-sm py-sm rounded-lg flex items-center gap-sm font-label-md text-label-md transition-colors"
        >
          <Icon name="logout" />
          Odjavi se
        </button>
      </div>
    </aside>
  );
}
