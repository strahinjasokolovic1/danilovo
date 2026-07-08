package rs.ac.bg.fon.njt.prijemni.controller;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import rs.ac.bg.fon.njt.prijemni.dto.NovaPrijavaDTO;
import rs.ac.bg.fon.njt.prijemni.dto.PretragaRezultatDTO;
import rs.ac.bg.fon.njt.prijemni.dto.PrijavaDTO;
import rs.ac.bg.fon.njt.prijemni.enums.StatusPrijave;
import rs.ac.bg.fon.njt.prijemni.enums.VrstaIspita;
import rs.ac.bg.fon.njt.prijemni.service.PrijavaService;

/**
 * REST kontroler za prijave kandidata.
 *
 * Bazni put svih endpointa je /api/prijave definisano preko @RequestMapping.
 * Kandidat pravi i pregleda svoje prijave, a admin pretrazuje prijave i evidentira uplatu.
 */
@RestController
@RequestMapping("/api/prijave")
@Validated // aktivira validaciju @Min/@Max na query parametrima
public class PrijavaController {

    // servis za rad sa prijavama
    private final PrijavaService prijavaService;

    // za dependency injection
    @Autowired
    public PrijavaController(PrijavaService prijavaService) {
        this.prijavaService = prijavaService;
    }

    /**
     * POST /api/prijave - kreira novu prijavu kandidata.
     *
     * Ulaz je NovaPrijavaDTO iz tela zahteva i validira se sa @Valid.
     */
    // username ulogovanog kandidata se cita iz JWT-a (Authentication), ne iz zahteva
    @PostMapping
    public ResponseEntity<PrijavaDTO> dodaj(@Valid @RequestBody NovaPrijavaDTO novaPrijava,
            Authentication authentication) {
        PrijavaDTO prijava = prijavaService.dodaj(novaPrijava, authentication.getName());
        return ResponseEntity.status(HttpStatus.CREATED).body(prijava);
    }

    /**
     * GET /api/prijave/moje - vraca prijave ulogovanog kandidata.
     */
    @GetMapping("/moje")
    public ResponseEntity<List<PrijavaDTO>> getMoje(Authentication authentication) {
        return ResponseEntity.ok(prijavaService.getMoje(authentication.getName()));
    }

    /**
     * DELETE /api/prijave/{id} - otkazuje prijavu kandidata.
     */
    // otkazivanje - dozvoljeno samo za sopstvenu prijavu u statusu NA_CEKANJU
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> otkazi(@PathVariable Long id, Authentication authentication) {
        prijavaService.otkazi(id, authentication.getName());
        return ResponseEntity.noContent().build();
    }

    /**
     * GET /api/prijave - admin pretraga prijava po kriterijumima, uz paginaciju i sortiranje.
     */
    // admin pretraga po kriterijumima sa paginacijom (svi filteri opcioni)
    @GetMapping
    public ResponseEntity<PretragaRezultatDTO> pretrazi(
            @RequestParam(required = false) StatusPrijave status,
            @RequestParam(required = false) VrstaIspita vrstaIspita,
            @RequestParam(required = false) Long terminId,
            @RequestParam(required = false) String ime,
            @RequestParam(required = false) String prezime,
            @RequestParam(defaultValue = "0") @Min(value = 0, message = "strana ne sme biti negativna") @Max(value = 100000, message = "strana moze biti najvise 100000") int strana,
            @RequestParam(defaultValue = "10") @Min(value = 1, message = "velicinaStrane mora biti bar 1") @Max(value = 100, message = "velicinaStrane moze biti najvise 100") int velicinaStrane,
            @RequestParam(defaultValue = "datumPrijave") String sortBy,
            @RequestParam(defaultValue = "DESC") String sortDirection) {
        return ResponseEntity.ok(prijavaService.pretrazi(status, vrstaIspita, terminId,
                ime, prezime, strana, velicinaStrane, sortBy, sortDirection));
    }

    /**
     * PUT /api/prijave/{id}/uplata - admin evidentira uplatu za prijavu.
     */
    @PutMapping("/{id}/uplata")
    public ResponseEntity<PrijavaDTO> evidentirajUplatu(@PathVariable Long id) {
        return ResponseEntity.ok(prijavaService.evidentirajUplatu(id));
    }
}
