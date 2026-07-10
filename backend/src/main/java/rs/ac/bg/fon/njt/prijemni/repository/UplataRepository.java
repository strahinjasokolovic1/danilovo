package rs.ac.bg.fon.njt.prijemni.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import rs.ac.bg.fon.njt.prijemni.domain.Uplata;

/**
 * Spring Data repository za entitet {@link Uplata} (dokaz o uplati).
 */
public interface UplataRepository extends JpaRepository<Uplata, Long> {

    default Uplata getById(Long idUplata) {
        return findById(idUplata).orElse(null);
    }

    /** Uplata (dokaz) prilozena uz datu prijavu - najvise jedna po prijavi (ili null). */
    @Query("SELECT u FROM Uplata u WHERE u.prijava.idPrijava = :prijavaId")
    Uplata zaPrijavu(@Param("prijavaId") Long prijavaId);
}
