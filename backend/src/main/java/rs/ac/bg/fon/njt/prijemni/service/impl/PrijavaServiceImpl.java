package rs.ac.bg.fon.njt.prijemni.service.impl;

import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.Resource;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;
import rs.ac.bg.fon.njt.prijemni.domain.Korisnik;
import rs.ac.bg.fon.njt.prijemni.domain.Prijava;
import rs.ac.bg.fon.njt.prijemni.domain.StavkaPrijave;
import rs.ac.bg.fon.njt.prijemni.domain.Termin;
import rs.ac.bg.fon.njt.prijemni.domain.Uplata;
import rs.ac.bg.fon.njt.prijemni.dto.KorisnikDTO;
import rs.ac.bg.fon.njt.prijemni.dto.NovaPrijavaDTO;
import rs.ac.bg.fon.njt.prijemni.dto.PretragaRezultatDTO;
import rs.ac.bg.fon.njt.prijemni.dto.PrijavaDTO;
import rs.ac.bg.fon.njt.prijemni.dto.StavkaPrijaveDTO;
import rs.ac.bg.fon.njt.prijemni.dto.TerminDTO;
import rs.ac.bg.fon.njt.prijemni.dto.UplataDTO;
import rs.ac.bg.fon.njt.prijemni.enums.StatusPrijave;
import rs.ac.bg.fon.njt.prijemni.enums.StatusUplate;
import rs.ac.bg.fon.njt.prijemni.exception.ConflictException;
import rs.ac.bg.fon.njt.prijemni.exception.NotFoundException;
import rs.ac.bg.fon.njt.prijemni.id.StavkaPrijaveId;
import rs.ac.bg.fon.njt.prijemni.repository.KorisnikRepository;
import rs.ac.bg.fon.njt.prijemni.repository.PrijavaRepository;
import rs.ac.bg.fon.njt.prijemni.repository.TerminRepository;
import rs.ac.bg.fon.njt.prijemni.repository.UplataRepository;
import rs.ac.bg.fon.njt.prijemni.service.CenovnikService;
import rs.ac.bg.fon.njt.prijemni.service.DokazFajl;
import rs.ac.bg.fon.njt.prijemni.service.EmailService;
import rs.ac.bg.fon.njt.prijemni.service.PrijavaService;
import rs.ac.bg.fon.njt.prijemni.service.SkladisteFajlova;

/**
 * @Service implementacija {@link PrijavaService} - srce biznis logike projekta.
 * Vodi kompletan tok prijave: draft (U_KREIRANJU) sa dodavanjem/uklanjanjem
 * stavki (snapshot cene iz vazeceg cenovnika), finalizovanje (NA_CEKANJU),
 * prilaganje dokaza o uplati (NA_PROVERI), pa administratorsko odobravanje
 * (PRIJAVLJEN) ili odbijanje (ODBIJENA). Stavka prijave je slab objekat bez
 * repozitorijuma: citanja idu preko {@link PrijavaRepository}, a upisi preko
 * {@link EntityManager}-a - sve preko jakog objekta (Prijave).
 */
@Service
@Transactional
public class PrijavaServiceImpl implements PrijavaService {

    private static final Logger log = LoggerFactory.getLogger(PrijavaServiceImpl.class);

    private final PrijavaRepository prijavaRepository;
    private final TerminRepository terminRepository;
    private final KorisnikRepository korisnikRepository;
    private final UplataRepository uplataRepository;
    private final CenovnikService cenovnikService;
    private final SkladisteFajlova skladisteFajlova;
    private final EmailService emailService;
    // persistence context za upise nad slabim objektom StavkaPrijave
    @PersistenceContext
    private EntityManager em;

    @Autowired
    public PrijavaServiceImpl(PrijavaRepository prijavaRepository,
            TerminRepository terminRepository,
            KorisnikRepository korisnikRepository,
            UplataRepository uplataRepository,
            CenovnikService cenovnikService,
            SkladisteFajlova skladisteFajlova,
            EmailService emailService) {
        this.prijavaRepository = prijavaRepository;
        this.terminRepository = terminRepository;
        this.korisnikRepository = korisnikRepository;
        this.uplataRepository = uplataRepository;
        this.cenovnikService = cenovnikService;
        this.skladisteFajlova = skladisteFajlova;
        this.emailService = emailService;
    }

    // --- jednokoracno kreiranje (interno gradi draft, doda stavke, finalizuje) ---

    @Override
    public PrijavaDTO dodaj(NovaPrijavaDTO novaPrijava, String username) {
        PrijavaDTO draft = kreirajDraft(username);
        Long idPrijava = draft.getIdPrijava();
        for (Long terminId : novaPrijava.getTerminIdList()) {
            dodajStavku(idPrijava, terminId, username);
        }
        return finalizuj(idPrijava, username);
    }

