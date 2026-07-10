package rs.ac.bg.fon.njt.prijemni.service;

import java.util.List;
import org.springframework.web.multipart.MultipartFile;
import rs.ac.bg.fon.njt.prijemni.dto.NovaPrijavaDTO;
import rs.ac.bg.fon.njt.prijemni.dto.PretragaRezultatDTO;
import rs.ac.bg.fon.njt.prijemni.dto.PrijavaDTO;
import rs.ac.bg.fon.njt.prijemni.enums.StatusPrijave;

/**
 * Apstraktni servis (ugovor biznis logike) za rad sa prijavama kandidata.
 * Pored jednokoracnog kreiranja, definise i "draft" tok (kreiranje prijave u
 * statusu U_KREIRANJU, dodavanje/uklanjanje stavki, finalizovanje), prilaganje
 * dokaza o uplati (kandidat), preuzimanje dokaza i administratorsko odobravanje
 * ili odbijanje. Stavkama prijave (slab objekat) upravlja se iskljucivo ovde,
 * preko jakog objekta (Prijave) - stavka nema svoj repozitorijum.
 */
public interface PrijavaService {

    /**
     * Jednokoracno kreiranje prijave: interno kreira draft, doda sve stavke po
     * listi termina i finalizuje prijavu (status NA_CEKANJU).
     *
     * @param novaPrijava podaci nove prijave (lista id-jeva termina)
     * @param username korisnicko ime ulogovanog kandidata iz JWT-a
     * @return kreirana i finalizovana prijava kao DTO
     */
    PrijavaDTO dodaj(NovaPrijavaDTO novaPrijava, String username);

    /**
     * Kreira praznu prijavu u statusu U_KREIRANJU (draft) za ulogovanog kandidata.
     *
     * @param username korisnicko ime ulogovanog kandidata
     * @return kreirana draft prijava kao DTO
     */
    PrijavaDTO kreirajDraft(String username);

    /**
     * Dodaje stavku (termin) u prijavu koja je u kreiranju; cena se snapshotuje
     * iz vazeceg cenovnika, a redni broj stavke dodeljuje sistem.
     *
     * @param idPrijava identifikator prijave
     * @param terminId identifikator termina
     * @param username korisnicko ime kandidata (provera vlasnistva)
     * @return azurirana prijava kao DTO
     */
    PrijavaDTO dodajStavku(Long idPrijava, Long terminId, String username);

    /**
     * Uklanja stavku (po rednom broju) iz prijave koja je u kreiranju.
     *
     * @param idPrijava identifikator prijave
     * @param redniBroj redni broj stavke unutar prijave
     * @param username korisnicko ime kandidata (provera vlasnistva)
     * @return azurirana prijava kao DTO
     */
    PrijavaDTO ukloniStavku(Long idPrijava, Long redniBroj, String username);

    /**
     * Finalizuje prijavu (U_KREIRANJU -&gt; NA_CEKANJU); zahteva bar jednu stavku
     * i salje e-mail uplatnicu.
     *
     * @param idPrijava identifikator prijave
     * @param username korisnicko ime kandidata (provera vlasnistva)
     * @return finalizovana prijava kao DTO
     */
    PrijavaDTO finalizuj(Long idPrijava, String username);

    /**
     * Vraca sve prijave ulogovanog kandidata.
     *
     * @param username korisnicko ime ulogovanog kandidata iz JWT-a
     * @return lista prijava kandidata kao DTO
     */
    List<PrijavaDTO> getMoje(String username);

    /**
     * Vraca jednu sopstvenu prijavu kandidata po id-u (npr. za nastavak drafta).
     *
     * @param idPrijava identifikator prijave
     * @param username korisnicko ime ulogovanog kandidata (provera vlasnistva)
     * @return prijava kao DTO
     */
    PrijavaDTO getPrijava(Long idPrijava, String username);

    /**
     * Uklanja sopstvenu prijavu kandidata. Draft (U_KREIRANJU) se brise trajno
     * zajedno sa svojim stavkama; finalizovana prijava koja ceka uplatu
     * (NA_CEKANJU) se prevodi u OTKAZANA.
     *
     * @param idPrijava identifikator prijave
     * @param username korisnicko ime ulogovanog kandidata (provera vlasnistva)
     */
    void otkazi(Long idPrijava, String username);

    /**
     * Pretraga prijava sa filtrima, strananjem i sortiranjem (administratorska operacija).
     */
    PretragaRezultatDTO pretrazi(StatusPrijave status, Long tipIspitaId, Long terminId,
            String ime, String prezime, int strana, int velicinaStrane, String sortBy, String sortDirection);

    /**
     * Prilaze dokaz o uplati (fajl + naziv banke) uz prijavu (NA_CEKANJU -&gt; NA_PROVERI).
     *
     * @param idPrijava identifikator prijave
     * @param dokaz prilozeni fajl (dokument ili slika)
     * @param nazivBanke naziv banke iz koje je izvrsena uplata
     * @param username korisnicko ime kandidata (provera vlasnistva)
     * @return azurirana prijava kao DTO
     */
    PrijavaDTO priloziUplatu(Long idPrijava, MultipartFile dokaz, String nazivBanke, String username);

    /**
     * Preuzima prilozeni dokaz o uplati (fajl) za prijavu. Dozvoljeno administratoru
     * ili vlasniku prijave.
     *
     * @param idPrijava identifikator prijave
     * @param username korisnicko ime ulogovanog korisnika
     * @param administrator da li je ulogovani korisnik administrator
     * @return nosilac fajla (resurs + naziv + tip)
     */
    DokazFajl preuzmiDokaz(Long idPrijava, String username, boolean administrator);

    /**
     * Administrator odobrava prilozenu uplatu (NA_PROVERI -&gt; PRIJAVLJEN).
     *
     * @param idPrijava identifikator prijave
     * @return azurirana prijava kao DTO
     */
    PrijavaDTO odobri(Long idPrijava);

    /**
     * Administrator odbija prilozenu uplatu (NA_PROVERI -&gt; ODBIJENA, konacno).
     *
     * @param idPrijava identifikator prijave
     * @return azurirana prijava kao DTO
     */
    PrijavaDTO odbij(Long idPrijava);
}
