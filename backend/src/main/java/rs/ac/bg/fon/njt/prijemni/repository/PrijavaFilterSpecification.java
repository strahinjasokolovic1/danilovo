package rs.ac.bg.fon.njt.prijemni.repository;

import jakarta.persistence.criteria.Join;
import jakarta.persistence.criteria.Predicate;
import java.util.ArrayList;
import java.util.List;
import org.springframework.data.jpa.domain.Specification;
import rs.ac.bg.fon.njt.prijemni.domain.Prijava;
import rs.ac.bg.fon.njt.prijemni.domain.StavkaPrijave;
import rs.ac.bg.fon.njt.prijemni.domain.Termin;
import rs.ac.bg.fon.njt.prijemni.enums.StatusPrijave;
import rs.ac.bg.fon.njt.prijemni.enums.VrstaIspita;

public final class PrijavaFilterSpecification {

    public static Specification<Prijava> withFilters(StatusPrijave status, VrstaIspita vrstaIspita,
            Long idTermina, String ime, String prezime) {
        return (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();

            if (status != null) {
                predicates.add(cb.equal(root.get("status"), status));
            }

            if (vrstaIspita != null || idTermina != null) {
                Join<Prijava, StavkaPrijave> stavke = root.join("stavkePrijave", jakarta.persistence.criteria.JoinType.LEFT);
                Join<StavkaPrijave, Termin> termin = stavke.join("termin", jakarta.persistence.criteria.JoinType.LEFT);

                if (vrstaIspita != null) {
                    predicates.add(cb.equal(termin.get("vrstaIspita"), vrstaIspita));
                }
                if (idTermina != null) {
                    predicates.add(cb.equal(termin.get("idTermin"), idTermina));
                }
            }

            if (imaTekst(ime)) {
                predicates.add(cb.like(cb.lower(root.get("kandidat").get("ime")), "%" + ime.toLowerCase() + "%"));
            }
            if (imaTekst(prezime)) {
                predicates.add(cb.like(cb.lower(root.get("kandidat").get("prezime")), "%" + prezime.toLowerCase() + "%"));
            }

            query.distinct(true);
            query.orderBy(cb.desc(root.get("datumPrijave")));
            return cb.and(predicates.toArray(Predicate[]::new));
        };
    }

    private static boolean imaTekst(String vrednost) {
        return vrednost != null && !vrednost.isBlank();
    }
}
