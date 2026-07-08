package rs.ac.bg.fon.njt.prijemni.service;

import java.util.List;
import rs.ac.bg.fon.njt.prijemni.dto.NovaPrijavaDTO;
import rs.ac.bg.fon.njt.prijemni.dto.PretragaRezultatDTO;
import rs.ac.bg.fon.njt.prijemni.dto.PrijavaDTO;
import rs.ac.bg.fon.njt.prijemni.enums.StatusPrijave;
import rs.ac.bg.fon.njt.prijemni.enums.VrstaIspita;

/**
 * Apstraktni servis (ugovor biznis logike) za rad sa prijavama kandidata.
 * Definise kreiranje prijave, pregled sopstvenih prijava, otkazivanje,
 * pretragu (za administratora) i evidentiranje uplate.
 */
public interface PrijavaService {

    /**
     * Kreira novu prijavu za ulogovanog kandidata.
     * Username kandidata dolazi iz JWT-a (Authentication), nikad iz tela zahteva.
     *
     * @param novaPrijava podaci nove prijave (lista id-jeva termina)
     * @param username korisnicko ime ulogovanog kandidata iz JWT-a
     * @return kreirana prijava kao DTO (status NA_CEKANJU)
     * @throws rs.ac.bg.fon.njt.prijemni.exception.NotFoundException ako kandidat ili neki termin ne postoji
     * @throws rs.ac.bg.fon.njt.prijemni.exception.ConflictException ako se termin ponavlja ili cenovnik nije definisan
     */
    // username ulogovanog kandidata dolazi iz JWT-a (Authentication), nikad iz parametra zahteva
    PrijavaDTO dodaj(NovaPrijavaDTO novaPrijava, String username);

    /**
     * Vraca sve prijave ulogovanog kandidata.
     *
     * @param username korisnicko ime ulogovanog kandidata iz JWT-a
     * @return lista prijava kandidata kao DTO
     * @throws rs.ac.bg.fon.njt.prijemni.exception.NotFoundException ako kandidat ne postoji
     */
    List<PrijavaDTO> getMoje(String username);

    /**
     * Otkazuje sopstvenu prijavu kandidata (prelaz statusa NA_CEKANJU -> OTKAZANA).
     *
     * @param idPrijava identifikator prijave
     * @param username korisnicko ime ulogovanog kandidata (provera vlasnistva)
     * @throws rs.ac.bg.fon.njt.prijemni.exception.NotFoundException ako prijava ne postoji ili nije kandidatova
     * @throws rs.ac.bg.fon.njt.prijemni.exception.ConflictException ako prijava nije u statusu NA_CEKANJU
     */
    void otkazi(Long idPrijava, String username);

    /**
     * Pretraga prijava sa filtrima, strananjem i sortiranjem (administratorska operacija).
     *
     * @param status filter po statusu prijave (moze biti null)
     * @param vrstaIspita filter po vrsti ispita (moze biti null)
     * @param terminId filter po terminu (moze biti null)
     * @param ime filter po imenu kandidata (moze biti null)
     * @param prezime filter po prezimenu kandidata (moze biti null)
     * @param strana redni broj strane (paginacija)
     * @param velicinaStrane broj rezultata po strani
     * @param sortBy polje po kojem se sortira (datumPrijave, status, ukupnaCena; default datumPrijave)
     * @param sortDirection pravac sortiranja (ASC ili DESC; default DESC)
     * @return rezultat pretrage sa listom prijava i ukupnim brojem
     */
    PretragaRezultatDTO pretrazi(StatusPrijave status, VrstaIspita vrstaIspita, Long terminId,
            String ime, String prezime, int strana, int velicinaStrane, String sortBy, String sortDirection);

    /**
     * Evidentira uplatu za prijavu (prelaz statusa NA_CEKANJU -> PRIJAVLJEN, upisuje datum uplate).
     *
     * @param idPrijava identifikator prijave
     * @return azurirana prijava kao DTO
     * @throws rs.ac.bg.fon.njt.prijemni.exception.NotFoundException ako prijava ne postoji
     * @throws rs.ac.bg.fon.njt.prijemni.exception.ConflictException ako prijava nije u statusu NA_CEKANJU
     */
    PrijavaDTO evidentirajUplatu(Long idPrijava);
}
