package rs.ac.bg.fon.njt.prijemni.security;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import java.nio.charset.StandardCharsets;
import java.util.Date;
import javax.crypto.SecretKey;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import rs.ac.bg.fon.njt.prijemni.domain.Korisnik;

/**
 * Pomocna komponenta za rad sa JWT tokenima.
 * 
 * Izdaje potpisane tokene (subject = username, dodatni claim = uloga, sa vremenom
 * izdavanja i istekom), validira ih (proverom potpisa i isteka) i izvlaci username
 * i ulogu iz payload-a. Za potpis koristi HMAC-SHA tajni kljuc izveden iz konfiguracije.
 */
@Component
public class JwtUtil {

    // tajni kljuc za potpisivanje/verifikaciju tokena (izveden iz jwt.secret)
    private final SecretKey kljuc;
    // trajanje tokena u milisekundama (iz jwt.expiration)
    private final long expiration;


    @Autowired
    public JwtUtil(@Value("${jwt.secret}") String secret, @Value("${jwt.expiration}") long expiration) {
        this.kljuc = Keys.hmacShaKeyFor(secret.getBytes(StandardCharsets.UTF_8));
        this.expiration = expiration;
    }

    /**
     * Izdaje novi potpisani JWT za dati korisnicki nalog.
     * U subject upisuje username, dodaje claim "uloga", vreme izdavanja i vreme isteka
     * (sadasnji trenutak + expiration), i potpisuje token tajnim kljucem.
     *
     * @param korisnik korisnik za kog se izdaje token (koristi se username i uloga)
     * vraca kompaktan potpisan JWT string
     */
    public String generateToken(Korisnik korisnik) {
        Date sada = new Date();
        return Jwts.builder()
                .subject(korisnik.getUsername())
                .claim("uloga", korisnik.getUloga().name())
                .issuedAt(sada)
                .expiration(new Date(sada.getTime() + expiration))
                .signWith(kljuc)
                .compact();
    }

    /**
     * Izvlaci username (subject) iz tokena.
     *
     * @param token JWT string
     * @return username zapisan u subject polju tokena
     */
    public String getUsername(String token) {
        return parsiraj(token).getSubject();
    }

    /**
     * Izvlaci ulogu iz tokena.
     *
     * @param token JWT string
     * @return vrednost claim-a "uloga" (npr. ADMINISTRATOR ili KANDIDAT)
     */
    public String getUloga(String token) {
        return parsiraj(token).get("uloga", String.class);
    }

    /**
     * Proverava da li je token validan (ispravan potpis i nije istekao).
     *
     * @param token JWT string koji se proverava
     * vraca true ako je token validan, false ako je potpis nevalidan,
     *         token istekao ili je string prazan/neispravan
     */
    public boolean validate(String token) {
        try {
            parsiraj(token);
            return true;
        } catch (JwtException | IllegalArgumentException ex) {
            // nevalidan potpis, istekao token ili prazan string
            return false;
        }
    }

    /**
     * Parsira i verifikuje token tajnim kljucem i vraca njegov sadrzaj (claims).
     */
    private Claims parsiraj(String token) {
        return Jwts.parser().verifyWith(kljuc).build().parseSignedClaims(token).getPayload();
    }
}
