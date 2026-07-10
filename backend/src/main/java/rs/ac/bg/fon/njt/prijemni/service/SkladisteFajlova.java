package rs.ac.bg.fon.njt.prijemni.service;

import org.springframework.core.io.Resource;
import org.springframework.web.multipart.MultipartFile;

/**
 * Apstraktni servis za skladistenje prilozenih fajlova (dokaza o uplati) na disku.
 * U bazi se cuva samo putanja (naziv) fajla; sam sadrzaj je na fajl sistemu.
 */
public interface SkladisteFajlova {

    /**
     * Cuva prilozeni fajl na disk i vraca relativnu putanju (naziv) sacuvanog fajla.
     * Naziv fajla generise sistem (ne veruje se klijentskom nazivu). Dozvoljeni su
     * samo PDF i slike (PNG/JPG).
     *
     * @param fajl prilozeni multipart fajl
     * @param idPrijava id prijave (koristi se u generisanom nazivu fajla)
     * @return relativna putanja (naziv) sacuvanog fajla
     * @throws rs.ac.bg.fon.njt.prijemni.exception.ConflictException ako je fajl prazan ili nedozvoljenog tipa
     */
    String sacuvaj(MultipartFile fajl, Long idPrijava);

    /**
     * Ucitava ranije sacuvani fajl kao resurs (za preuzimanje/prikaz).
     *
     * @param putanjaFajla relativna putanja (naziv) fajla
     * @return resurs sa sadrzajem fajla
     * @throws rs.ac.bg.fon.njt.prijemni.exception.NotFoundException ako fajl ne postoji
     */
    Resource ucitaj(String putanjaFajla);
}
