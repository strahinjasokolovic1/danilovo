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
import rs.ac.bg.fon.njt.prijemni.enums.StatusPrijave;
import rs.ac.bg.fon.njt.prijemni.enums.VrstaIspita;

/**
 * Spring Data repository za entitet {@link Prijava}.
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

    default Page<Prijava> pretrazi(StatusPrijave status, VrstaIspita vrstaIspita, Long idTermina,
            String ime, String prezime, Pageable pageable) {
        Specification<Prijava> spec = PrijavaFilterSpecification.withFilters(status, vrstaIspita, idTermina, ime, prezime);
        return findAll(spec, pageable);
    }

    default long prebroj(StatusPrijave status, VrstaIspita vrstaIspita, Long idTermina,
            String ime, String prezime) {
        Specification<Prijava> spec = PrijavaFilterSpecification.withFilters(status, vrstaIspita, idTermina, ime, prezime);
        return count(spec);
    }
}