    // --- draft tok ---

    @Override
    public PrijavaDTO kreirajDraft(String username) {
        Korisnik kandidat = pronadjiKandidata(username);
        Prijava prijava = new Prijava(null, kandidat, LocalDateTime.now(), BigDecimal.ZERO,
                StatusPrijave.U_KREIRANJU, null);
        prijavaRepository.save(prijava);
        return toDTO(prijava, new ArrayList<>());
    }

    @Override
    public PrijavaDTO dodajStavku(Long idPrijava, Long terminId, String username) {
        Prijava prijava = pronadjiSvojuPrijavu(idPrijava, username);
        if (prijava.getStatus() != StatusPrijave.U_KREIRANJU) {
            throw new ConflictException("Stavke se mogu dodavati samo dok je prijava u kreiranju");
        }
        Termin termin = terminRepository.getById(terminId);
        if (termin == null) {
            throw new NotFoundException("Termin sa id " + terminId + " ne postoji");
        }
        // ista prijava ne moze dva puta da sadrzi isti termin
        for (StavkaPrijave postojeca : prijavaRepository.stavkeZaPrijavu(idPrijava)) {
            if (postojeca.getTermin().getIdTermin().equals(terminId)) {
                throw new ConflictException("Termin je vec dodat u ovu prijavu");
            }
        }
        if (termin.getTipIspita() == null) {
            throw new ConflictException("Termin sa id " + terminId + " nema definisan tip ispita");
        }
        BigDecimal cena = cenovnikService.cenaZa(termin.getTipIspita().getIdTipIspita(), LocalDate.now());
        if (cena == null) {
            throw new ConflictException("Cenovnik nije definisan za tip ispita " + termin.getTipIspita().getNaziv());
        }

        long redniBroj = prijavaRepository.maxRedniBroj(idPrijava) + 1;
        StavkaPrijave stavka = new StavkaPrijave(
                new StavkaPrijaveId(prijava.getIdPrijava(), redniBroj), prijava, termin, cena);
        em.persist(stavka);

        prijava.setUkupnaCena(prijava.getUkupnaCena().add(cena));
        prijavaRepository.save(prijava);
        return toDTO(prijava);
    }

    @Override
    public PrijavaDTO ukloniStavku(Long idPrijava, Long redniBroj, String username) {
        Prijava prijava = pronadjiSvojuPrijavu(idPrijava, username);
        if (prijava.getStatus() != StatusPrijave.U_KREIRANJU) {
            throw new ConflictException("Stavke se mogu uklanjati samo dok je prijava u kreiranju");
        }
        StavkaPrijave stavka = em.find(StavkaPrijave.class, new StavkaPrijaveId(idPrijava, redniBroj));
        if (stavka == null) {
            throw new NotFoundException("Stavka " + redniBroj + " ne postoji u prijavi " + idPrijava);
        }
        em.remove(stavka);
        prijava.setUkupnaCena(prijava.getUkupnaCena().subtract(stavka.getCena()));
        prijavaRepository.save(prijava);
        em.flush();
        return toDTO(prijava);
    }

    @Override
    public PrijavaDTO finalizuj(Long idPrijava, String username) {
        Prijava prijava = pronadjiSvojuPrijavu(idPrijava, username);
        if (prijava.getStatus() != StatusPrijave.U_KREIRANJU) {
            throw new ConflictException("Prijava je vec finalizovana");
        }
        List<StavkaPrijave> stavke = prijavaRepository.stavkeZaPrijavu(idPrijava);
        if (stavke.isEmpty()) {
            throw new ConflictException("Prijava mora imati bar jednu stavku da bi bila finalizovana");
        }
        BigDecimal ukupno = BigDecimal.ZERO;
        for (StavkaPrijave s : stavke) {
            ukupno = ukupno.add(s.getCena());
        }
        prijava.setUkupnaCena(ukupno);
        prijava.setDatumPrijave(LocalDateTime.now());
        prijava.setStatus(StatusPrijave.NA_CEKANJU);
        prijavaRepository.save(prijava);

        // neuspeh slanja maila se loguje, ali ne obara prijavu
        try {
            emailService.posaljiUplatnicu(prijava, prijava.getKandidat());
        } catch (Exception ex) {
            log.error("Slanje uplatnice nije uspelo za prijavu {}", prijava.getIdPrijava(), ex);
        }
        return toDTO(prijava, stavke);
    }

    // --- pregled / otkazivanje / pretraga ---

