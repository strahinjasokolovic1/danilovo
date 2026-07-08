package rs.ac.bg.fon.njt.prijemni.repository;

import java.util.List;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import rs.ac.bg.fon.njt.prijemni.domain.Termin;
import rs.ac.bg.fon.njt.prijemni.enums.VrstaIspita;

/**
 * Spring Data repository za entitet {@link Termin}.
 */
public interface TerminRepository extends JpaRepository<Termin, Long> {

    default List<Termin> getAll() {
        return findAll(Sort.by(Sort.Direction.ASC, "datum").and(Sort.by(Sort.Direction.ASC, "vremePocetka")));
    }

    default List<Termin> getByVrstaIspita(VrstaIspita vrstaIspita) {
        return findByVrstaIspitaQuery(vrstaIspita);
    }

    default Termin getById(Long idTermin) {
        return findById(idTermin).orElse(null);
    }

    @Query("SELECT t FROM Termin t WHERE t.vrstaIspita = :vrstaIspita ORDER BY t.datum ASC, t.vremePocetka ASC")
    List<Termin> findByVrstaIspitaQuery(@Param("vrstaIspita") VrstaIspita vrstaIspita);
}
