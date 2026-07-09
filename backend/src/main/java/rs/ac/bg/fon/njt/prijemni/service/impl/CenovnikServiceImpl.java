package rs.ac.bg.fon.njt.prijemni.service.impl;

import java.util.ArrayList;
import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import rs.ac.bg.fon.njt.prijemni.domain.Cenovnik;
import rs.ac.bg.fon.njt.prijemni.dto.CenovnikDTO;
import rs.ac.bg.fon.njt.prijemni.exception.NotFoundException;
import rs.ac.bg.fon.njt.prijemni.repository.CenovnikRepository;
import rs.ac.bg.fon.njt.prijemni.service.CenovnikService;

/**
 * @Service implementacija {@link CenovnikService}.
 * Sadrzi biznis logiku za citanje i izmenu cenovnika.
 * Transakcije se vode na servisnom sloju (@Transactional). Zavisnosti se
 * ubrizgavaju kroz konstruktor (constructor injection). Konverzija DTO&lt;-&gt;entitet
 * radi se u samom servisu (bez posebnog mapper paketa).
 */
@Service
@Transactional
public class CenovnikServiceImpl implements CenovnikService {

    // repozitorijum cenovnika (citanje/cuvanje stavki cenovnika)
    private final CenovnikRepository cenovnikRepository;

    /**
     * Konstruktor sa injektovanjem zavisnosti (constructor injection).
     *
     * @param cenovnikRepository repozitorijum cenovnika
     */
    @Autowired
    public CenovnikServiceImpl(CenovnikRepository cenovnikRepository) {
        this.cenovnikRepository = cenovnikRepository;
    }

    /**
     * Vraca sve stavke cenovnika, konvertovane u DTO.
     *
     * @return lista stavki cenovnika kao DTO
     */
    @Override
    public List<CenovnikDTO> getAll() {
        List<CenovnikDTO> rezultat = new ArrayList<>();
        for (Cenovnik stavka : cenovnikRepository.getAll()) {
            rezultat.add(toDTO(stavka));
        }
        return rezultat;
    }

    /**
     * Menja cenu jedne stavke cenovnika.
     * Ucita stavku po id-ju; ako ne postoji baca izuzetak. Menja se samo cena
     * (vrsta ispita je fiksna po stavci), pa se stavka cuva.
     *
     * @param idCenovnik identifikator stavke cenovnika
     * @param cenovnik novi podaci (koristi se samo cena)
     * @return izmenjena stavka kao DTO
     * @throws NotFoundException ako stavka cenovnika ne postoji
     */
    @Override
    public CenovnikDTO izmeni(Long idCenovnik, CenovnikDTO cenovnik) {
        Cenovnik stavka = cenovnikRepository.getById(idCenovnik);
        if (stavka == null) {
            throw new NotFoundException("Stavka cenovnika sa id " + idCenovnik + " ne postoji");
        }
        // menja se samo cena - vrsta ispita je fiksna po stavci
        stavka.setCena(cenovnik.getCena());
        cenovnikRepository.save(stavka);
        return toDTO(stavka);
    }

    /**
     * Pomocna metoda: konvertuje entitet cenovnika u DTO.
     *
     * @param cenovnik entitet stavke cenovnika
     * @return odgovarajuci DTO
     */
    private CenovnikDTO toDTO(Cenovnik cenovnik) {
        return new CenovnikDTO(cenovnik.getIdCenovnik(),
                cenovnik.getTipIspita() == null ? null : cenovnik.getTipIspita().getIdTipIspita(),
                cenovnik.getTipIspita() == null ? cenovnik.getVrstaIspita() : cenovnik.getTipIspita().getNaziv(),
                cenovnik.getCena());
    }
}
