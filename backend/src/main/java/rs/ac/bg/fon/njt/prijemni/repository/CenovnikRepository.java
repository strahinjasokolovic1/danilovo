package rs.ac.bg.fon.njt.prijemni.repository;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import rs.ac.bg.fon.njt.prijemni.domain.Cenovnik;

/**
 * Spring Data repository za entitet {@link Cenovnik}.
 */
public interface CenovnikRepository extends JpaRepository<Cenovnik, Long> {

    default List<Cenovnik> getAll() {
        return findAll();
    }

    default Cenovnik getById(Long idCenovnik) {
        return findById(idCenovnik).orElse(null);
    }

    default Cenovnik getByTipIspita(Long tipIspitaId) {
        return findByTipIspitaQuery(tipIspitaId);
    }

    default Cenovnik getByVrstaIspita(String vrstaIspita) {
        return findByVrstaIspitaQuery(vrstaIspita);
    }

    @Query("SELECT c FROM Cenovnik c WHERE c.tipIspita.idTipIspita = :tipIspitaId")
    Cenovnik findByTipIspitaQuery(@Param("tipIspitaId") Long tipIspitaId);

    @Query("SELECT c FROM Cenovnik c WHERE c.vrstaIspita = :vrstaIspita")
    Cenovnik findByVrstaIspitaQuery(@Param("vrstaIspita") String vrstaIspita);
}
