package rs.ac.bg.fon.njt.prijemni.repository;

import java.util.List;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.repository.JpaRepository;
import rs.ac.bg.fon.njt.prijemni.domain.TipIspita;

public interface TipIspitaRepository extends JpaRepository<TipIspita, Long> {

    default List<TipIspita> getAll() {
        return findAll(Sort.by(Sort.Direction.ASC, "naziv"));
    }

    default TipIspita getById(Long idTipIspita) {
        return findById(idTipIspita).orElse(null);
    }

    TipIspita findByNazivIgnoreCase(String naziv);
}
