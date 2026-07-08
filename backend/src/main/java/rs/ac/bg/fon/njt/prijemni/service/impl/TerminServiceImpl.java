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
import rs.ac.bg.fon.njt.prijemni.dto.KorisnikDTO;
import rs.ac.bg.fon.njt.prijemni.dto.TerminDTO;
import rs.ac.bg.fon.njt.prijemni.enums.StatusPrijave;
import rs.ac.bg.fon.njt.prijemni.enums.VrstaIspita;
import rs.ac.bg.fon.njt.prijemni.exception.ConflictException;
import rs.ac.bg.fon.njt.prijemni.exception.NotFoundException;
import rs.ac.bg.fon.njt.prijemni.repository.StavkaPrijaveRepository;
import rs.ac.bg.fon.njt.prijemni.repository.TerminRepository;
import rs.ac.bg.fon.njt.prijemni.service.TerminService;

/**
 * @Service implementacija {@link TerminService}.
 * Sadrzi biznis logiku za rad sa terminima probnog prijemnog ispita.
 * Transakcije se vode na servisnom sloju (@Transactional). Zavisnosti se
 * ubrizgavaju kroz konstruktor (constructor injection). Konverzija DTO&lt;-&gt;entitet
 * radi se u samom servisu (bez posebnog mapper paketa).
 */
@Service
@Transactional
public class TerminServiceImpl implements TerminService {

    // repozitorijum termina (CRUD nad terminima)
    private final TerminRepository terminRepository;
    // repozitorijum stavki prijave (provera vezanih prijava i dobavljanje kandidata)
    private final StavkaPrijaveRepository stavkaPrijaveRepository;
    // generator PDF-a za eksport spiska prijavljenih kandidata
    private final SpisakKandidataPdfGenerator spisakKandidataPdfGenerator;

    /**
     * Konstruktor sa injektovanjem zavisnosti (constructor injection).
     *
     * @param terminRepository repozitorijum termina
     * @param stavkaPrijaveRepository repozitorijum stavki prijave
     */
    @Autowired
    public TerminServiceImpl(TerminRepository terminRepository,
            StavkaPrijaveRepository stavkaPrijaveRepository,
            SpisakKandidataPdfGenerator spisakKandidataPdfGenerator) {
        this.terminRepository = terminRepository;
        this.stavkaPrijaveRepository = stavkaPrijaveRepository;
        this.spisakKandidataPdfGenerator = spisakKandidataPdfGenerator;
    }

    /**
     * Vraca sve termine, opciono filtrirane po vrsti ispita.
     * Ako je vrstaIspita null vraca sve termine, inace samo termine date vrste;
     * svaki entitet se konvertuje u DTO.
     *
     * @param vrstaIspita vrsta ispita za filtriranje ili null za sve termine
     * @return lista termina kao DTO
     */
    @Override
    public List<TerminDTO> getAll(VrstaIspita vrstaIspita) {
        List<Termin> termini = vrstaIspita == null
                ? terminRepository.getAll()
                : terminRepository.getByVrstaIspita(vrstaIspita);
        List<TerminDTO> rezultat = new ArrayList<>();
        for (Termin termin : termini) {
            rezultat.add(toDTO(termin));
        }
        return rezultat;
    }

    /**
     * Vraca jedan termin po identifikatoru.
     *
     * @param idTermin identifikator termina
     * @return trazeni termin kao DTO
     * @throws NotFoundException ako termin ne postoji
     */
    @Override
    public TerminDTO getById(Long idTermin) {
        return toDTO(pronadji(idTermin));
    }

    /**
     * Dodaje novi termin.
     * Id se postavlja na null jer ga dodeljuje baza, zatim se termin cuva.
     *
     * @param termin podaci novog termina
     * @return sacuvani termin kao DTO (sa dodeljenim id-jem)
     */
    @Override
    public TerminDTO dodaj(TerminDTO termin) {
        Termin novi = toEntity(termin);
        novi.setIdTermin(null); // id dodeljuje baza
        terminRepository.save(novi);
        return toDTO(novi);
    }

