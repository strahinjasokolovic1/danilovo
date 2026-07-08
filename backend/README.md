# Backend — Prijava za probni prijemni ispit (NJT seminarski)

Spring Boot 3.5 / Java 17 / Maven / MySQL. Arhitektura kombinuje Vezbe:
**1. kolokvijum** — repository interfejs + `repository/impl` sa `@Repository` i EntityManager-om,
service interfejs + `service/impl` (DTO↔entitet konverzija u servisu);
**2. kolokvijum** — `@Configuration` + component scan, konstruktorska injekcija sa `final` poljima,
enum u svom paketu, `DTO` sufiks, auth filter (ovde JWT umesto sesije).

## Pokretanje

Preduslovi: JDK 17+, MySQL/MariaDB na `localhost:3306` (podrazumevano `root` bez lozinke —
XAMPP default; menja se preko env promenljivih `DB_USERNAME`/`DB_PASSWORD`). Baza
`njt_prijemni` se kreira automatski.

```
mvn spring-boot:run
```

Server: `http://localhost:8080`. React dev server (Vite, port 5173) je već dozvoljen kroz CORS.
Kandidati se registruju kroz `POST /api/auth/register`.

## Popunjavanje baze (seed skripta)

`db/seed.sql` je glavni način popunjavanja baze (idempotentna — kreira tabele ako ne postoje,
ubacuje podatke sa `ON DUPLICATE KEY UPDATE`, može se pokretati više puta) i `db/popuni-bazu.bat`
je izvršava (koristi mysql sa PATH-a ili XAMPP-ov). Pored admina, cenovnika i 6 termina, skripta
ubacuje i kandidata sa 3 demo prijave (po jedna u statusu `PRIJAVLJEN`, `NA_CEKANJU`, `OTKAZANA`).

Demo nalozi (u bazi su BCrypt hešovi):

| uloga | username | lozinka | ime | email |
|---|---|---|---|---|
| ADMINISTRATOR | `strahinja` | `admin123` | Strahinja Sokolović | strahinjasokolovic1@gmail.com |
| KANDIDAT | `danilo` | `danilo123` | Danilo Todorović | dacant28@gmail.com |

E-mail uplatnica se šalje preko Gmail SMTP-a sa naloga `fonprijemninjt@gmail.com` — postaviti
env `MAIL_PASSWORD` na Google **App Password** tog naloga (obična lozinka ne prolazi; app
password traži uključenu 2-Step Verification). Bez toga prijava uspeva, a neuspeh slanja se
samo loguje. JWT tajna: env `JWT_SECRET` (dev default postoji u `application.properties`;
u produkciji obavezno postaviti svoju).

## Status: backend kompletan

Sve je implementirano: repozitorijumi (EntityManager + dinamički JPQL za pretragu sa
paginacijom), JWT (jjwt 0.12: generisanje/validacija + filter koji puni SecurityContext),
registracija/login (BCrypt, ista poruka za pogrešan username i lozinku), CRUD termina
(brisanje blokirano ako termin ima prijave), cenovnik, kompletan tok prijave
(cena se računa na serveru iz cenovnika i snapshotuje u stavke → status `NA_CEKANJU` →
uplatnica na e-mail → admin evidentira uplatu → `PRIJAVLJEN`; otkazivanje samo svoje prijave
u statusu `NA_CEKANJU`), pretraga prijava po kriterijumima sa paginacijom, spisak
prijavljenih kandidata po terminu.

Obrada grešaka: jedinstven `GreskaDTO` JSON za SVE greške — 404/409/401 iz servisa,
400 za validaciju (`@Valid` DTO + `@Validated` paginacija + neispravan tip/JSON),
405/404 za pogrešnu metodu/putanju, 500 generički (detalji samo u server logu),
a 401/403 iz security lanca kroz `authenticationEntryPoint`/`accessDeniedHandler`.

## Paketi

```
rs.ac.bg.fon.njt.prijemni
├── config           SecurityConfig (matrica pristupa + CORS + BCrypt + GreskaDTO za 401/403)
├── controller       Auth, Termin, Cenovnik, Prijava (REST, /api prefiks)
├── domain           Korisnik, Termin, Cenovnik, Prijava, StavkaPrijave
├── dto              ulazni/izlazni DTO-ovi + GreskaDTO
├── enums            Uloga, VrstaIspita, StatusPrijave
├── exception        NotFound/Conflict/Unauthorized + GlobalExceptionHandler
├── repository       interfejsi (kurs-stil, 1. klk)
│   └── impl         @Repository klase sa EntityManager-om (JPQL)
├── security         JwtUtil, JwtAuthFilter
└── service          interfejsi
    └── impl         @Service @Transactional klase (biznis logika + mapiranje)
```

Sledeći koraci: React frontend (`frontend/`, v. PLAN.md §5), testovi, pa dokumentacija (PLAN.md §7).
