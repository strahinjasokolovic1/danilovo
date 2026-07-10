package rs.ac.bg.fon.njt.prijemni.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import rs.ac.bg.fon.njt.prijemni.enums.StatusPrijave;

/**
 * Prijava kandidata za probni prijemni ispit (jaki objekat).
 *
 * Stavke prijave ({@link StavkaPrijave}) su slabi objekti - ne drze se ovde kao
 * @OneToMany kolekcija, vec se njima upravlja iskljucivo preko servisa prijave
 * (citanja preko upita jakog objekta, upisi preko EntityManager-a). Prijava bez
 * ijedne stavke moze da postoji samo u statusu U_KREIRANJU (draft); da bi presla
 * u NA_CEKANJU mora imati bar jednu stavku.
 */
@Entity
@Table(name = "prijava")
public class Prijava {

    @Id
    @Column(name = "idprijava")
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long idPrijava;
    @ManyToOne
    @JoinColumn(name = "kandidatid")
    private Korisnik kandidat;
    @Column(name = "datumprijave")
    private LocalDateTime datumPrijave;
    @Column(name = "ukupnacena")
    private BigDecimal ukupnaCena;
    @Column(name = "status")
    @Enumerated(EnumType.STRING)
    private StatusPrijave status;
    @Column(name = "datumuplate")
    private LocalDateTime datumUplate;

    public Prijava() {
    }

    public Prijava(Long idPrijava, Korisnik kandidat, LocalDateTime datumPrijave, BigDecimal ukupnaCena, StatusPrijave status, LocalDateTime datumUplate) {
        this.idPrijava = idPrijava;
        this.kandidat = kandidat;
        this.datumPrijave = datumPrijave;
        this.ukupnaCena = ukupnaCena;
        this.status = status;
        this.datumUplate = datumUplate;
    }

    public Long getIdPrijava() {
        return idPrijava;
    }

    public void setIdPrijava(Long idPrijava) {
        this.idPrijava = idPrijava;
    }

    public Korisnik getKandidat() {
        return kandidat;
    }

    public void setKandidat(Korisnik kandidat) {
        this.kandidat = kandidat;
    }

    public LocalDateTime getDatumPrijave() {
        return datumPrijave;
    }

    public void setDatumPrijave(LocalDateTime datumPrijave) {
        this.datumPrijave = datumPrijave;
    }

    public BigDecimal getUkupnaCena() {
        return ukupnaCena;
    }

    public void setUkupnaCena(BigDecimal ukupnaCena) {
        this.ukupnaCena = ukupnaCena;
    }

    public StatusPrijave getStatus() {
        return status;
    }

    public void setStatus(StatusPrijave status) {
        this.status = status;
    }

    public LocalDateTime getDatumUplate() {
        return datumUplate;
    }

    public void setDatumUplate(LocalDateTime datumUplate) {
        this.datumUplate = datumUplate;
    }

    @Override
    public String toString() {
        return "Prijava{" + "idPrijava=" + idPrijava + ", kandidat=" + kandidat + ", datumPrijave=" + datumPrijave
                + ", ukupnaCena=" + ukupnaCena + ", status=" + status + ", datumUplate=" + datumUplate + '}';
    }
}
