package rs.ac.bg.fon.njt.prijemni.service.impl;

import java.util.ArrayList;
import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import rs.ac.bg.fon.njt.prijemni.domain.Cenovnik;
import rs.ac.bg.fon.njt.prijemni.domain.TipIspita;
import rs.ac.bg.fon.njt.prijemni.dto.TipIspitaDTO;
import rs.ac.bg.fon.njt.prijemni.exception.ConflictException;
import rs.ac.bg.fon.njt.prijemni.exception.NotFoundException;
import rs.ac.bg.fon.njt.prijemni.repository.CenovnikRepository;
import rs.ac.bg.fon.njt.prijemni.repository.TerminRepository;
import rs.ac.bg.fon.njt.prijemni.repository.TipIspitaRepository;
import rs.ac.bg.fon.njt.prijemni.service.TipIspitaService;

@Service
@Transactional
public class TipIspitaServiceImpl implements TipIspitaService {

    private final TipIspitaRepository tipIspitaRepository;
    private final CenovnikRepository cenovnikRepository;
    private final TerminRepository terminRepository;

    @Autowired
    public TipIspitaServiceImpl(TipIspitaRepository tipIspitaRepository,
            CenovnikRepository cenovnikRepository,
            TerminRepository terminRepository) {
        this.tipIspitaRepository = tipIspitaRepository;
        this.cenovnikRepository = cenovnikRepository;
        this.terminRepository = terminRepository;
    }

    @Override
    public List<TipIspitaDTO> getAll() {
        List<TipIspitaDTO> rezultat = new ArrayList<>();
        for (TipIspita tip : tipIspitaRepository.getAll()) {
            rezultat.add(toDTO(tip));
        }
        return rezultat;
    }

    @Override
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
        cenovnikRepository.save(new Cenovnik(null, novi, tipIspita.getCena()));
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

        Cenovnik stavka = cenovnikRepository.getByTipIspita(idTipIspita);
        if (stavka == null && tipIspita.getCena() != null) {
            stavka = new Cenovnik(null, postojeci, tipIspita.getCena());
        } else if (stavka != null) {
            stavka.setTipIspita(postojeci);
            if (tipIspita.getCena() != null) {
                stavka.setCena(tipIspita.getCena());
            }
        }
        if (stavka != null) {
            cenovnikRepository.save(stavka);
        }
        return toDTO(postojeci);
    }

    @Override
    public void obrisi(Long idTipIspita) {
        TipIspita tip = pronadji(idTipIspita);
        if (terminRepository.existsByTipIspita_IdTipIspita(idTipIspita)) {
            throw new ConflictException("Tip ispita ima definisane termine i ne moze se obrisati");
        }
        Cenovnik stavka = cenovnikRepository.getByTipIspita(idTipIspita);
        if (stavka != null) {
            cenovnikRepository.delete(stavka);
        }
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
        Cenovnik stavka = cenovnikRepository.getByTipIspita(tip.getIdTipIspita());
        return new TipIspitaDTO(tip.getIdTipIspita(), tip.getNaziv(), stavka == null ? null : stavka.getCena());
    }

    private String normalizujNaziv(String naziv) {
        return naziv == null ? null : naziv.trim();
    }
}
