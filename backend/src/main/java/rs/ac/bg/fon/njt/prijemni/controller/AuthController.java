package rs.ac.bg.fon.njt.prijemni.controller;

import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import rs.ac.bg.fon.njt.prijemni.dto.KorisnikDTO;
import rs.ac.bg.fon.njt.prijemni.dto.LoginDTO;
import rs.ac.bg.fon.njt.prijemni.dto.LoginResponseDTO;
import rs.ac.bg.fon.njt.prijemni.dto.RegistracijaDTO;
import rs.ac.bg.fon.njt.prijemni.service.AuthService;

/**
 * REST kontroler auth i registraciju.
 *
 * Bazni put svih endpointa je /api/auth definisano preko  @RequestMapping}
 * Oba endpointa su javna - dostupna guestovima: 
 * registracija
 * i prijava koja vraca JWT token za dalju autorizaciju
 */
@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final AuthService authService;

    //za dependency injection/
    @Autowired
    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    /**
     * POST /api/auth/register — registruje novog kandidata.
     *
     * Ulaz je RegistracijaDTO iz tela zahteva, koji se
     * validira anotacijom sa jakarta validation
     *
     *vraca ok sa telom KorisnikDTO koji sadrzi podatke o registrovanom korisniku
     */
    @PostMapping("/register")
    public ResponseEntity<KorisnikDTO> registruj(@Valid @RequestBody RegistracijaDTO registracija) {
        // servis kreira novog korisnika i vraca njegov DTO prikaz
        KorisnikDTO korisnik = authService.registruj(registracija);
        return ResponseEntity.status(HttpStatus.CREATED).body(korisnik);
    }

    /**
     * POST /api/auth/login — prijava 
     * 
     * Ulaz je LoginDTO iz tela zahteva, koji se
     * validira anotacijom sa jakarta validation
     *
     *vraca ok sa telom LoginResponseDTO koji sadrzi podatke o prijavljenom korisniku
     */
    @PostMapping("/login")
    public ResponseEntity<LoginResponseDTO> login(@Valid @RequestBody LoginDTO login) {
        // servis proverava kredencijale i vraca token/odgovor za uspesnu prijavu
        return ResponseEntity.ok(authService.login(login));
    }
}
