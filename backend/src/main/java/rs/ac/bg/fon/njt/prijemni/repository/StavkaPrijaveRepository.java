package rs.ac.bg.fon.njt.prijemni.repository;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import rs.ac.bg.fon.njt.prijemni.domain.StavkaPrijave;

/**
 * Spring Data repository za entitet {@link StavkaPrijave}.
 */
public interface StavkaPrijaveRepository extends JpaRepository<StavkaPrijave, Long> {

    default List<StavkaPrijave> getByPrijava(Long idPrijava) {
        return findByPrijavaQuery(idPrijava);
    }

    default List<StavkaPrijave> getByTermin(Long idTermin) {
        return findByTerminQuery(idTermin);
    }

    @Query("SELECT s FROM StavkaPrijave s WHERE s.prijava.idPrijava = :idPrijava")
    List<StavkaPrijave> findByPrijavaQuery(@Param("idPrijava") Long idPrijava);

    @Query("SELECT s FROM StavkaPrijave s WHERE s.termin.idTermin = :idTermin")
    List<StavkaPrijave> findByTerminQuery(@Param("idTermin") Long idTermin);
}
