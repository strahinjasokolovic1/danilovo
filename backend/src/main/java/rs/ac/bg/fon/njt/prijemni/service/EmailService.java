package rs.ac.bg.fon.njt.prijemni.service;

import rs.ac.bg.fon.njt.prijemni.domain.Korisnik;
import rs.ac.bg.fon.njt.prijemni.domain.Prijava;

/**
 * Apstraktni servis (ugovor biznis logike) za slanje e-mail poruka kandidatima.
 * Definise slanje uplatnice (naloga za uplatu) nakon uspesne prijave.
 */
public interface EmailService {

    /**
     * Salje kandidatu e-mail sa uplatnicom za datu prijavu.
     * Iznos je ukupna cena prijave, poziv na broj je id prijave, primalac je kandidat.
     *
     * @param prijava prijava za koju se salje uplatnica (iznos, poziv na broj)
     * @param kandidat kandidat kome se salje e-mail (email adresa, ime)
     */
    // salje uplatnicu (iznos, poziv na broj = id prijave, primalac) na email kandidata
    void posaljiUplatnicu(Prijava prijava, Korisnik kandidat);
}
