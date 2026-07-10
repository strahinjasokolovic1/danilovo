package rs.ac.bg.fon.njt.prijemni.service;

import org.springframework.core.io.Resource;

/**
 * Nosilac prilozenog dokaza o uplati pri preuzimanju: sam resurs (sadrzaj fajla),
 * originalni naziv fajla i MIME tip - da kontroler moze da postavi HTTP zaglavlja.
 */
public record DokazFajl(Resource sadrzaj, String naziv, String tip) {
}
