package rs.ac.bg.fon.njt.prijemni;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Ulazna (glavna) klasa Spring Boot aplikacije za prijavu na probni prijemni ispit.
 *
 * <p>Anotacija {@code @SpringBootApplication} objedinjuje {@code @Configuration},
 * {@code @EnableAutoConfiguration} i {@code @ComponentScan}, pa Spring automatski
 * pronalazi i registruje sve komponente (kontrolere, servise, repozitorijume) u ovom
 * i podpaketima paketa {@code rs.ac.bg.fon.njt.prijemni}.</p>
 */
@SpringBootApplication
public class PrijemniApplication {

    /**
     * Glavni metod (main) — startuje aplikaciju tako sto podize Spring aplikacioni kontekst
     * i pokrece ugradjeni web server.
     *
     * @param args argumenti komandne linije koji se prosledjuju Spring Boot-u
     */
    public static void main(String[] args) {
        // pokretanje Spring konteksta na osnovu konfiguracije ove klase
        SpringApplication.run(PrijemniApplication.class, args);
    }
}
