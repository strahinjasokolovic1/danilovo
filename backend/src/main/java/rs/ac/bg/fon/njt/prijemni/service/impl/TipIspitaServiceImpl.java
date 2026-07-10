package rs.ac.bg.fon.njt.prijemni.service.impl;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import rs.ac.bg.fon.njt.prijemni.domain.TipIspita;
import rs.ac.bg.fon.njt.prijemni.dto.TipIspitaDTO;
import rs.ac.bg.fon.njt.prijemni.exception.ConflictException;
import rs.ac.bg.fon.njt.prijemni.exception.NotFoundException;
import rs.ac.bg.fon.njt.prijemni.repository.TerminRepository;
import rs.ac.bg.fon.njt.prijemni.repository.TipIspitaRepository;
import rs.ac.bg.fon.njt.prijemni.service.CenovnikService;
import rs.ac.bg.fon.njt.prijemni.service.TipIspitaService;

/**
 * @Service implementacija {@link TipIspitaService}.
 * TipIspita je sifarnik; cena tipa se ne cuva ovde vec kao stavka vazeceg
 * cenovnika - njome se upravlja preko {@link CenovnikService} (postaviCenu /
 * cenaZa / obrisiStavkeZaTip), pa TipIspita nema direktan pristup cenovniku.
 */
@Service
@Transactional
public class TipIspitaServiceImpl implements TipIspitaService {

    private final TipIspitaRepository tipIspitaRepository;
    private final TerminRepository terminRepository;
    private final CenovnikService cenovnikService;

    @Autowired
    public TipIspitaServiceImpl(TipIspitaRepository tipIspitaRepository,
            TerminRepository terminRepository,
            CenovnikService cenovnikService) {
        this.tipIspitaRepository = tipIspitaRepository;
        this.terminRepository = terminRepository;
        this.cenovnikService = cenovnikService;
    }

    @Override
    @Transactional(readOnly = true)
    public List<TipIspitaDTO> getAll() {
        List<TipIspitaDTO> rezultat = new ArrayList<>();
        for (TipIspita tip : tipIspitaRepository.getAll()) {
            rezultat.add(toDTO(tip));
        }
        return rezultat;
    }

    @Override
    @Transactional(readOnly = true)
    public TipIspitaDTO getById(Long idTipIspita) {
        return toDTO(pronadji(idTipIspita));
    }

    @Override
    public TipIspitaDTO dodaj(TipIspitaDTO tipIspita) {
        String naziv = normalizujNaziv(tipIspita.getNaziv());
        if (tipIspitaRepository.findByNazivIgnoreCase(naziv) != null) {
            throw new ConflictException("Tip ispita '" + naziv + "' vec postoji");
        }
        if (tipIspita.getCena() == null) {
            throw new ConflictException("Cena je obavezna za novi tip ispita");
        }

        TipIspita novi = new TipIspita(null, naziv);
        tipIspitaRepository.save(novi);
        // cena se upisuje kao stavka vazeceg cenovnika (asocijativna klasa)
        cenovnikService.postaviCenu(novi.getIdTipIspita(), tipIspita.getCena());
        return toDTO(novi);
    }

    @Override
    public TipIspitaDTO izmeni(Long idTipIspita, TipIspitaDTO tipIspita) {
        TipIspita postojeci = pronadji(idTipIspita);
        String naziv = normalizujNaziv(tipIspita.getNaziv());
        TipIspita istiNaziv = tipIspitaRepository.findByNazivIgnoreCase(naziv);
        if (istiNaziv != null && !istiNaziv.getIdTipIspita().equals(idTipIspita)) {
            throw new ConflictException("Tip ispita '" + naziv + "' vec postoji");
        }

        postojeci.setNaziv(naziv);
        tipIspitaRepository.save(postojeci);
        if (tipIspita.getCena() != null) {
            cenovnikService.postaviCenu(idTipIspita, tipIspita.getCena());
        }
        return toDTO(postojeci);
    }

    @Override
    public void obrisi(Long idTipIspita) {
        TipIspita tip = pronadji(idTipIspita);
        if (terminRepository.existsByTipIspita_IdTipIspita(idTipIspita)) {
            throw new ConflictException("Tip ispita ima definisane termine i ne moze se obrisati");
        }
        cenovnikService.obrisiStavkeZaTip(idTipIspita);
        tipIspitaRepository.delete(tip);
    }

    private TipIspita pronadji(Long idTipIspita) {
        TipIspita tip = tipIspitaRepository.getById(idTipIspita);
        if (tip == null) {
            throw new NotFoundException("Tip ispita sa id " + idTipIspita + " ne postoji");
        }
        return tip;
    }

    private TipIspitaDTO toDTO(TipIspita tip) {
        return new TipIspitaDTO(tip.getIdTipIspita(), tip.getNaziv(),
                cenovnikService.cenaZa(tip.getIdTipIspita(), LocalDate.now()));
    }

    private String normalizujNaziv(String naziv) {
        return naziv == null ? null : naziv.trim();
    }
}
