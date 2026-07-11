package rs.ac.bg.fon.njt.prijemni.repository;

import jakarta.persistence.criteria.Predicate;
import jakarta.persistence.criteria.Root;
import jakarta.persistence.criteria.Subquery;
import java.util.ArrayList;
import java.util.List;
import org.springframework.data.jpa.domain.Specification;
import rs.ac.bg.fon.njt.prijemni.domain.Prijava;
import rs.ac.bg.fon.njt.prijemni.domain.StavkaPrijave;
import rs.ac.bg.fon.njt.prijemni.enums.StatusPrijave;

/**
 * Kriterijumi pretrage prijava. Posto Prijava vise ne drzi @OneToMany kolekciju
 * stavki, filtriranje po tipu ispita / terminu se radi korelisanim EXISTS
 * subquery-jem nad slabim objektom {@link StavkaPrijave} (bez join-a na kolekciju).
 */
public final class PrijavaFilterSpecification {

    private PrijavaFilterSpecification() {
    }

    public static Specification<Prijava> withFilters(StatusPrijave status, Long tipIspitaId,
            Long idTermina, String ime, String prezime) {
        return (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();

            // draftovi (U_KREIRANJU) su radna verzija kandidata i ne prikazuju se
            // administratoru; iskljucujemo ih uvek, bez obzira na trazeni status
            predicates.add(cb.notEqual(root.get("status"), StatusPrijave.U_KREIRANJU));

            if (status != null) {
                predicates.add(cb.equal(root.get("status"), status));
            }

            // filtriranje po tipu ispita / terminu: postoji li stavka te prijave koja ih zadovoljava
            if (tipIspitaId != null || idTermina != null) {
                Subquery<Long> podupit = query.subquery(Long.class);
                Root<StavkaPrijave> stavka = podupit.from(StavkaPrijave.class);
                podupit.select(cb.literal(1L));

                List<Predicate> uslovi = new ArrayList<>();
                // korelacija sa spoljnom prijavom
                uslovi.add(cb.equal(stavka.get("prijava").get("idPrijava"), root.get("idPrijava")));
                if (tipIspitaId != null) {
                    uslovi.add(cb.equal(stavka.get("termin").get("tipIspita").get("idTipIspita"), tipIspitaId));
                }
                if (idTermina != null) {
                    uslovi.add(cb.equal(stavka.get("termin").get("idTermin"), idTermina));
                }
                podupit.where(uslovi.toArray(Predicate[]::new));
                predicates.add(cb.exists(podupit));
            }

            if (imaTekst(ime)) {
                predicates.add(cb.like(cb.lower(root.get("kandidat").get("ime")), "%" + ime.toLowerCase() + "%"));
            }
            if (imaTekst(prezime)) {
                predicates.add(cb.like(cb.lower(root.get("kandidat").get("prezime")), "%" + prezime.toLowerCase() + "%"));
            }

            return cb.and(predicates.toArray(Predicate[]::new));
        };
    }

    private static boolean imaTekst(String vrednost) {
        return vrednost != null && !vrednost.isBlank();
    }
}
