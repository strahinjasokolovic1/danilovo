package rs.ac.bg.fon.njt.prijemni.controller;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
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
import org.springframework.web.multipart.MultipartFile;
import rs.ac.bg.fon.njt.prijemni.dto.DodajStavkuDTO;
import rs.ac.bg.fon.njt.prijemni.dto.NovaPrijavaDTO;
import rs.ac.bg.fon.njt.prijemni.dto.PretragaRezultatDTO;
import rs.ac.bg.fon.njt.prijemni.dto.PrijavaDTO;
import rs.ac.bg.fon.njt.prijemni.enums.StatusPrijave;
import rs.ac.bg.fon.njt.prijemni.service.DokazFajl;
import rs.ac.bg.fon.njt.prijemni.service.PrijavaService;

/**
 * REST kontroler za prijave kandidata.
 *
 * Bazni put je /api/prijave. Kandidat pravi prijavu (jednokoracno ili kroz draft
 * tok: draft -&gt; dodaj/ukloni stavku -&gt; finalizuj), prilaze dokaz o uplati i
 * pregleda svoje prijave; administrator pretrazuje prijave i odobrava/odbija uplatu.
 */
@RestController
@RequestMapping("/api/prijave")
@Validated
public class PrijavaController {

    private static final String ROLA_ADMIN = "ROLE_ADMINISTRATOR";

    private final PrijavaService prijavaService;

    @Autowired
    public PrijavaController(PrijavaService prijavaService) {
        this.prijavaService = prijavaService;
    }

    /**
     * POST /api/prijave - jednokoracno kreira i finalizuje prijavu kandidata.
     */
    @PostMapping
    public ResponseEntity<PrijavaDTO> dodaj(@Valid @RequestBody NovaPrijavaDTO novaPrijava,
            Authentication authentication) {
        PrijavaDTO prijava = prijavaService.dodaj(novaPrijava, authentication.getName());
        return ResponseEntity.status(HttpStatus.CREATED).body(prijava);
    }

