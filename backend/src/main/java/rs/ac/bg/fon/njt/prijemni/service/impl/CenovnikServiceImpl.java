package rs.ac.bg.fon.njt.prijemni.service.impl;

import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import rs.ac.bg.fon.njt.prijemni.domain.Cenovnik;
import rs.ac.bg.fon.njt.prijemni.domain.StavkaCenovnika;
import rs.ac.bg.fon.njt.prijemni.domain.TipIspita;
import rs.ac.bg.fon.njt.prijemni.dto.CenovnikDTO;
import rs.ac.bg.fon.njt.prijemni.dto.StavkaCenovnikaDTO;
import rs.ac.bg.fon.njt.prijemni.exception.ConflictException;
import rs.ac.bg.fon.njt.prijemni.exception.NotFoundException;
import rs.ac.bg.fon.njt.prijemni.id.StavkaCenovnikaId;
import rs.ac.bg.fon.njt.prijemni.repository.CenovnikRepository;
import rs.ac.bg.fon.njt.prijemni.repository.TipIspitaRepository;
import rs.ac.bg.fon.njt.prijemni.service.CenovnikService;

/**
 * @Service implementacija {@link CenovnikService}.
 * Cenovnik je jaki objekat, a StavkaCenovnika (cena po tipu ispita) je
 * asocijativna klasa bez sopstvenog repozitorijuma: citanja idu preko
 * {@link CenovnikRepository}, a upisi preko {@link EntityManager}-a u ovom
 * servisu (jakom objektu). Transakcije su na servisnom sloju.
 */
@Service
@Transactional
public class CenovnikServiceImpl implements CenovnikService {

    private final CenovnikRepository cenovnikRepository;
    private final TipIspitaRepository tipIspitaRepository;
    // persistence context za upise nad asocijativnom klasom StavkaCenovnika
    @PersistenceContext
    private EntityManager em;

