package rs.ac.bg.fon.njt.prijemni.service.impl;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import rs.ac.bg.fon.njt.prijemni.domain.Korisnik;
import rs.ac.bg.fon.njt.prijemni.domain.Prijava;
import rs.ac.bg.fon.njt.prijemni.domain.StavkaPrijave;
import rs.ac.bg.fon.njt.prijemni.domain.Termin;
import rs.ac.bg.fon.njt.prijemni.domain.TipIspita;
import rs.ac.bg.fon.njt.prijemni.dto.KorisnikDTO;
import rs.ac.bg.fon.njt.prijemni.dto.TerminDTO;
import rs.ac.bg.fon.njt.prijemni.enums.StatusPrijave;
import rs.ac.bg.fon.njt.prijemni.exception.ConflictException;
import rs.ac.bg.fon.njt.prijemni.exception.NotFoundException;
import rs.ac.bg.fon.njt.prijemni.repository.PrijavaRepository;
import rs.ac.bg.fon.njt.prijemni.repository.TerminRepository;
import rs.ac.bg.fon.njt.prijemni.repository.TipIspitaRepository;
import rs.ac.bg.fon.njt.prijemni.service.TerminService;

@Service
@Transactional
public class TerminServiceImpl implements TerminService {

    private final TerminRepository terminRepository;
    // stavke prijave (slab objekat) se citaju preko jakog objekta - repozitorijuma prijave
    private final PrijavaRepository prijavaRepository;
    private final TipIspitaRepository tipIspitaRepository;
    private final SpisakKandidataPdfGenerator spisakKandidataPdfGenerator;

    @Autowired
    public TerminServiceImpl(TerminRepository terminRepository,
            PrijavaRepository prijavaRepository,
            TipIspitaRepository tipIspitaRepository,
            SpisakKandidataPdfGenerator spisakKandidataPdfGenerator) {
        this.terminRepository = terminRepository;
        this.prijavaRepository = prijavaRepository;
        this.tipIspitaRepository = tipIspitaRepository;
        this.spisakKandidataPdfGenerator = spisakKandidataPdfGenerator;
    }

    @Override
    @Transactional(readOnly = true)
    public List<TerminDTO> getAll(Long tipIspitaId) {
        List<Termin> termini = tipIspitaId == null
                ? terminRepository.getAll()
                : terminRepository.getByTipIspita(tipIspitaId);
        List<TerminDTO> rezultat = new ArrayList<>();
        for (Termin termin : termini) {
            rezultat.add(toDTO(termin));
        }
        return rezultat;
    }

    @Override
    @Transactional(readOnly = true)
    public TerminDTO getById(Long idTermin) {
        return toDTO(pronadji(idTermin));
    }

    @Override
    public TerminDTO dodaj(TerminDTO termin) {
        Termin novi = toEntity(termin);
        novi.setIdTermin(null);
        terminRepository.save(novi);
        return toDTO(novi);
    }

    @Override
    public TerminDTO izmeni(Long idTermin, TerminDTO termin) {
        Termin postojeci = pronadji(idTermin);
        postojeci.setDatum(termin.getDatum());
        postojeci.setVremePocetka(termin.getVremePocetka());
        postojeci.setTipIspita(pronadjiTipIspita(termin.getTipIspitaId()));
        postojeci.setAdresa(termin.getAdresa());
        terminRepository.save(postojeci);
        return toDTO(postojeci);
    }

    @Override
    public void obrisi(Long idTermin) {
        pronadji(idTermin);
        if (prijavaRepository.postojiStavkaZaTermin(idTermin)) {
            throw new ConflictException("Termin sa id " + idTermin + " ima prijave i ne moze se obrisati");
        }
        terminRepository.deleteById(idTermin);
    }

    @Override
    @Transactional(readOnly = true)
    public List<KorisnikDTO> getPrijavljeneKandidate(Long idTermin) {
        pronadji(idTermin);
        List<KorisnikDTO> rezultat = new ArrayList<>();
        Set<Long> dodati = new HashSet<>();
        for (StavkaPrijave stavka : prijavaRepository.stavkeZaTermin(idTermin)) {
            Prijava prijava = stavka.getPrijava();
            Korisnik kandidat = prijava.getKandidat();
            if (prijava.getStatus() == StatusPrijave.PRIJAVLJEN && dodati.add(kandidat.getIdKorisnik())) {
                rezultat.add(new KorisnikDTO(kandidat.getIdKorisnik(), kandidat.getIme(),
                        kandidat.getPrezime(), kandidat.getEmail(), kandidat.getUsername(),
                        kandidat.getUloga()));
            }
        }
        return rezultat;
    }

    @Override
    @Transactional(readOnly = true)
    public byte[] exportPrijavljeneKandidatePdf(Long idTermin) {
        Termin termin = pronadji(idTermin);
        List<KorisnikDTO> kandidati = getPrijavljeneKandidate(idTermin);
        return spisakKandidataPdfGenerator.generisi(
                termin.getTipIspita() == null ? termin.getVrstaIspita() : termin.getTipIspita().getNaziv(),
                termin.getDatum().toString(),
                kandidati);
    }

    private Termin pronadji(Long idTermin) {
        Termin termin = terminRepository.getById(idTermin);
        if (termin == null) {
            throw new NotFoundException("Termin sa id " + idTermin + " ne postoji");
        }
        return termin;
    }

    private TipIspita pronadjiTipIspita(Long idTipIspita) {
        TipIspita tipIspita = tipIspitaRepository.getById(idTipIspita);
        if (tipIspita == null) {
            throw new NotFoundException("Tip ispita sa id " + idTipIspita + " ne postoji");
        }
        return tipIspita;
    }

    private TerminDTO toDTO(Termin termin) {
        TipIspita tip = termin.getTipIspita();
        return new TerminDTO(termin.getIdTermin(), termin.getDatum(), termin.getVremePocetka(),
                tip == null ? null : tip.getIdTipIspita(),
                tip == null ? termin.getVrstaIspita() : tip.getNaziv(),
                termin.getAdresa());
    }

    private Termin toEntity(TerminDTO dto) {
        return new Termin(dto.getIdTermin(), dto.getDatum(), dto.getVremePocetka(),
                pronadjiTipIspita(dto.getTipIspitaId()), dto.getAdresa());
    }
}
