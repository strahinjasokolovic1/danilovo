package rs.ac.bg.fon.njt.prijemni.service.impl;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import rs.ac.bg.fon.njt.prijemni.domain.Cenovnik;
import rs.ac.bg.fon.njt.prijemni.domain.Korisnik;
import rs.ac.bg.fon.njt.prijemni.domain.Prijava;
import rs.ac.bg.fon.njt.prijemni.domain.StavkaPrijave;
import rs.ac.bg.fon.njt.prijemni.domain.Termin;
import rs.ac.bg.fon.njt.prijemni.dto.KorisnikDTO;
import rs.ac.bg.fon.njt.prijemni.dto.NovaPrijavaDTO;
import rs.ac.bg.fon.njt.prijemni.dto.PretragaRezultatDTO;
import rs.ac.bg.fon.njt.prijemni.dto.PrijavaDTO;
import rs.ac.bg.fon.njt.prijemni.dto.StavkaPrijaveDTO;
import rs.ac.bg.fon.njt.prijemni.dto.TerminDTO;
import rs.ac.bg.fon.njt.prijemni.enums.StatusPrijave;
import rs.ac.bg.fon.njt.prijemni.exception.ConflictException;
import rs.ac.bg.fon.njt.prijemni.exception.NotFoundException;
import rs.ac.bg.fon.njt.prijemni.repository.CenovnikRepository;
import rs.ac.bg.fon.njt.prijemni.repository.KorisnikRepository;
import rs.ac.bg.fon.njt.prijemni.repository.PrijavaRepository;
import rs.ac.bg.fon.njt.prijemni.repository.StavkaPrijaveRepository;
import rs.ac.bg.fon.njt.prijemni.repository.TerminRepository;
import rs.ac.bg.fon.njt.prijemni.service.EmailService;
import rs.ac.bg.fon.njt.prijemni.service.PrijavaService;

/**
 * @Service implementacija {@link PrijavaService} - srce biznis logike projekta.
 * Sadrzi kompletan tok prijave: kreiranje sa snapshot-om cene iz cenovnika,
 * pregled sopstvenih prijava, otkazivanje, pretragu i evidentiranje uplate.
 * Transakcije se vode na servisnom sloju (@Transactional). Zavisnosti se
 * ubrizgavaju kroz konstruktor (constructor injection). Konverzija DTO&lt;-&gt;entitet
 * radi se u samom servisu (bez posebnog mapper paketa).
 */
// srce projekta - kompletna biznis logika prijave
@Service
@Transactional
public class PrijavaServiceImpl implements PrijavaService {

    // logger za belezenje gresaka (npr. neuspeh slanja uplatnice)
    private static final Logger log = LoggerFactory.getLogger(PrijavaServiceImpl.class);

    // repozitorijum prijava (CRUD, pretraga, prebrojavanje)
    private final PrijavaRepository prijavaRepository;
    // repozitorijum stavki prijave (stavka = termin + snapshot cene)
    private final StavkaPrijaveRepository stavkaPrijaveRepository;
    // repozitorijum termina (provera postojanja termina)
    private final TerminRepository terminRepository;
    // repozitorijum cenovnika (citanje cene po vrsti ispita)
    private final CenovnikRepository cenovnikRepository;
    // repozitorijum korisnika (dobavljanje kandidata po username-u)
    private final KorisnikRepository korisnikRepository;
    // servis za slanje e-mail uplatnice
    private final EmailService emailService;

    /**
     * Konstruktor sa injektovanjem zavisnosti (constructor injection).
     *
     * @param prijavaRepository repozitorijum prijava
     * @param stavkaPrijaveRepository repozitorijum stavki prijave
     * @param terminRepository repozitorijum termina
     * @param cenovnikRepository repozitorijum cenovnika
     * @param korisnikRepository repozitorijum korisnika
     * @param emailService servis za slanje e-mail uplatnice
     */
    @Autowired
    public PrijavaServiceImpl(PrijavaRepository prijavaRepository,
            StavkaPrijaveRepository stavkaPrijaveRepository,
            TerminRepository terminRepository,
            CenovnikRepository cenovnikRepository,
            KorisnikRepository korisnikRepository,
            EmailService emailService) {
        this.prijavaRepository = prijavaRepository;
        this.stavkaPrijaveRepository = stavkaPrijaveRepository;
        this.terminRepository = terminRepository;
        this.cenovnikRepository = cenovnikRepository;
        this.korisnikRepository = korisnikRepository;
        this.emailService = emailService;
    }

