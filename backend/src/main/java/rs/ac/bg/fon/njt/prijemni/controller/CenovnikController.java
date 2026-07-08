package rs.ac.bg.fon.njt.prijemni.controller;

import jakarta.validation.Valid;
import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import rs.ac.bg.fon.njt.prijemni.dto.CenovnikDTO;
import rs.ac.bg.fon.njt.prijemni.service.CenovnikService;

/**
 * REST kontroler za rad sa cenovnikom.
 *
 * Bazni put svih endpointa je /api/cenovnik definisano preko @RequestMapping.
 * GET je za pregled cenovnika, a PUT za izmenu stavki.
 */
@RestController
@RequestMapping("/api/cenovnik")
public class CenovnikController {

    // servis za citanje i izmenu stavki cenovnika
    private final CenovnikService cenovnikService;

    // za dependency injection
    @Autowired
    public CenovnikController(CenovnikService cenovnikService) {
        this.cenovnikService = cenovnikService;
    }

    /**
     * GET /api/cenovnik - vraca sve stavke cenovnika.
     */
    @GetMapping
    public ResponseEntity<List<CenovnikDTO>> getAll() {
        return ResponseEntity.ok(cenovnikService.getAll());
    }

    /**
     * PUT /api/cenovnik/{id} - menja postojecu stavku cenovnika.
     *
     * Ulaz je CenovnikDTO iz tela zahteva i validira se anotacijom @Valid.
     */
    @PutMapping("/{id}")
    public ResponseEntity<CenovnikDTO> izmeni(@PathVariable Long id, @Valid @RequestBody CenovnikDTO cenovnik) {
        return ResponseEntity.ok(cenovnikService.izmeni(id, cenovnik));
    }
}
