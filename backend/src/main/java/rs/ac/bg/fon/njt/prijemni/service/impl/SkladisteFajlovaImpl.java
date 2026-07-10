package rs.ac.bg.fon.njt.prijemni.service.impl;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.Map;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.Resource;
import org.springframework.core.io.UrlResource;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import rs.ac.bg.fon.njt.prijemni.exception.ConflictException;
import rs.ac.bg.fon.njt.prijemni.exception.NotFoundException;
import rs.ac.bg.fon.njt.prijemni.service.SkladisteFajlova;

/**
 * @Service implementacija {@link SkladisteFajlova}.
 * Cuva prilozene dokaze o uplati u folder definisan kroz {@code app.upload-dir}.
 * Validira tip (samo PDF/PNG/JPG) i sam generise naziv fajla (zastita od
 * path-traversal i oslanjanja na klijentski naziv).
 */
@Service
public class SkladisteFajlovaImpl implements SkladisteFajlova {

    // dozvoljeni MIME tipovi -> ekstenzija sacuvanog fajla
    private static final Map<String, String> DOZVOLJENI_TIPOVI = Map.of(
            "application/pdf", "pdf",
            "image/png", "png",
            "image/jpeg", "jpg",
            "image/jpg", "jpg");

    // korenski folder za skladistenje (van git-a); podrazumevano "uploads"
    private final Path korenskiFolder;

    public SkladisteFajlovaImpl(@Value("${app.upload-dir:uploads}") String uploadDir) {
        this.korenskiFolder = Paths.get(uploadDir).toAbsolutePath().normalize();
    }

    @Override
    public String sacuvaj(MultipartFile fajl, Long idPrijava) {
        if (fajl == null || fajl.isEmpty()) {
            throw new ConflictException("Dokaz o uplati (fajl) je obavezan");
        }
        String ekstenzija = DOZVOLJENI_TIPOVI.get(fajl.getContentType());
        if (ekstenzija == null) {
            throw new ConflictException("Dozvoljeni su samo PDF, PNG i JPG fajlovi");
        }

        // naziv generise sistem (ne verujemo klijentskom nazivu fajla)
        String naziv = "uplata-" + idPrijava + "-" + System.currentTimeMillis() + "." + ekstenzija;
        try {
            Files.createDirectories(korenskiFolder);
            Path odrediste = korenskiFolder.resolve(naziv).normalize();
            // zastita od path-traversal: rezultat mora ostati unutar korenskog foldera
            if (!odrediste.startsWith(korenskiFolder)) {
                throw new ConflictException("Nevalidan naziv fajla");
            }
            try (var ulaz = fajl.getInputStream()) {
                Files.copy(ulaz, odrediste, StandardCopyOption.REPLACE_EXISTING);
            }
        } catch (IOException ex) {
            throw new UncheckedIOException("Cuvanje prilozenog fajla nije uspelo", ex);
        }
        return naziv;
    }

    @Override
    public Resource ucitaj(String putanjaFajla) {
        if (putanjaFajla == null || putanjaFajla.isBlank()) {
            throw new NotFoundException("Fajl ne postoji");
        }
        try {
            Path putanja = korenskiFolder.resolve(putanjaFajla).normalize();
            if (!putanja.startsWith(korenskiFolder)) {
                throw new NotFoundException("Fajl ne postoji");
            }
            Resource resurs = new UrlResource(putanja.toUri());
            if (!resurs.exists() || !resurs.isReadable()) {
                throw new NotFoundException("Fajl ne postoji");
            }
            return resurs;
        } catch (java.net.MalformedURLException ex) {
            throw new NotFoundException("Fajl ne postoji");
        }
    }
}
