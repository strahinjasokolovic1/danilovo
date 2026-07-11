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
import java.time.LocalDateTime;
import rs.ac.bg.fon.njt.prijemni.enums.StatusUplate;

/**
 * Uplata - dokaz o uplati koji kandidat (koji nije admin) prilaze uz svoju
 * prijavu. Cuva naziv banke i putanju do prilozenog fajla (dokument ili slika)
 * na disku; sadrzaj fajla se ne drzi u bazi. Veza ka prijavi je @ManyToOne (FK
 * 'prijavaid', unique) - jedna prijava ima najvise jednu uplatu. Administrator
 * kroz spisak prijava odobrava ili odbija prilozenu uplatu.
 */
@Entity
@Table(name = "uplata")
public class Uplata {

    @Id
    @Column(name = "iduplata")
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long idUplata;

    // veza ka prijavi: FK 'prijavaid'.
    // unique=true  -> jedna prijava ima najvise jednu uplatu (Prijava 0..1 Uplata)
    // nullable=false + optional=false -> svaka uplata pripada tacno jednoj prijavi (Uplata 1..1 Prijava)
    @ManyToOne(optional = false)
    @JoinColumn(name = "prijavaid", unique = true, nullable = false)
    private Prijava prijava;

    @Column(name = "nazivbanke")
    private String nazivBanke;
    // putanja do sacuvanog fajla na disku (relativno u odnosu na upload folder)
    @Column(name = "putanjafajla")
    private String putanjaFajla;
    // originalni naziv fajla (za prikaz / preuzimanje)
    @Column(name = "nazivfajla")
    private String nazivFajla;
    // MIME tip fajla (npr. application/pdf, image/png)
    @Column(name = "tipfajla")
    private String tipFajla;
    @Column(name = "datumuplate")
    private LocalDateTime datumUplate;
    @Column(name = "status")
    @Enumerated(EnumType.STRING)
    private StatusUplate status;

    public Uplata() {
    }

    public Uplata(Long idUplata, Prijava prijava, String nazivBanke, String putanjaFajla,
            String nazivFajla, String tipFajla, LocalDateTime datumUplate, StatusUplate status) {
        this.idUplata = idUplata;
        this.prijava = prijava;
        this.nazivBanke = nazivBanke;
        this.putanjaFajla = putanjaFajla;
        this.nazivFajla = nazivFajla;
        this.tipFajla = tipFajla;
        this.datumUplate = datumUplate;
        this.status = status;
    }

    public Long getIdUplata() {
        return idUplata;
    }

    public void setIdUplata(Long idUplata) {
        this.idUplata = idUplata;
    }

    public Prijava getPrijava() {
        return prijava;
    }

    public void setPrijava(Prijava prijava) {
        this.prijava = prijava;
    }

    public String getNazivBanke() {
        return nazivBanke;
    }

    public void setNazivBanke(String nazivBanke) {
        this.nazivBanke = nazivBanke;
    }

    public String getPutanjaFajla() {
        return putanjaFajla;
    }

    public void setPutanjaFajla(String putanjaFajla) {
        this.putanjaFajla = putanjaFajla;
    }

    public String getNazivFajla() {
        return nazivFajla;
    }

    public void setNazivFajla(String nazivFajla) {
        this.nazivFajla = nazivFajla;
    }

    public String getTipFajla() {
        return tipFajla;
    }

    public void setTipFajla(String tipFajla) {
        this.tipFajla = tipFajla;
    }

    public LocalDateTime getDatumUplate() {
        return datumUplate;
    }

    public void setDatumUplate(LocalDateTime datumUplate) {
        this.datumUplate = datumUplate;
    }

    public StatusUplate getStatus() {
        return status;
    }

    public void setStatus(StatusUplate status) {
        this.status = status;
    }

    @Override
    public String toString() {
        return "Uplata{" + "idUplata=" + idUplata + ", nazivBanke=" + nazivBanke
                + ", nazivFajla=" + nazivFajla + ", datumUplate=" + datumUplate + ", status=" + status + '}';
    }
}