    /**
     * POST /api/prijave/draft - kreira praznu prijavu u statusu U_KREIRANJU.
     */
    @PostMapping("/draft")
    public ResponseEntity<PrijavaDTO> kreirajDraft(Authentication authentication) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(prijavaService.kreirajDraft(authentication.getName()));
    }

    /**
     * POST /api/prijave/{id}/stavke - dodaje stavku (termin) u prijavu u kreiranju.
     */
    @PostMapping("/{id}/stavke")
    public ResponseEntity<PrijavaDTO> dodajStavku(@PathVariable Long id,
            @Valid @RequestBody DodajStavkuDTO telo, Authentication authentication) {
        return ResponseEntity.ok(prijavaService.dodajStavku(id, telo.getTerminId(), authentication.getName()));
    }

    /**
     * DELETE /api/prijave/{id}/stavke/{rbr} - uklanja stavku iz prijave u kreiranju.
     */
    @DeleteMapping("/{id}/stavke/{rbr}")
    public ResponseEntity<PrijavaDTO> ukloniStavku(@PathVariable Long id, @PathVariable Long rbr,
            Authentication authentication) {
        return ResponseEntity.ok(prijavaService.ukloniStavku(id, rbr, authentication.getName()));
    }

    /**
     * POST /api/prijave/{id}/finalizuj - finalizuje prijavu (U_KREIRANJU -&gt; NA_CEKANJU).
     */
    @PostMapping("/{id}/finalizuj")
    public ResponseEntity<PrijavaDTO> finalizuj(@PathVariable Long id, Authentication authentication) {
        return ResponseEntity.ok(prijavaService.finalizuj(id, authentication.getName()));
    }

    /**
     * GET /api/prijave/moje - vraca prijave ulogovanog kandidata.
     */
    @GetMapping("/moje")
    public ResponseEntity<List<PrijavaDTO>> getMoje(Authentication authentication) {
        return ResponseEntity.ok(prijavaService.getMoje(authentication.getName()));
    }

    /**
     * GET /api/prijave/{id} - vraca jednu sopstvenu prijavu (npr. nastavak drafta).
     * Vlasnistvo proverava servis; tudja/nepostojeca prijava daje 404.
     */
    @GetMapping("/{id}")
    public ResponseEntity<PrijavaDTO> getJednu(@PathVariable Long id, Authentication authentication) {
        return ResponseEntity.ok(prijavaService.getPrijava(id, authentication.getName()));
    }

    /**
     * DELETE /api/prijave/{id} - otkazuje prijavu kandidata.
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> otkazi(@PathVariable Long id, Authentication authentication) {
        prijavaService.otkazi(id, authentication.getName());
        return ResponseEntity.noContent().build();
    }

    /**
     * POST /api/prijave/{id}/uplata - kandidat prilaze dokaz o uplati (fajl + banka).
     */
    @PostMapping(value = "/{id}/uplata", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<PrijavaDTO> priloziUplatu(@PathVariable Long id,
            @RequestParam("dokaz") MultipartFile dokaz,
            @RequestParam("nazivBanke") String nazivBanke,
            Authentication authentication) {
        return ResponseEntity.ok(prijavaService.priloziUplatu(id, dokaz, nazivBanke, authentication.getName()));
    }

    /**
     * GET /api/prijave/{id}/uplata/dokaz - preuzimanje prilozenog dokaza (admin ili vlasnik).
     */
    @GetMapping("/{id}/uplata/dokaz")
    public ResponseEntity<Resource> preuzmiDokaz(@PathVariable Long id, Authentication authentication) {
        boolean administrator = authentication.getAuthorities().stream()
                .anyMatch(a -> ROLA_ADMIN.equals(a.getAuthority()));
        DokazFajl dokaz = prijavaService.preuzmiDokaz(id, authentication.getName(), administrator);
        MediaType tip = dokaz.tip() == null ? MediaType.APPLICATION_OCTET_STREAM : MediaType.parseMediaType(dokaz.tip());
        String naziv = dokaz.naziv() == null ? "dokaz" : dokaz.naziv();
        return ResponseEntity.ok()
                .contentType(tip)
                .header(HttpHeaders.CONTENT_DISPOSITION, "inline; filename=\"" + naziv + "\"")
                .body(dokaz.sadrzaj());
    }

    /**
     * GET /api/prijave - admin pretraga prijava po kriterijumima, uz paginaciju i sortiranje.
     */
    @GetMapping
    public ResponseEntity<PretragaRezultatDTO> pretrazi(
            @RequestParam(required = false) StatusPrijave status,
            @RequestParam(required = false) Long tipIspitaId,
            @RequestParam(required = false) Long terminId,
            @RequestParam(required = false) String ime,
            @RequestParam(required = false) String prezime,
            @RequestParam(defaultValue = "0") @Min(value = 0, message = "strana ne sme biti negativna") @Max(value = 100000, message = "strana moze biti najvise 100000") int strana,
            @RequestParam(defaultValue = "10") @Min(value = 1, message = "velicinaStrane mora biti bar 1") @Max(value = 100, message = "velicinaStrane moze biti najvise 100") int velicinaStrane,
            @RequestParam(defaultValue = "datumPrijave") String sortBy,
            @RequestParam(defaultValue = "DESC") String sortDirection) {
        return ResponseEntity.ok(prijavaService.pretrazi(status, tipIspitaId, terminId,
                ime, prezime, strana, velicinaStrane, sortBy, sortDirection));
    }

    /**
     * PUT /api/prijave/{id}/odobri - admin odobrava prilozenu uplatu (-&gt; PRIJAVLJEN).
     */
    @PutMapping("/{id}/odobri")
    public ResponseEntity<PrijavaDTO> odobri(@PathVariable Long id) {
        return ResponseEntity.ok(prijavaService.odobri(id));
    }

    /**
     * PUT /api/prijave/{id}/odbij - admin odbija prilozenu uplatu (-&gt; ODBIJENA).
     */
    @PutMapping("/{id}/odbij")
    public ResponseEntity<PrijavaDTO> odbij(@PathVariable Long id) {
        return ResponseEntity.ok(prijavaService.odbij(id));
    }
}