    @Autowired
    public CenovnikServiceImpl(CenovnikRepository cenovnikRepository, TipIspitaRepository tipIspitaRepository) {
        this.cenovnikRepository = cenovnikRepository;
        this.tipIspitaRepository = tipIspitaRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public List<CenovnikDTO> getAll() {
        List<CenovnikDTO> rezultat = new ArrayList<>();
        for (Cenovnik cenovnik : cenovnikRepository.getAll()) {
            rezultat.add(toDTO(cenovnik));
        }
        return rezultat;
    }

    @Override
    public CenovnikDTO kreiraj(CenovnikDTO dto) {
        if (dto.getStavke() == null || dto.getStavke().isEmpty()) {
            throw new ConflictException("Cenovnik mora imati bar jednu stavku (cenu po tipu ispita)");
        }
        if (dto.getDatumOd() != null && dto.getDatumDo() != null
                && dto.getDatumDo().isBefore(dto.getDatumOd())) {
            throw new ConflictException("Datum 'važi do' ne sme biti pre datuma 'važi od'");
        }
        // ne dozvoljavamo preklapanje perioda sa postojecim cenovnikom
        if (cenovnikRepository.brojPreklapajucih(dto.getDatumOd(), dto.getDatumDo()) > 0) {
            throw new ConflictException("Period važenja se preklapa sa postojećim cenovnikom");
        }
        // nova verzija cenovnika: novi red + nove stavke
        Cenovnik cenovnik = new Cenovnik(null, dto.getDatumOd(), dto.getDatumDo());
        cenovnikRepository.save(cenovnik);
        for (StavkaCenovnikaDTO s : dto.getStavke()) {
            if (s.getTipIspitaId() != null && s.getCena() != null) {
                upsertStavka(cenovnik, s.getTipIspitaId(), s.getCena());
            }
        }
        return toDTO(cenovnik);
    }

    @Override
    public CenovnikDTO izmeni(Long idCenovnik, CenovnikDTO dto) {
        Cenovnik cenovnik = cenovnikRepository.getById(idCenovnik);
        if (cenovnik == null) {
            throw new NotFoundException("Cenovnik sa id " + idCenovnik + " ne postoji");
        }
        if (jeVazeci(cenovnik)) {
            throw new ConflictException("Važeći cenovnik se ne može menjati");
        }
        if (dto.getDatumOd() != null && dto.getDatumDo() != null
                && dto.getDatumDo().isBefore(dto.getDatumOd())) {
            throw new ConflictException("Datum 'važi do' ne sme biti pre datuma 'važi od'");
        }
        // novi period ne sme da se preklapa sa nekim drugim cenovnikom (osim samog sebe)
        if (cenovnikRepository.brojPreklapajucihOsim(dto.getDatumOd(), dto.getDatumDo(), idCenovnik) > 0) {
            throw new ConflictException("Period važenja se preklapa sa postojećim cenovnikom");
        }
        cenovnik.setDatumOd(dto.getDatumOd());
        cenovnik.setDatumDo(dto.getDatumDo());
        cenovnikRepository.save(cenovnik);
        if (dto.getStavke() != null) {
            for (StavkaCenovnikaDTO s : dto.getStavke()) {
                if (s.getTipIspitaId() != null && s.getCena() != null) {
                    upsertStavka(cenovnik, s.getTipIspitaId(), s.getCena());
                }
            }
        }
        return toDTO(cenovnik);
    }

    @Override
    public void obrisi(Long idCenovnik) {
        Cenovnik cenovnik = cenovnikRepository.getById(idCenovnik);
        if (cenovnik == null) {
            throw new NotFoundException("Cenovnik sa id " + idCenovnik + " ne postoji");
        }
        if (jeVazeci(cenovnik)) {
            throw new ConflictException("Važeći cenovnik se ne može obrisati");
        }
        // prvo stavke (asocijativna klasa bez repozitorijuma) preko EntityManager-a,
        // pa onda sam cenovnik - da se ispuni FK stavkacenovnika -> cenovnik
        em.createQuery("DELETE FROM StavkaCenovnika sc WHERE sc.id.cenovnikId = :c")
                .setParameter("c", idCenovnik)
                .executeUpdate();
        cenovnikRepository.delete(cenovnik);
    }

    @Override
    @Transactional(readOnly = true)
    public BigDecimal cenaZa(Long tipIspitaId, LocalDate datum) {
        List<BigDecimal> cene = cenovnikRepository.cenaZaTip(tipIspitaId, datum);
        return cene.isEmpty() ? null : cene.get(0);
    }

    @Override
    public void postaviCenu(Long tipIspitaId, BigDecimal cena) {
        Cenovnik cenovnik = obezbediVazeciCenovnik();
        upsertStavka(cenovnik, tipIspitaId, cena);
    }

    @Override
    public void obrisiStavkeZaTip(Long tipIspitaId) {
        em.createQuery("DELETE FROM StavkaCenovnika sc WHERE sc.id.tipIspitaId = :tip")
                .setParameter("tip", tipIspitaId)
                .executeUpdate();
    }

    // upsert linije cenovnika (cena za tip): citanje preko repozitorijuma, upis preko EntityManager-a
    private void upsertStavka(Cenovnik cenovnik, Long tipIspitaId, BigDecimal cena) {
        StavkaCenovnika postojeca = cenovnikRepository.stavka(cenovnik.getIdCenovnik(), tipIspitaId);
        if (postojeca != null) {
            // ucitana u tekucoj transakciji - dirty checking cuva izmenu cene
            postojeca.setCena(cena);
            return;
        }
        TipIspita tip = tipIspitaRepository.getById(tipIspitaId);
        if (tip == null) {
            throw new NotFoundException("Tip ispita sa id " + tipIspitaId + " ne postoji");
        }
        StavkaCenovnika nova = new StavkaCenovnika(
                new StavkaCenovnikaId(cenovnik.getIdCenovnik(), tipIspitaId), cenovnik, tip, cena);
        em.persist(nova);
    }

    // da li cenovnik vazi danas (datumOd <= danas <= datumDo, null = otvorena granica)
    private boolean jeVazeci(Cenovnik cenovnik) {
        LocalDate danas = LocalDate.now();
        boolean odOk = cenovnik.getDatumOd() == null || !cenovnik.getDatumOd().isAfter(danas);
        boolean doOk = cenovnik.getDatumDo() == null || !cenovnik.getDatumDo().isBefore(danas);
        return odOk && doOk;
    }

    // vraca cenovnik koji vazi danas; ako nijedan ne postoji, kreira ga (otvorenog kraja)
    private Cenovnik obezbediVazeciCenovnik() {
        List<Cenovnik> vazeci = cenovnikRepository.vaziNaDatum(LocalDate.now());
        if (!vazeci.isEmpty()) {
            return vazeci.get(0);
        }
        Cenovnik novi = new Cenovnik(null, LocalDate.now(), null);
        cenovnikRepository.save(novi);
        return novi;
    }

    private CenovnikDTO toDTO(Cenovnik cenovnik) {
        List<StavkaCenovnikaDTO> stavke = new ArrayList<>();
        for (StavkaCenovnika sc : cenovnikRepository.stavkeCenovnika(cenovnik.getIdCenovnik())) {
            stavke.add(new StavkaCenovnikaDTO(sc.getTipIspita().getIdTipIspita(),
                    sc.getTipIspita().getNaziv(), sc.getCena()));
        }
        return new CenovnikDTO(cenovnik.getIdCenovnik(), cenovnik.getDatumOd(), cenovnik.getDatumDo(), stavke);
    }
}
