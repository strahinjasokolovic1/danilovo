package rs.ac.bg.fon.njt.prijemni.controller;

import jakarta.validation.Valid;
import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import rs.ac.bg.fon.njt.prijemni.dto.CenovnikDTO;
import rs.ac.bg.fon.njt.prijemni.service.CenovnikService;

/**
 * REST kontroler za rad sa cenovnikom.
 *
 * Bazni put svih endpointa je /api/cenovnik. GET je javni pregled cenovnika
 * (zaglavlje sa periodom vazenja + stavke sa cenama po tipu ispita), a PUT
 * (administratorski) menja period vazenja i cene stavki.
 */
@RestController
@RequestMapping("/api/cenovnik")
public class CenovnikController {

    private final CenovnikService cenovnikService;

    @Autowired
    public CenovnikController(CenovnikService cenovnikService) {
        this.cenovnikService = cenovnikService;
    }

    /**
     * GET /api/cenovnik - vraca sve cenovnike sa stavkama.
     */
    @GetMapping
    public ResponseEntity<List<CenovnikDTO>> getAll() {
        return ResponseEntity.ok(cenovnikService.getAll());
    }

    /**
     * POST /api/cenovnik - kreira novu verziju cenovnika (period vazenja + cene
     * po tipu ispita). Period ne sme da se preklapa sa postojecim cenovnikom.
     */
    @PostMapping
    public ResponseEntity<CenovnikDTO> kreiraj(@Valid @RequestBody CenovnikDTO cenovnik) {
        return ResponseEntity.status(HttpStatus.CREATED).body(cenovnikService.kreiraj(cenovnik));
    }

    /**
     * PUT /api/cenovnik/{id} - menja period vazenja i cene stavki cenovnika.
     * Dozvoljeno samo za cenovnike koji trenutno ne vaze.
     */
    @PutMapping("/{id}")
    public ResponseEntity<CenovnikDTO> izmeni(@PathVariable Long id, @Valid @RequestBody CenovnikDTO cenovnik) {
        return ResponseEntity.ok(cenovnikService.izmeni(id, cenovnik));
    }

    /**
     * DELETE /api/cenovnik/{id} - brise cenovnik (i njegove stavke).
     * Dozvoljeno samo za cenovnike koji trenutno ne vaze.
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> obrisi(@PathVariable Long id) {
        cenovnikService.obrisi(id);
        return ResponseEntity.noContent().build();
    }
}
