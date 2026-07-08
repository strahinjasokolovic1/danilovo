package rs.ac.bg.fon.njt.prijemni.service;

import java.util.List;
import rs.ac.bg.fon.njt.prijemni.dto.CenovnikDTO;

/**
 * Apstraktni servis (ugovor biznis logike) za rad sa cenovnikom.
 * Definise citanje svih stavki cenovnika i izmenu cene stavke.
 */
public interface CenovnikService {

    /**
     * Vraca sve stavke cenovnika.
     *
     * @return lista stavki cenovnika kao DTO
     */
    List<CenovnikDTO> getAll();

    /**
     * Menja cenu jedne stavke cenovnika (vrsta ispita je fiksna po stavci).
     *
     * @param idCenovnik identifikator stavke cenovnika
     * @param cenovnik novi podaci (koristi se samo cena)
     * @return izmenjena stavka kao DTO
     * @throws rs.ac.bg.fon.njt.prijemni.exception.NotFoundException ako stavka ne postoji
     */
    CenovnikDTO izmeni(Long idCenovnik, CenovnikDTO cenovnik);
}