    /**
     * Menja postojeci termin.
     * Ucita postojeci termin, prepise datum, vreme pocetka, vrstu ispita i adresu, pa sacuva.
     *
     * @param idTermin identifikator termina koji se menja
     * @param termin novi podaci termina
     * @return izmenjeni termin kao DTO
     * @throws NotFoundException ako termin ne postoji
     */
    @Override
    public TerminDTO izmeni(Long idTermin, TerminDTO termin) {
        Termin postojeci = pronadji(idTermin);
        postojeci.setDatum(termin.getDatum());
        postojeci.setVremePocetka(termin.getVremePocetka());
        postojeci.setVrstaIspita(termin.getVrstaIspita());
        postojeci.setAdresa(termin.getAdresa());
        terminRepository.save(postojeci);
        return toDTO(postojeci);
    }

    /**
     * Brise termin.
     * Prvo proveri da termin postoji, pa da nema vezanih prijava; tek onda ga brise.
     *
     * @param idTermin identifikator termina
     * @throws NotFoundException ako termin ne postoji
     * @throws ConflictException ako termin ima vezane prijave i ne moze se obrisati
     */
    @Override
    public void obrisi(Long idTermin) {
        pronadji(idTermin);
        if (!stavkaPrijaveRepository.getByTermin(idTermin).isEmpty()) {
            throw new ConflictException("Termin sa id " + idTermin + " ima prijave i ne moze se obrisati");
        }
        terminRepository.deleteById(idTermin);
    }

    /**
     * Vraca spisak kandidata prijavljenih za dati termin.
     * Prolazi kroz stavke prijava za termin i dodaje samo kandidate ciji je status
     * prijave PRIJAVLJEN (evidentirana uplata), bez duplikata (prati se skup dodatih id-jeva).
     *
     * @param idTermin identifikator termina
     * @return lista kandidata kao DTO, bez duplikata
     * @throws NotFoundException ako termin ne postoji
     */
    @Override
    public List<KorisnikDTO> getPrijavljeneKandidate(Long idTermin) {
        pronadji(idTermin);
        List<KorisnikDTO> rezultat = new ArrayList<>();
        Set<Long> dodati = new HashSet<>();
        for (StavkaPrijave stavka : stavkaPrijaveRepository.getByTermin(idTermin)) {
            Prijava prijava = stavka.getPrijava();
            Korisnik kandidat = prijava.getKandidat();
            // na spisku su samo kandidati sa evidentiranom uplatom, bez duplikata
            if (prijava.getStatus() == StatusPrijave.PRIJAVLJEN && dodati.add(kandidat.getIdKorisnik())) {
                rezultat.add(new KorisnikDTO(kandidat.getIdKorisnik(), kandidat.getIme(),
                        kandidat.getPrezime(), kandidat.getEmail(), kandidat.getUsername(),
                        kandidat.getUloga()));
            }
        }
        return rezultat;
    }

    /**
     * Generise PDF sa spiskom prijavljenih kandidata za dati termin.
     */
    @Override
    public byte[] exportPrijavljeneKandidatePdf(Long idTermin) {
        Termin termin = pronadji(idTermin);
        List<KorisnikDTO> kandidati = getPrijavljeneKandidate(idTermin);
        return spisakKandidataPdfGenerator.generisi(
                termin.getVrstaIspita().name(),
                termin.getDatum().toString(),
                kandidati);
    }

    /**
     * Pomocna metoda: ucitava termin po id-ju ili baca izuzetak ako ne postoji.
     *
     * @param idTermin identifikator termina
     * @return pronadjeni termin (entitet)
     * @throws NotFoundException ako termin ne postoji
     */
    private Termin pronadji(Long idTermin) {
        Termin termin = terminRepository.getById(idTermin);
        if (termin == null) {
            throw new NotFoundException("Termin sa id " + idTermin + " ne postoji");
        }
        return termin;
    }

    // --- mapiranje DTO <-> entitet (kurs-stil: konverzija u servisu) ---

    /**
     * Pomocna metoda: konvertuje entitet termina u DTO.
     *
     * @param termin entitet termina
     * @return odgovarajuci DTO
     */
    private TerminDTO toDTO(Termin termin) {
        return new TerminDTO(termin.getIdTermin(), termin.getDatum(), termin.getVremePocetka(),
                termin.getVrstaIspita(), termin.getAdresa());
    }

    /**
     * Pomocna metoda: konvertuje DTO termina u entitet.
     *
     * @param dto DTO termina
     * @return odgovarajuci entitet
     */
    private Termin toEntity(TerminDTO dto) {
        return new Termin(dto.getIdTermin(), dto.getDatum(), dto.getVremePocetka(),
                dto.getVrstaIspita(), dto.getAdresa());
    }
}
