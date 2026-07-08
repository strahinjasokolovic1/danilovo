package rs.ac.bg.fon.njt.prijemni.service.impl;

import java.io.IOException;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDateTime;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.Test;
import rs.ac.bg.fon.njt.prijemni.domain.Korisnik;
import rs.ac.bg.fon.njt.prijemni.domain.Prijava;
import rs.ac.bg.fon.njt.prijemni.enums.StatusPrijave;
import rs.ac.bg.fon.njt.prijemni.enums.Uloga;

/**
 * JUnit 5 test za {@link UplatnicaPdfGenerator}.
 * <p>
 * Proverava da generisanje uplatnice vraca ispravan PDF: da bajtovi pocinju PDF zaglavljem
 * ("%PDF") i da rezultat nije trivijalno mali (sadrzi ugradjen font i podatke). Dodatno upisuje
 * generisani PDF u target folder radi rucne/vizuelne provere obrasca.
 */
class UplatnicaPdfGeneratorTest {

    /**
     * Testira {@link UplatnicaPdfGenerator#generisi} nad primerom prijave i kandidata.
     * Priprema kandidata i prijavu, generise PDF, pa proverava da izlaz pocinje "%PDF"
     * zaglavljem i da je duzi od 1000 bajtova; na kraju ga upisuje u target/uplatnica-test.pdf.
     *
     * @throws IOException ako upis PDF-a u fajl ne uspe
     */
    @Test
    void generisiVracaValidanPdfSaSadrzajem() throws IOException {
        UplatnicaPdfGenerator generator = new UplatnicaPdfGenerator();
        Korisnik kandidat = new Korisnik(2L, "Danilo", "Todorović", "dacant28@gmail.com",
                "danilo", "hash", Uloga.KANDIDAT);
        Prijava prijava = new Prijava(5L, kandidat, LocalDateTime.now(),
                new BigDecimal("2500.00"), StatusPrijave.NA_CEKANJU, null);

        byte[] pdf = generator.generisi(prijava, kandidat);

        assertEquals("%PDF", new String(pdf, 0, 4, StandardCharsets.US_ASCII),
                "izlaz mora poceti PDF zaglavljem");
        assertTrue(pdf.length > 1000, "PDF sa ugradjenim fontom i sadrzajem ne moze biti ovako mali");

        // za rucnu/vizuelnu proveru obrasca
        Files.write(Path.of("target", "uplatnica-test.pdf"), pdf);
    }
}
