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
import rs.ac.bg.fon.njt.prijemni.dto.TipIspitaDTO;
import rs.ac.bg.fon.njt.prijemni.service.TipIspitaService;

@RestController
@RequestMapping("/api/tipovi-ispita")
public class TipIspitaController {

    private final TipIspitaService tipIspitaService;

    @Autowired
    public TipIspitaController(TipIspitaService tipIspitaService) {
        this.tipIspitaService = tipIspitaService;
    }

    @GetMapping
    public ResponseEntity<List<TipIspitaDTO>> getAll() {
        return ResponseEntity.ok(tipIspitaService.getAll());
    }

    @GetMapping("/{id}")
    public ResponseEntity<TipIspitaDTO> getById(@PathVariable Long id) {
        return ResponseEntity.ok(tipIspitaService.getById(id));
    }

    @PostMapping
    public ResponseEntity<TipIspitaDTO> dodaj(@Valid @RequestBody TipIspitaDTO tipIspita) {
        return ResponseEntity.status(HttpStatus.CREATED).body(tipIspitaService.dodaj(tipIspita));
    }

    @PutMapping("/{id}")
    public ResponseEntity<TipIspitaDTO> izmeni(@PathVariable Long id, @Valid @RequestBody TipIspitaDTO tipIspita) {
        return ResponseEntity.ok(tipIspitaService.izmeni(id, tipIspita));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> obrisi(@PathVariable Long id) {
        tipIspitaService.obrisi(id);
        return ResponseEntity.noContent().build();
    }
}
