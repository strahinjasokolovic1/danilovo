package rs.ac.bg.fon.njt.prijemni.service.impl;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import rs.ac.bg.fon.njt.prijemni.domain.Korisnik;
import rs.ac.bg.fon.njt.prijemni.dto.KorisnikDTO;
import rs.ac.bg.fon.njt.prijemni.dto.LoginDTO;
import rs.ac.bg.fon.njt.prijemni.dto.LoginResponseDTO;
import rs.ac.bg.fon.njt.prijemni.dto.RegistracijaDTO;
import rs.ac.bg.fon.njt.prijemni.enums.Uloga;
import rs.ac.bg.fon.njt.prijemni.exception.ConflictException;
import rs.ac.bg.fon.njt.prijemni.exception.UnauthorizedException;
import rs.ac.bg.fon.njt.prijemni.repository.KorisnikRepository;
import rs.ac.bg.fon.njt.prijemni.security.JwtUtil;
import rs.ac.bg.fon.njt.prijemni.service.AuthService;

/**
 * @Service implementacija {@link AuthService}.
 * Sadrzi biznis logiku registracije i prijave korisnika.
 * Transakcije se vode na servisnom sloju (@Transactional). Zavisnosti se
 * ubrizgavaju kroz konstruktor (constructor injection). Konverzija DTO&lt;-&gt;entitet
 * radi se u samom servisu (bez posebnog mapper paketa).
 */
@Service
@Transactional
public class AuthServiceImpl implements AuthService {

    // repozitorijum korisnika (citanje/cuvanje korisnika)
    private final KorisnikRepository korisnikRepository;
    // enkoder lozinke (BCrypt hesiranje i provera)
    private final PasswordEncoder passwordEncoder;
    // pomocna klasa za izdavanje JWT tokena
    private final JwtUtil jwtUtil;

    /**
     * Konstruktor sa injektovanjem zavisnosti (constructor injection).
     *
     * @param korisnikRepository repozitorijum korisnika
     * @param passwordEncoder enkoder lozinke (BCrypt)
     * @param jwtUtil pomocna klasa za JWT tokene
     */
    @Autowired
    public AuthServiceImpl(KorisnikRepository korisnikRepository, PasswordEncoder passwordEncoder, JwtUtil jwtUtil) {
        this.korisnikRepository = korisnikRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtUtil = jwtUtil;
    }

    /**
     * Registruje novog kandidata.
     * Tok: (1) proverava da username nije zauzet, (2) proverava da email nije registrovan,
     * (3) kreira korisnika sa lozinkom hesiranom BCrypt-om i ulogom KANDIDAT,
     * (4) cuva korisnika i vraca njegov DTO (bez lozinke).
     *
     * @param registracija podaci za registraciju
     * @return DTO sacuvanog korisnika
     * @throws ConflictException ako su username ili email vec zauzeti
     */
    @Override
    public KorisnikDTO registruj(RegistracijaDTO registracija) {
        if (korisnikRepository.getByUsername(registracija.getUsername()) != null) {
            throw new ConflictException("Korisnicko ime " + registracija.getUsername() + " je vec zauzeto");
        }
        if (korisnikRepository.getByEmail(registracija.getEmail()) != null) {
            throw new ConflictException("Email " + registracija.getEmail() + " je vec registrovan");
        }
        Korisnik korisnik = new Korisnik(null, registracija.getIme(), registracija.getPrezime(),
                registracija.getEmail(), registracija.getUsername(),
                passwordEncoder.encode(registracija.getPassword()), Uloga.KANDIDAT);
        korisnikRepository.save(korisnik);
        return new KorisnikDTO(korisnik.getIdKorisnik(), korisnik.getIme(), korisnik.getPrezime(),
                korisnik.getEmail(), korisnik.getUsername(), korisnik.getUloga());
    }

    /**
     * Prijavljuje korisnika i izdaje JWT token.
     * Tok: (1) ucita korisnika po username-u, (2) proveri lozinku BCrypt poredjenjem,
     * (3) ako je bilo sta pogresno baca UnauthorizedException sa istom porukom
     * (ne otkriva da li je pogresan username ili lozinka), (4) inace izda JWT token
     * i vrati osnovne podatke korisnika.
     *
     * @param login kredencijali za prijavu
     * @return odgovor sa JWT tokenom i podacima korisnika
     * @throws UnauthorizedException ako korisnik ne postoji ili je lozinka pogresna
     */
    @Override
    public LoginResponseDTO login(LoginDTO login) {
        Korisnik korisnik = korisnikRepository.getByUsername(login.getUsername());
        // ista poruka za nepostojeci username i pogresnu lozinku - ne otkriva se sta je od ta dva
        if (korisnik == null || !passwordEncoder.matches(login.getPassword(), korisnik.getPassword())) {
            throw new UnauthorizedException("Pogresno korisnicko ime ili lozinka");
        }
        return new LoginResponseDTO(jwtUtil.generateToken(korisnik), korisnik.getIdKorisnik(),
                korisnik.getIme(), korisnik.getPrezime(), korisnik.getUsername(), korisnik.getUloga());
    }
}
