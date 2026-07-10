package rs.ac.bg.fon.njt.prijemni.config;

import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.time.LocalDateTime;
import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;
import rs.ac.bg.fon.njt.prijemni.dto.GreskaDTO;
import rs.ac.bg.fon.njt.prijemni.security.JwtAuthFilter;

/**
 * Centralna Spring Security konfiguracija za stateless JWT API.
 */
@Configuration
@EnableWebSecurity
public class SecurityConfig {

    private static final String[] JAVNE_PUTANJE = {
        "/api/auth/**",
        "/error"
    };

    private static final String[] JAVNI_GET_ENDPOINTI = {
        "/api/termini/**",
        "/api/cenovnik/**",
        "/api/tipovi-ispita/**"
    };

    private static final String[] ADMIN_GET_ENDPOINTI = {
        "/api/termini/*/kandidati",
        "/api/termini/*/kandidati/export/pdf",
        "/api/prijave",
        "/api/statistika"
    };

    private static final String[] ADMIN_POST_ENDPOINTI = {
        "/api/termini",
        "/api/tipovi-ispita"
    };

    private static final String[] ADMIN_PUT_ENDPOINTI = {
        "/api/termini/**",
        "/api/cenovnik/**",
        "/api/tipovi-ispita/**",
        "/api/prijave/*/odobri",
        "/api/prijave/*/odbij"
    };

    private static final String[] ADMIN_DELETE_ENDPOINTI = {
        "/api/termini/**",
        "/api/tipovi-ispita/**"
    };

    private static final String[] KANDIDAT_GET_ENDPOINTI = {
        "/api/prijave/moje"
    };

    private static final String[] KANDIDAT_POST_ENDPOINTI = {
        "/api/prijave",
        "/api/prijave/draft",
        "/api/prijave/*/stavke",
        "/api/prijave/*/finalizuj",
        "/api/prijave/*/uplata"
    };

    private static final String[] KANDIDAT_DELETE_ENDPOINTI = {
        "/api/prijave/**"
    };

    // cita JWT i postavlja Authentication u SecurityContext
    private final JwtAuthFilter jwtAuthFilter;
    // serijalizuje GreskaDTO za 401/403 odgovore
    private final ObjectMapper objectMapper;

    /**
     * Konstruktorska injekcija zavisnosti.
     */
    @Autowired
    public SecurityConfig(JwtAuthFilter jwtAuthFilter, ObjectMapper objectMapper) {
        this.jwtAuthFilter = jwtAuthFilter;
        this.objectMapper = objectMapper;
    }

    /**
     * BCrypt encoder za lozinke.
     */
    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    /**
     * Glavni bezbednosni lanac: JWT, CORS, stateless sesija i autorizacija ruta.
     */
    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
                // stateless REST API sa JWT - CSRF zastita nije primenljiva (nema sesije/cookie-ja)
                .csrf(csrf -> csrf.disable())
                .cors(cors -> cors.configurationSource(corsConfigurationSource()))
                .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .authorizeHttpRequests(auth -> auth
                    // redosled je bitan: specificne rute pre opstih
                    .requestMatchers(JAVNE_PUTANJE).permitAll()
                    // preuzimanje dokaza o uplati: admin ili vlasnik (vlasnistvo proverava servis)
                    .requestMatchers(HttpMethod.GET, "/api/prijave/*/uplata/dokaz").authenticated()
                    .requestMatchers(HttpMethod.GET, ADMIN_GET_ENDPOINTI).hasRole("ADMINISTRATOR")
                    .requestMatchers(HttpMethod.GET, JAVNI_GET_ENDPOINTI).permitAll()
                    .requestMatchers(HttpMethod.POST, ADMIN_POST_ENDPOINTI).hasRole("ADMINISTRATOR")
                    .requestMatchers(HttpMethod.PUT, ADMIN_PUT_ENDPOINTI).hasRole("ADMINISTRATOR")
                    .requestMatchers(HttpMethod.DELETE, ADMIN_DELETE_ENDPOINTI).hasRole("ADMINISTRATOR")
                    .requestMatchers(HttpMethod.GET, KANDIDAT_GET_ENDPOINTI).hasRole("KANDIDAT")
                    .requestMatchers(HttpMethod.POST, KANDIDAT_POST_ENDPOINTI).hasRole("KANDIDAT")
                    .requestMatchers(HttpMethod.DELETE, KANDIDAT_DELETE_ENDPOINTI).hasRole("KANDIDAT")
                        .anyRequest().authenticated())
                // security greske ne idu kroz @RestControllerAdvice, zato rucno vracamo GreskaDTO
                .exceptionHandling(greske -> greske
                        .authenticationEntryPoint((request, response, ex) ->
                                posaljiGresku(response, HttpServletResponse.SC_UNAUTHORIZED,
                                        "Niste prijavljeni na sistem"))
                        .accessDeniedHandler((request, response, ex) ->
                                posaljiGresku(response, HttpServletResponse.SC_FORBIDDEN,
                                        "Nemate pravo pristupa ovom resursu")))
                .addFilterBefore(jwtAuthFilter, UsernamePasswordAuthenticationFilter.class);
        return http.build();
    }

    /**
     * Globalna CORS politika za frontend dev server.
     */
    @Bean
    public CorsConfigurationSource corsConfigurationSource() {
        CorsConfiguration config = new CorsConfiguration();
        config.setAllowedOrigins(List.of("http://localhost:5173"));
        config.setAllowedMethods(List.of("GET", "POST", "PUT", "DELETE", "OPTIONS"));
        config.setAllowedHeaders(List.of("*"));
        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/**", config);
        return source;
    }

    /**
     * Upisuje standardizovan GreskaDTO JSON za 401/403 security greske.
     */
    private void posaljiGresku(HttpServletResponse response, int status, String poruka) throws IOException {
        response.setStatus(status);
        response.setContentType("application/json;charset=UTF-8");
        response.getWriter().write(objectMapper.writeValueAsString(
                new GreskaDTO(LocalDateTime.now(), status, poruka)));
    }
}
