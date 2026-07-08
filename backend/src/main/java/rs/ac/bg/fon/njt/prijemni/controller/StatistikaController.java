package rs.ac.bg.fon.njt.prijemni.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import rs.ac.bg.fon.njt.prijemni.dto.StatistikaDTO;
import rs.ac.bg.fon.njt.prijemni.service.StatistikaService;

/**
 * REST kontroler za statistiku admin panela.
 *
 * Bazni put je /api/statistika.
 */
@RestController
@RequestMapping("/api/statistika")
public class StatistikaController {

    // servis za prikupljanje statistike
    private final StatistikaService statistikaService;

    // za dependency injection
    @Autowired
    public StatistikaController(StatistikaService statistikaService) {
        this.statistikaService = statistikaService;
    }

    /**
     * GET /api/statistika - vraca podatke za admin statistiku i grafikone.
     */
    @GetMapping
    public ResponseEntity<StatistikaDTO> getStatistika() {
        return ResponseEntity.ok(statistikaService.getStatistika());
    }
}
