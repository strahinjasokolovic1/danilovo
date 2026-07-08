package rs.ac.bg.fon.njt.prijemni.security;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

/**
 * Filter autentifikacije koji se izvrsava jednom po zahtevu.
 * <p>
 * Nasledjuje {@link OncePerRequestFilter}. Iz Authorization header-a cita Bearer token,
 * validira ga preko {@link JwtUtil} i, ako je ispravan, gradi {@link UsernamePasswordAuthenticationToken}
 * sa username-om i ulogom (prefiks "ROLE_") i postavlja ga u {@link SecurityContextHolder}.
 * Nevalidan ili nepostojeci token se ignorise - zahtev nastavlja kao neautentifikovan.
 */
@Component
public class JwtAuthFilter extends OncePerRequestFilter {

    // komponenta za validaciju tokena i izvlacenje username-a/uloge
    private final JwtUtil jwtUtil;

    /**
     * Konstruktorska injekcija zavisnosti.
     *
     * @param jwtUtil komponenta za validaciju i citanje JWT tokena
     */
    @Autowired
    public JwtAuthFilter(JwtUtil jwtUtil) {
        this.jwtUtil = jwtUtil;
    }

    /**
     * Obradjuje svaki HTTP zahtev pre nego sto stigne do kontrolera.
     * <p>
     * Ako postoji Authorization header sa "Bearer " prefiksom, izvlaci token, i ako je
     * validan a kontekst jos nema Authentication, postavlja autentifikaciju (username +
     * uloga sa "ROLE_" prefiksom) u SecurityContext. Na kraju uvek prosledjuje zahtev
     * dalje kroz lanac filtera.
     *
     * @param request HTTP zahtev iz kog se cita Authorization header
     * @param response HTTP odgovor
     * @param filterChain lanac filtera kroz koji se zahtev prosledjuje dalje
     * @throws ServletException ako obrada u lancu filtera ne uspe
     * @throws IOException ako dodje do I/O greske u lancu filtera
     */
    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response,
            FilterChain filterChain) throws ServletException, IOException {
        String header = request.getHeader("Authorization");
        if (header != null && header.startsWith("Bearer ")) {
            String token = header.substring(7);
            // nevalidan token se ignorise - zahtev nastavlja kao neautentifikovan,
            // a pristup zasticenim putanjama odbija pravilo iz SecurityConfig-a
            if (jwtUtil.validate(token) && SecurityContextHolder.getContext().getAuthentication() == null) {
                String username = jwtUtil.getUsername(token);
                String uloga = jwtUtil.getUloga(token);
                UsernamePasswordAuthenticationToken authentication = new UsernamePasswordAuthenticationToken(
                        username, null, List.of(new SimpleGrantedAuthority("ROLE_" + uloga)));
                SecurityContextHolder.getContext().setAuthentication(authentication);
            }
        }
        filterChain.doFilter(request, response);
    }
}
