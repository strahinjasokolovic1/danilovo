package rs.ac.bg.fon.njt.prijemni.service;

import rs.ac.bg.fon.njt.prijemni.dto.KorisnikDTO;
import rs.ac.bg.fon.njt.prijemni.dto.LoginDTO;
import rs.ac.bg.fon.njt.prijemni.dto.LoginResponseDTO;
import rs.ac.bg.fon.njt.prijemni.dto.RegistracijaDTO;

/**
 * Apstraktni servis (ugovor biznis logike) za autentifikaciju i registraciju korisnika.
 * Definise operacije registracije novog kandidata i prijave na sistem.
 * Implementacija radi hesiranje lozinke i izdavanje JWT tokena.
 */
public interface AuthService {

    /**
     * Registruje novog kandidata u sistemu.
     * Proverava jedinstvenost korisnickog imena i email-a, hesira lozinku (BCrypt)
     * i cuva korisnika sa ulogom KANDIDAT.
     *
     * @param registracija podaci za registraciju (ime, prezime, email, username, lozinka)
     * @return DTO sacuvanog korisnika (bez lozinke)
     * @throws rs.ac.bg.fon.njt.prijemni.exception.ConflictException ako su username ili email vec zauzeti
     */
    KorisnikDTO registruj(RegistracijaDTO registracija);

    /**
     * Prijavljuje korisnika na sistem i izdaje JWT token.
     * Proverava korisnicko ime i lozinku; u slucaju greske vraca istu poruku
     * (ne otkriva da li je pogresan username ili lozinka).
     *
     * @param login kredencijali za prijavu (username, lozinka)
     * @return odgovor sa JWT tokenom i osnovnim podacima korisnika
     * @throws rs.ac.bg.fon.njt.prijemni.exception.UnauthorizedException ako username ne postoji ili je lozinka pogresna
     */
    LoginResponseDTO login(LoginDTO login);
}
