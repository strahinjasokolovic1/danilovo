# Frontend — Prijava za probni prijemni ispit (NJT seminarski)

React (Vite + JavaScript), `react-router-dom`, `axios`, Bootstrap CSS.
Bez TypeScript-a, bez Redux-a — stanje autentifikacije drži `AuthContext` (localStorage).

## Pokretanje

Preduslov: backend na `http://localhost:8080` (v. `../backend/README.md`).

```
npm install
npm run dev
```

Aplikacija: `http://localhost:5173` (port je fiksiran — backend CORS dozvoljava samo njega).

Demo nalozi: `strahinja` / `admin123` (administrator), `danilo` / `danilo123` (kandidat).

## Struktura

```
src/
├── api/          axios instanca (JWT interceptor) + po jedan modul po kontroleru
├── context/      AuthContext — token + korisnik u localStorage, login/logout
├── components/   Navbar (menija po ulozi), ProtectedRoute, Poruka, TerminCard, PrijavaTable
├── pages/        javne: Termini, Login, Registracija
│                 kandidat: NovaPrijava (izbor termina + živa cena), MojePrijave (otkazivanje)
│                 admin: AdminTermini (CRUD), AdminCenovnik, AdminPrijave (pretraga +
│                        paginacija + evidentiranje uplate), SpisakPoTerminu
└── utils/        formatiranje datuma/cene, labele enuma, izvlačenje poruke greške
```

Rute su čuvane kroz `ProtectedRoute` (redirect na `/login`, odnosno na `/` za pogrešnu ulogu);
greške backenda (`GreskaDTO.poruka`) se prikazuju inline kroz `Poruka` komponentu.
