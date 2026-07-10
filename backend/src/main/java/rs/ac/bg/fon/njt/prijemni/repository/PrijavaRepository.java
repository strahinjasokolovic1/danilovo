package rs.ac.bg.fon.njt.prijemni.repository;

import java.util.List;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import rs.ac.bg.fon.njt.prijemni.domain.Prijava;
import rs.ac.bg.fon.njt.prijemni.domain.StavkaPrijave;
import rs.ac.bg.fon.njt.prijemni.enums.StatusPrijave;

/**
 * Spring Data repository za jaki objekat {@link Prijava}.
 *
 * Sadrzi i citanja slabog objekta {@link StavkaPrijave} - stavka nema svoj
 * repozitorijum, pa se sve operacije nad njom obavljaju preko jakog objekta
 * (ovaj repozitorijum za citanja, EntityManager u servisu prijave za upise).
 */
public interface PrijavaRepository extends JpaRepository<Prijava, Long>, JpaSpecificationExecutor<Prijava> {

    default Prijava getById(Long idPrijava) {
        return findById(idPrijava).orElse(null);
    }

    default List<Prijava> getByKandidat(Long idKorisnik) {
        return findByKandidatIdOrderByDatumPrijaveDesc(idKorisnik);
    }

    @Query("SELECT p FROM Prijava p WHERE p.kandidat.idKorisnik = :idKorisnik ORDER BY p.datumPrijave DESC")
    List<Prijava> findByKandidatIdOrderByDatumPrijaveDesc(@Param("idKorisnik") Long idKorisnik);

    default Page<Prijava> pretrazi(StatusPrijave status, Long tipIspitaId, Long idTermina,
            String ime, String prezime, Pageable pageable) {
        Specification<Prijava> spec = PrijavaFilterSpecification.withFilters(status, tipIspitaId, idTermina, ime, prezime);
        return findAll(spec, pageable);
    }

    default long prebroj(StatusPrijave status, Long tipIspitaId, Long idTermina,
            String ime, String prezime) {
        Specification<Prijava> spec = PrijavaFilterSpecification.withFilters(status, tipIspitaId, idTermina, ime, prezime);
        return count(spec);
    }

    // --- citanja slabog objekta (StavkaPrijave) preko jakog objekta (Prijava) ---

    /** Stavke jedne prijave, sortirane po rednom broju. */
    @Query("SELECT s FROM StavkaPrijave s WHERE s.prijava.idPrijava = :idPrijava ORDER BY s.id.idStavka ASC")
    List<StavkaPrijave> stavkeZaPrijavu(@Param("idPrijava") Long idPrijava);

    /** Sve stavke koje ukljucuju dati termin. */
    @Query("SELECT s FROM StavkaPrijave s WHERE s.termin.idTermin = :idTermin")
    List<StavkaPrijave> stavkeZaTermin(@Param("idTermin") Long idTermin);

    /** Postoji li ijedna stavka (prijava) za dati termin. */
    @Query("SELECT COUNT(s) > 0 FROM StavkaPrijave s WHERE s.termin.idTermin = :idTermin")
    boolean postojiStavkaZaTermin(@Param("idTermin") Long idTermin);

    /** Najveci redni broj stavke u datoj prijavi (0 ako prijava nema stavki). */
    @Query("SELECT COALESCE(MAX(s.id.idStavka), 0) FROM StavkaPrijave s WHERE s.prijava.idPrijava = :idPrijava")
    long maxRedniBroj(@Param("idPrijava") Long idPrijava);

    /** Sve stavke prijava (za statistiku). */
    @Query("SELECT s FROM StavkaPrijave s")
    List<StavkaPrijave> sveStavke();
}