    @Override
    @Transactional(readOnly = true)
    public List<PrijavaDTO> getMoje(String username) {
        Korisnik kandidat = pronadjiKandidata(username);
        List<PrijavaDTO> rezultat = new ArrayList<>();
        for (Prijava prijava : prijavaRepository.getByKandidat(kandidat.getIdKorisnik())) {
            rezultat.add(toDTO(prijava));
        }
        return rezultat;
    }

    @Override
    @Transactional(readOnly = true)
    public PrijavaDTO getPrijava(Long idPrijava, String username) {
        Prijava prijava = pronadjiSvojuPrijavu(idPrijava, username);
        return toDTO(prijava);
    }

    @Override
    public void otkazi(Long idPrijava, String username) {
        Prijava prijava = pronadjiSvojuPrijavu(idPrijava, username);
        // draft se brise trajno (zajedno sa stavkama); Prijava nema @OneToMany
        // ka stavkama pa se slab objekat mora rucno ukloniti pre jakog
        if (prijava.getStatus() == StatusPrijave.U_KREIRANJU) {
            for (StavkaPrijave stavka : prijavaRepository.stavkeZaPrijavu(idPrijava)) {
                em.remove(em.contains(stavka) ? stavka : em.merge(stavka));
            }
            em.flush();
            prijavaRepository.delete(prijava);
            return;
        }
        if (prijava.getStatus() != StatusPrijave.NA_CEKANJU) {
            throw new ConflictException("Moze se otkazati samo prijava koja ceka uplatu");
        }
        prijava.setStatus(StatusPrijave.OTKAZANA);
        prijavaRepository.save(prijava);
    }

    @Override
    @Transactional(readOnly = true)
    public PretragaRezultatDTO pretrazi(StatusPrijave status, Long tipIspitaId, Long terminId,
            String ime, String prezime, int strana, int velicinaStrane, String sortBy, String sortDirection) {
        // validacija dozvoljenih polja za sortiranje (sprecava injection kroz sort)
        java.util.Set<String> dozvoljenaPolja = java.util.Set.of("datumPrijave", "status", "ukupnaCena");
        String validanSortBy = dozvoljenaPolja.contains(sortBy) ? sortBy : "datumPrijave";
        Sort.Direction pravac = "ASC".equalsIgnoreCase(sortDirection) ? Sort.Direction.ASC : Sort.Direction.DESC;
        Sort sort = Sort.by(pravac, validanSortBy);

        Page<Prijava> page = prijavaRepository.pretrazi(status, tipIspitaId, terminId,
                ime, prezime, PageRequest.of(strana, velicinaStrane, sort));
        List<PrijavaDTO> rezultat = new ArrayList<>();
        for (Prijava prijava : page.getContent()) {
            rezultat.add(toDTO(prijava));
        }
        return new PretragaRezultatDTO(rezultat, page.getTotalElements(), strana, velicinaStrane);
    }

    // --- uplata (dokaz) i administratorska odluka ---

    @Override
    public PrijavaDTO priloziUplatu(Long idPrijava, MultipartFile dokaz, String nazivBanke, String username) {
        Prijava prijava = pronadjiSvojuPrijavu(idPrijava, username);
        if (prijava.getStatus() != StatusPrijave.NA_CEKANJU) {
            throw new ConflictException("Dokaz o uplati se moze priloziti samo za prijavu koja ceka uplatu");
        }
        if (nazivBanke == null || nazivBanke.isBlank()) {
            throw new ConflictException("Naziv banke je obavezan");
        }
        if (uplataRepository.zaPrijavu(idPrijava) != null) {
            throw new ConflictException("Dokaz o uplati je vec prilozen za ovu prijavu");
        }
        String putanja = skladisteFajlova.sacuvaj(dokaz, idPrijava);
        Uplata uplata = new Uplata(null, prijava, nazivBanke.trim(), putanja,
                dokaz.getOriginalFilename(), dokaz.getContentType(), LocalDateTime.now(), StatusUplate.NA_CEKANJU);
        uplataRepository.save(uplata);

        prijava.setStatus(StatusPrijave.NA_PROVERI);
        prijavaRepository.save(prijava);
        return toDTO(prijava);
    }

    @Override
    @Transactional(readOnly = true)
    public DokazFajl preuzmiDokaz(Long idPrijava, String username, boolean administrator) {
        Prijava prijava = prijavaRepository.getById(idPrijava);
        // vlasnistvo: nevlasnik-nealadmin dobija isti odgovor kao da prijava ne postoji
        if (prijava == null || (!administrator && !prijava.getKandidat().getUsername().equals(username))) {
            throw new NotFoundException("Prijava sa id " + idPrijava + " ne postoji");
        }
        Uplata uplata = uplataRepository.zaPrijavu(idPrijava);
        if (uplata == null) {
            throw new NotFoundException("Dokaz o uplati za prijavu " + idPrijava + " ne postoji");
        }
        Resource resurs = skladisteFajlova.ucitaj(uplata.getPutanjaFajla());
        return new DokazFajl(resurs, uplata.getNazivFajla(), uplata.getTipFajla());
    }

