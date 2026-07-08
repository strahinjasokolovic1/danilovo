package rs.ac.bg.fon.njt.prijemni.controller;

import jakarta.validation.Valid;
import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import rs.ac.bg.fon.njt.prijemni.dto.KorisnikDTO;
import rs.ac.bg.fon.njt.prijemni.dto.TerminDTO;
import rs.ac.bg.fon.njt.prijemni.enums.VrstaIspita;
import rs.ac.bg.fon.njt.prijemni.service.TerminService;

/**
 * REST kontroler za rad sa terminima probnog prijemnog.
 *
 * Bazni put svih endpointa je /api/termini definisano preko @RequestMapping.
 */
@RestController
@RequestMapping("/api/termini")
public class TerminController {

    // servis za rad sa terminima
    private final TerminService terminService;

    // za dependency injection
    @Autowired
    public TerminController(TerminService terminService) {
        this.terminService = terminService;
    }

    /**
     * GET /api/termini - vraca sve termine, opcionalno filtrirano po vrsti ispita.
     */
    @GetMapping
    public ResponseEntity<List<TerminDTO>> getAll(@RequestParam(required = false) VrstaIspita vrstaIspita) {
        return ResponseEntity.ok(terminService.getAll(vrstaIspita));
    }

    /**
     * GET /api/termini/{id} - vraca jedan termin po id-u.
     */
    @GetMapping("/{id}")
    public ResponseEntity<TerminDTO> getById(@PathVariable Long id) {
        return ResponseEntity.ok(terminService.getById(id));
    }

    /**
     * POST /api/termini - dodaje novi termin ispita.
     *
     * Ulaz je TerminDTO iz tela zahteva i validira se sa @Valid.
     */
    @PostMapping
    public ResponseEntity<TerminDTO> dodaj(@Valid @RequestBody TerminDTO termin) {
        TerminDTO sacuvan = terminService.dodaj(termin);
        return ResponseEntity.status(HttpStatus.CREATED).body(sacuvan);
    }

    /**
     * PUT /api/termini/{id} - menja postojeci termin.
     */
    @PutMapping("/{id}")
    public ResponseEntity<TerminDTO> izmeni(@PathVariable Long id, @Valid @RequestBody TerminDTO termin) {
        return ResponseEntity.ok(terminService.izmeni(id, termin));
    }

    /**
     * DELETE /api/termini/{id} - brise termin po id-u.
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> obrisi(@PathVariable Long id) {
        terminService.obrisi(id);
        return ResponseEntity.noContent().build();
    }

    /**
     * GET /api/termini/{id}/kandidati - vraca prijavljene kandidate za dati termin.
     */
    @GetMapping("/{id}/kandidati")
    public ResponseEntity<List<KorisnikDTO>> getKandidati(@PathVariable Long id) {
        return ResponseEntity.ok(terminService.getPrijavljeneKandidate(id));
    }

    /**
     * GET /api/termini/{id}/kandidati/export/pdf - export kandidata za termin u PDF.
     */
    @GetMapping("/{id}/kandidati/export/pdf")
    public ResponseEntity<byte[]> exportKandidatiPdf(@PathVariable Long id) {
        byte[] pdf = terminService.exportPrijavljeneKandidatePdf(id);
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_PDF);
        headers.setContentDispositionFormData("attachment", "spisak-kandidata-" + id + ".pdf");
        return new ResponseEntity<>(pdf, headers, HttpStatus.OK);
    }
}
