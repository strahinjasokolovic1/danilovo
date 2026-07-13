package rs.ac.bg.fon.njt.prijemni.repository;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import rs.ac.bg.fon.njt.prijemni.domain.Cenovnik;
import rs.ac.bg.fon.njt.prijemni.domain.StavkaCenovnika;

/**
 * Spring Data repository za jaki objekat {@link Cenovnik}.
 *
 * Sadrzi i citanja asocijativne klase {@link StavkaCenovnika} - ona nema svoj
 * repozitorijum, pa se sve operacije nad njom obavljaju preko jakog objekta
 * (ovaj repozitorijum za citanja, EntityManager u servisu cenovnika za upise).
 */
public interface CenovnikRepository extends JpaRepository<Cenovnik, Long> {

    default List<Cenovnik> getAll() {
        return findAll();
    }

    default Cenovnik getById(Long idCenovnik) {
        return findById(idCenovnik).orElse(null);
    }

    /** Cenovnici koji vaze na dati datum, najnoviji (po datumOd) prvi. */
    @Query("SELECT c FROM Cenovnik c WHERE (c.datumOd IS NULL OR c.datumOd <= :datum) "
            + "AND (c.datumDo IS NULL OR c.datumDo >= :datum) ORDER BY c.datumOd DESC")
    List<Cenovnik> vaziNaDatum(@Param("datum") LocalDate datum);

    /**
     * Broj postojecih cenovnika ciji se period vazenja preklapa sa datim
     * intervalom [od, doDatum] (null = otvorena granica). Koristi se pri
     * kreiranju nove verzije da se ne dozvoli preklapanje perioda.
     */
    @Query("SELECT COUNT(c) FROM Cenovnik c "
            + "WHERE (:od IS NULL OR c.datumDo IS NULL OR c.datumDo >= :od) "
            + "AND (:doDatum IS NULL OR c.datumOd IS NULL OR c.datumOd <= :doDatum)")
    long brojPreklapajucih(@Param("od") LocalDate od, @Param("doDatum") LocalDate doDatum);

    /**
     * Kao {@link #brojPreklapajucih}, ali iskljucuje cenovnik sa datim id-em.
     * Koristi se pri izmeni perioda vazenja da se sam cenovnik ne racuna kao
     * preklapanje sa samim sobom.
     */
    @Query("SELECT COUNT(c) FROM Cenovnik c WHERE c.idCenovnik <> :id "
            + "AND (:od IS NULL OR c.datumDo IS NULL OR c.datumDo >= :od) "
            + "AND (:doDatum IS NULL OR c.datumOd IS NULL OR c.datumOd <= :doDatum)")
    long brojPreklapajucihOsim(@Param("od") LocalDate od, @Param("doDatum") LocalDate doDatum, @Param("id") Long id);

    /** Stavke (linije) datog cenovnika. */
    @Query("SELECT sc FROM StavkaCenovnika sc WHERE sc.id.cenovnikId = :cenovnikId")
    List<StavkaCenovnika> stavkeCenovnika(@Param("cenovnikId") Long cenovnikId);

    /** Jedna linija cenovnika po id-u cenovnika i tipa ispita (ili null). */
    @Query("SELECT sc FROM StavkaCenovnika sc WHERE sc.id.cenovnikId = :cenovnikId AND sc.id.tipIspitaId = :tipIspitaId")
    StavkaCenovnika stavka(@Param("cenovnikId") Long cenovnikId, @Param("tipIspitaId") Long tipIspitaId);

    /** Cena za tip ispita iz cenovnika koji vazi na dati datum (najnoviji prvi). */
    @Query("SELECT sc.cena FROM StavkaCenovnika sc WHERE sc.id.tipIspitaId = :tipIspitaId "
            + "AND (sc.cenovnik.datumOd IS NULL OR sc.cenovnik.datumOd <= :datum) "
            + "AND (sc.cenovnik.datumDo IS NULL OR sc.cenovnik.datumDo >= :datum) "
            + "ORDER BY sc.cenovnik.datumOd DESC")
    List<BigDecimal> cenaZaTip(@Param("tipIspitaId") Long tipIspitaId, @Param("datum") LocalDate datum);
}
