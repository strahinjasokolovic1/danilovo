package rs.ac.bg.fon.njt.prijemni.repository;

import java.util.List;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import rs.ac.bg.fon.njt.prijemni.domain.Termin;

/**
 * Spring Data repository za entitet {@link Termin}.
 */
public interface TerminRepository extends JpaRepository<Termin, Long> {

    default List<Termin> getAll() {
        return findAll(Sort.by(Sort.Direction.ASC, "datum").and(Sort.by(Sort.Direction.ASC, "vremePocetka")));
    }

    default List<Termin> getByTipIspita(Long tipIspitaId) {
        return findByTipIspitaQuery(tipIspitaId);
    }

    default Termin getById(Long idTermin) {
        return findById(idTermin).orElse(null);
    }

    boolean existsByTipIspita_IdTipIspita(Long tipIspitaId);

    @Query("SELECT t FROM Termin t WHERE t.tipIspita.idTipIspita = :tipIspitaId ORDER BY t.datum ASC, t.vremePocetka ASC")
    List<Termin> findByTipIspitaQuery(@Param("tipIspitaId") Long tipIspitaId);
}
