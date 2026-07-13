package rs.ac.bg.fon.njt.prijemni.service.impl;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import rs.ac.bg.fon.njt.prijemni.domain.Prijava;
import rs.ac.bg.fon.njt.prijemni.domain.StavkaPrijave;
import rs.ac.bg.fon.njt.prijemni.dto.StatistikaDTO;
import rs.ac.bg.fon.njt.prijemni.enums.StatusPrijave;
import rs.ac.bg.fon.njt.prijemni.repository.PrijavaRepository;
import rs.ac.bg.fon.njt.prijemni.service.StatistikaService;

/**
 * @Service implementacija {@link StatistikaService}.
 * Prikuplja i transformira podatke iz baze za prikaz na admin panelu (grafikoni i statistika).
 * Stavke prijave se citaju preko jakog objekta (repozitorijuma prijave).
 */
@Service
@Transactional(readOnly = true)
public class StatistikaServiceImpl implements StatistikaService {

    private final PrijavaRepository prijavaRepository;

    /**
     * Konstruktor sa injektovanjem zavisnosti (constructor injection).
     *
     * @param prijavaRepository repozitorijum prijava
     */
    @Autowired
    public StatistikaServiceImpl(PrijavaRepository prijavaRepository) {
        this.prijavaRepository = prijavaRepository;
    }

    /**
     * Prikuplja statistiku o prijavama za admin panel.
     * Metoda čita sve prijave, broji ih po različitim kriterijumima (status, vrsta ispita, termin),
     * i kumulira ukupnu uplatu za sve prijavjene (PRIJAVLJEN status) aplikacije.
     *
     * @return DTO sa svim podacima za grafikone
     */
    @Override
    public StatistikaDTO getStatistika() {
        // Učitaj sve prijave iz baze - draft prijave (U_KREIRANJU) se ne racunaju u statistiku
        List<Prijava> svePrijave = prijavaRepository.findAll().stream()
                .filter(p -> p.getStatus() != StatusPrijave.U_KREIRANJU)
                .collect(Collectors.toList());
        // Stavke prijave (slab objekat) - preko repozitorijuma jakog objekta; bez draft prijava
        List<StavkaPrijave> sveStavke = prijavaRepository.sveStavke().stream()
                .filter(sp -> sp.getPrijava().getStatus() != StatusPrijave.U_KREIRANJU)
                .collect(Collectors.toList());

        // Osnovne brojke po statusu
        long ukupnoPrijava = svePrijave.size();
        long prijavjenih = svePrijave.stream()
                .filter(p -> p.getStatus() == StatusPrijave.PRIJAVLJEN)
                .count();
        long naCekanju = svePrijave.stream()
                .filter(p -> p.getStatus() == StatusPrijave.NA_CEKANJU)
                .count();
        long otkazanih = svePrijave.stream()
                .filter(p -> p.getStatus() == StatusPrijave.OTKAZANA)
                .count();

        // Ukupna uplata (samo za prijavjene - uplačene)
        BigDecimal ukupnoUplata = svePrijave.stream()
                .filter(p -> p.getStatus() == StatusPrijave.PRIJAVLJEN)
                .map(Prijava::getUkupnaCena)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        // Broj stavki (prijava) po vrsti ispita
        Map<String, Long> prijavePoVrstiIspita = sveStavke.stream()
                .map(sp -> sp.getTermin().getTipIspita() == null
                        ? sp.getTermin().getVrstaIspita()
                        : sp.getTermin().getTipIspita().getNaziv())
                .collect(Collectors.groupingByConcurrent(String::valueOf, Collectors.counting()));

        // Broj prijava po statusu (sve statuse pokriva dinamicki)
        Map<String, Long> prijavePoStatusu = svePrijave.stream()
                .collect(Collectors.groupingByConcurrent(p -> p.getStatus().name(), Collectors.counting()));

        // Broj stavki (prijava) po terminu
        Map<Long, Long> prijavePoTerminu = sveStavke.stream()
                .map(sp -> sp.getTermin().getIdTermin())
                .collect(Collectors.groupingByConcurrent(Long::valueOf, Collectors.counting()));

        return new StatistikaDTO(
                ukupnoPrijava, prijavjenih, naCekanju, otkazanih, ukupnoUplata,
                prijavePoVrstiIspita, prijavePoStatusu, prijavePoTerminu
        );
    }
}