    /**
     * Kreira novu prijavu za ulogovanog kandidata.
     * Tok: (1) ucita kandidata po username-u iz JWT-a; (2) proveri da se termin ne
     * ponavlja u istoj prijavi; (3) za svaki termin ucita cenu iz cenovnika i napravi
     * snapshot cene u stavku, sabirajuci ukupnu cenu; (4) sacuva prijavu sa statusom
     * NA_CEKANJU; (5) sacuva stavke prijave; (6) pokusa da posalje e-mail uplatnicu -
     * neuspeh slanja se loguje ali ne obara transakciju; (7) vrati DTO prijave.
     *
     * @param novaPrijava podaci nove prijave (lista id-jeva termina)
     * @param username korisnicko ime ulogovanog kandidata iz JWT-a
     * @return kreirana prijava kao DTO (status NA_CEKANJU)
     * @throws NotFoundException ako kandidat ili neki termin ne postoji
     * @throws ConflictException ako se termin ponavlja ili cenovnik nije definisan za vrstu ispita
     */
    @Override
    public PrijavaDTO dodaj(NovaPrijavaDTO novaPrijava, String username) {
        Korisnik kandidat = pronadjiKandidata(username);

        Set<Long> jedinstveni = new HashSet<>(novaPrijava.getTerminIdList());
        if (jedinstveni.size() != novaPrijava.getTerminIdList().size()) {
            throw new ConflictException("Ista prijava ne moze dva puta da sadrzi isti termin");
        }

        // cena svakog termina se cita iz cenovnika u trenutku prijave (snapshot u stavku)
        List<Termin> termini = new ArrayList<>();
        List<BigDecimal> cene = new ArrayList<>();
        BigDecimal ukupnaCena = BigDecimal.ZERO;
        for (Long terminId : novaPrijava.getTerminIdList()) {
            Termin termin = terminRepository.getById(terminId);
            if (termin == null) {
                throw new NotFoundException("Termin sa id " + terminId + " ne postoji");
            }
            Cenovnik stavkaCenovnika = termin.getTipIspita() == null
                    ? cenovnikRepository.getByVrstaIspita(termin.getVrstaIspita())
                    : cenovnikRepository.getByTipIspita(termin.getTipIspita().getIdTipIspita());
            if (termin.getTipIspita() == null && stavkaCenovnika == null) {
                throw new ConflictException("Termin sa id " + terminId + " nema definisan tip ispita");
            }
            if (stavkaCenovnika == null) {
                throw new ConflictException("Cenovnik nije definisan za tip ispita " + termin.getTipIspita().getNaziv());
            }
            termini.add(termin);
            cene.add(stavkaCenovnika.getCena());
            ukupnaCena = ukupnaCena.add(stavkaCenovnika.getCena());
        }

        Prijava prijava = new Prijava(null, kandidat, LocalDateTime.now(), ukupnaCena,
                StatusPrijave.NA_CEKANJU, null);
        prijavaRepository.save(prijava);

        List<StavkaPrijave> stavke = new ArrayList<>();
        for (int i = 0; i < termini.size(); i++) {
            StavkaPrijave stavka = new StavkaPrijave(null, prijava, termini.get(i), cene.get(i));
            stavkaPrijaveRepository.save(stavka);
            stavke.add(stavka);
        }

        // neuspeh slanja maila se loguje, ali ne obara prijavu
        try {
            emailService.posaljiUplatnicu(prijava, kandidat);
        } catch (Exception ex) {
            log.error("Slanje uplatnice nije uspelo za prijavu {}", prijava.getIdPrijava(), ex);
        }

        return toDTO(prijava, stavke);
    }

    /**
     * Vraca sve prijave ulogovanog kandidata.
     * Ucita kandidata po username-u pa mapira njegove prijave u DTO.
     *
     * @param username korisnicko ime ulogovanog kandidata iz JWT-a
     * @return lista prijava kandidata kao DTO
     * @throws NotFoundException ako kandidat ne postoji
     */
    @Override
    public List<PrijavaDTO> getMoje(String username) {
        Korisnik kandidat = pronadjiKandidata(username);
        List<PrijavaDTO> rezultat = new ArrayList<>();
        for (Prijava prijava : prijavaRepository.getByKandidat(kandidat.getIdKorisnik())) {
            rezultat.add(toDTO(prijava));
        }
        return rezultat;
    }

    /**
     * Otkazuje sopstvenu prijavu kandidata.
     * Tok: (1) ucita prijavu; ako ne postoji ili nije kandidatova baca NotFoundException
     * (tudja prijava se ne otkriva - isti odgovor kao da ne postoji); (2) dozvoljeno je
     * otkazati samo prijavu u statusu NA_CEKANJU; (3) status prelazi NA_CEKANJU -> OTKAZANA
     * i prijava se cuva.
     *
     * @param idPrijava identifikator prijave
     * @param username korisnicko ime ulogovanog kandidata (provera vlasnistva)
     * @throws NotFoundException ako prijava ne postoji ili nije kandidatova
     * @throws ConflictException ako prijava nije u statusu NA_CEKANJU
     */
    @Override
    public void otkazi(Long idPrijava, String username) {
        Prijava prijava = prijavaRepository.getById(idPrijava);
        // tudja prijava se ne otkriva - isti odgovor kao da ne postoji
        if (prijava == null || !prijava.getKandidat().getUsername().equals(username)) {
            throw new NotFoundException("Prijava sa id " + idPrijava + " ne postoji");
        }
        if (prijava.getStatus() != StatusPrijave.NA_CEKANJU) {
            throw new ConflictException("Moze se otkazati samo prijava koja ceka uplatu");
        }
        prijava.setStatus(StatusPrijave.OTKAZANA);
        prijavaRepository.save(prijava);
    }

