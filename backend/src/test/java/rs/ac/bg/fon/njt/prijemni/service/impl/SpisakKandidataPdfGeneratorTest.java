package rs.ac.bg.fon.njt.prijemni.service.impl;

import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import org.junit.jupiter.api.Test;
import rs.ac.bg.fon.njt.prijemni.dto.KorisnikDTO;
import rs.ac.bg.fon.njt.prijemni.enums.Uloga;

class SpisakKandidataPdfGeneratorTest {

    @Test
    void generisiVracaPdfSaSadrzajem() {
        SpisakKandidataPdfGenerator generator = new SpisakKandidataPdfGenerator();
        List<KorisnikDTO> kandidati = List.of(
                new KorisnikDTO(1L, "Ana", "Anic", "ana@example.com", "ana", Uloga.KANDIDAT),
                new KorisnikDTO(2L, "Milan", "Milic", "milan@example.com", "milan", Uloga.KANDIDAT)
        );

        byte[] pdf = generator.generisi("Prijemni ispit", "2026-09-15", kandidati);

        assertTrue(pdf.length > 0);
    }
}