    @Override
    public PrijavaDTO odobri(Long idPrijava) {
        Prijava prijava = ucitajZaProveru(idPrijava);
        Uplata uplata = uplataRepository.zaPrijavu(idPrijava);
        if (uplata != null) {
            uplata.setStatus(StatusUplate.ODOBRENA);
            uplataRepository.save(uplata);
        }
        prijava.setStatus(StatusPrijave.PRIJAVLJEN);
        prijava.setDatumUplate(LocalDateTime.now());
        prijavaRepository.save(prijava);
        return toDTO(prijava);
    }

    @Override
    public PrijavaDTO odbij(Long idPrijava) {
        Prijava prijava = ucitajZaProveru(idPrijava);
        Uplata uplata = uplataRepository.zaPrijavu(idPrijava);
        if (uplata != null) {
            uplata.setStatus(StatusUplate.ODBIJENA);
            uplataRepository.save(uplata);
        }
        prijava.setStatus(StatusPrijave.ODBIJENA);
        prijavaRepository.save(prijava);
        return toDTO(prijava);
    }

    // --- pomocne metode ---

    private Prijava ucitajZaProveru(Long idPrijava) {
        Prijava prijava = prijavaRepository.getById(idPrijava);
        if (prijava == null) {
            throw new NotFoundException("Prijava sa id " + idPrijava + " ne postoji");
        }
        if (prijava.getStatus() != StatusPrijave.NA_PROVERI) {
            throw new ConflictException("Uplata se moze odobriti ili odbiti samo kada ceka proveru");
        }
        return prijava;
    }

    private Korisnik pronadjiKandidata(String username) {
        Korisnik kandidat = korisnikRepository.getByUsername(username);
        if (kandidat == null) {
            throw new NotFoundException("Kandidat " + username + " ne postoji");
        }
        return kandidat;
    }

    // ucitava sopstvenu prijavu kandidata; tudja/nepostojeca se ne otkriva (isti odgovor)
    private Prijava pronadjiSvojuPrijavu(Long idPrijava, String username) {
        Prijava prijava = prijavaRepository.getById(idPrijava);
        if (prijava == null || !prijava.getKandidat().getUsername().equals(username)) {
            throw new NotFoundException("Prijava sa id " + idPrijava + " ne postoji");
        }
        return prijava;
    }

    // --- mapiranje DTO <-> entitet ---

    private PrijavaDTO toDTO(Prijava prijava) {
        return toDTO(prijava, prijavaRepository.stavkeZaPrijavu(prijava.getIdPrijava()));
    }

    private PrijavaDTO toDTO(Prijava prijava, List<StavkaPrijave> stavke) {
        List<StavkaPrijaveDTO> stavkeDTO = new ArrayList<>();
        for (StavkaPrijave stavka : stavke) {
            Termin termin = stavka.getTermin();
            stavkeDTO.add(new StavkaPrijaveDTO(stavka.getIdStavka(),
                    new TerminDTO(termin.getIdTermin(), termin.getDatum(), termin.getVremePocetka(),
                            termin.getTipIspita() == null ? null : termin.getTipIspita().getIdTipIspita(),
                            termin.getTipIspita() == null ? termin.getVrstaIspita() : termin.getTipIspita().getNaziv(),
                            termin.getAdresa()),
                    stavka.getCena()));
        }
        Korisnik kandidat = prijava.getKandidat();
        KorisnikDTO kandidatDTO = new KorisnikDTO(kandidat.getIdKorisnik(), kandidat.getIme(),
                kandidat.getPrezime(), kandidat.getEmail(), kandidat.getUsername(), kandidat.getUloga());
        Uplata uplata = uplataRepository.zaPrijavu(prijava.getIdPrijava());
        UplataDTO uplataDTO = uplata == null ? null : new UplataDTO(uplata.getIdUplata(),
                uplata.getNazivBanke(), uplata.getNazivFajla(), uplata.getTipFajla(),
                uplata.getDatumUplate(), uplata.getStatus());
        return new PrijavaDTO(prijava.getIdPrijava(), kandidatDTO, prijava.getDatumPrijave(),
                prijava.getUkupnaCena(), prijava.getStatus(), prijava.getDatumUplate(), stavkeDTO, uplataDTO);
    }
}