    /**
     * Pretraga prijava sa filtrima, strananjem i sortiranjem (administratorska operacija).
     * Dobavi stranu rezultata iz repozitorijuma i ukupan broj pogodaka, mapira
     * prijave u DTO i pakuje ih u rezultat pretrage sa podacima o paginaciji.
     * Sortiranje se validira - dozvoljena polja su datumPrijave, status, ukupnaCena.
     *
     * @param status filter po statusu prijave (moze biti null)
     * @param vrstaIspita filter po vrsti ispita (moze biti null)
     * @param terminId filter po terminu (moze biti null)
     * @param ime filter po imenu kandidata (moze biti null)
     * @param prezime filter po prezimenu kandidata (moze biti null)
     * @param strana redni broj strane (paginacija)
     * @param velicinaStrane broj rezultata po strani
     * @param sortBy polje po kojem se sortira (datumPrijave, status, ukupnaCena; default datumPrijave)
     * @param sortDirection pravac sortiranja (ASC ili DESC; default DESC)
     * @return rezultat pretrage sa listom prijava i ukupnim brojem pogodaka
     */
    @Override
    public PretragaRezultatDTO pretrazi(StatusPrijave status, Long tipIspitaId, Long terminId,
            String ime, String prezime, int strana, int velicinaStrane, String sortBy, String sortDirection) {
        // validacija dozvoljenih polja za sortiranje (security - sprečava SQL injection kroz sort)
        java.util.Set<String> dozvoljenaPolja = java.util.Set.of("datumPrijave", "status", "ukupnaCena");
        String validanSortBy = dozvoljenaPolja.contains(sortBy) ? sortBy : "datumPrijave";
        
        // validacija pravca sortiranja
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

    /**
     * Evidentira uplatu za prijavu (administratorska operacija).
     * Tok: (1) ucita prijavu; ako ne postoji baca NotFoundException; (2) uplata se moze
     * evidentirati samo za prijavu u statusu NA_CEKANJU; (3) status prelazi
     * NA_CEKANJU -> PRIJAVLJEN, upisuje se datum uplate i prijava se cuva.
     *
     * @param idPrijava identifikator prijave
     * @return azurirana prijava kao DTO (status PRIJAVLJEN)
     * @throws NotFoundException ako prijava ne postoji
     * @throws ConflictException ako prijava nije u statusu NA_CEKANJU
     */
    @Override
    public PrijavaDTO evidentirajUplatu(Long idPrijava) {
        Prijava prijava = prijavaRepository.getById(idPrijava);
        if (prijava == null) {
            throw new NotFoundException("Prijava sa id " + idPrijava + " ne postoji");
        }
        if (prijava.getStatus() != StatusPrijave.NA_CEKANJU) {
            throw new ConflictException("Uplata se moze evidentirati samo za prijavu koja ceka uplatu");
        }
        prijava.setStatus(StatusPrijave.PRIJAVLJEN);
        prijava.setDatumUplate(LocalDateTime.now());
        prijavaRepository.save(prijava);
        return toDTO(prijava);
    }

    /**
     * Pomocna metoda: ucitava kandidata po korisnickom imenu ili baca izuzetak.
     *
     * @param username korisnicko ime kandidata
     * @return pronadjeni kandidat (entitet)
     * @throws NotFoundException ako kandidat ne postoji
     */
    private Korisnik pronadjiKandidata(String username) {
        Korisnik kandidat = korisnikRepository.getByUsername(username);
        if (kandidat == null) {
            throw new NotFoundException("Kandidat " + username + " ne postoji");
        }
        return kandidat;
    }

    // --- mapiranje DTO <-> entitet (kurs-stil: konverzija u servisu) ---

    /**
     * Pomocna metoda: konvertuje prijavu u DTO, dobavljajuci njene stavke iz repozitorijuma.
     *
     * @param prijava entitet prijave
     * @return DTO prijave sa stavkama
     */
    private PrijavaDTO toDTO(Prijava prijava) {
        return toDTO(prijava, stavkaPrijaveRepository.getByPrijava(prijava.getIdPrijava()));
    }

    /**
     * Pomocna metoda: konvertuje prijavu i date stavke u DTO.
     * Svaka stavka se mapira zajedno sa svojim terminom, a kandidat u KorisnikDTO;
     * rezultujuci PrijavaDTO nosi id, kandidata, datume, ukupnu cenu, status i stavke.
     *
     * @param prijava entitet prijave
     * @param stavke stavke te prijave
     * @return DTO prijave sa stavkama
     */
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
        return new PrijavaDTO(prijava.getIdPrijava(), kandidatDTO, prijava.getDatumPrijave(),
                prijava.getUkupnaCena(), prijava.getStatus(), prijava.getDatumUplate(), stavkeDTO);
    }
}
