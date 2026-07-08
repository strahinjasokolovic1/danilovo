package rs.ac.bg.fon.njt.prijemni.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import rs.ac.bg.fon.njt.prijemni.domain.Korisnik;

/**
 * Spring Data repository za entitet {@link Korisnik}.
 */
public interface KorisnikRepository extends JpaRepository<Korisnik, Long> {

    default Korisnik getById(Long idKorisnik) {
        return findById(idKorisnik).orElse(null);
    }

    default Korisnik getByUsername(String username) {
        return findByUsernameQuery(username);
    }

    default Korisnik getByEmail(String email) {
        return findByEmailQuery(email);
    }

    @Query("SELECT k FROM Korisnik k WHERE k.username = :username")
    Korisnik findByUsernameQuery(@Param("username") String username);

    @Query("SELECT k FROM Korisnik k WHERE k.email = :email")
    Korisnik findByEmailQuery(@Param("email") String email);
}
