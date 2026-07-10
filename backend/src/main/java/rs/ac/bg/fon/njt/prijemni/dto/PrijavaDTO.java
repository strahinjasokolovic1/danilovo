package rs.ac.bg.fon.njt.prijemni.dto;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import rs.ac.bg.fon.njt.prijemni.enums.StatusPrijave;


public class PrijavaDTO implements Serializable {
    private Long idPrijava;
    private KorisnikDTO kandidat;
    private LocalDateTime datumPrijave;
    private BigDecimal ukupnaCena;
    private StatusPrijave status;
    private LocalDateTime datumUplate;
    private List<StavkaPrijaveDTO> stavke;
    // prilozeni dokaz o uplati (null ako kandidat jos nije prilozio)
    private UplataDTO uplata;


    public PrijavaDTO() {
    }


    public PrijavaDTO(Long idPrijava, KorisnikDTO kandidat, LocalDateTime datumPrijave, BigDecimal ukupnaCena,
            StatusPrijave status, LocalDateTime datumUplate, List<StavkaPrijaveDTO> stavke, UplataDTO uplata) {
        this.idPrijava = idPrijava;
        this.kandidat = kandidat;
        this.datumPrijave = datumPrijave;
        this.ukupnaCena = ukupnaCena;
        this.status = status;
        this.datumUplate = datumUplate;
        this.stavke = stavke;
        this.uplata = uplata;
    }


    public Long getIdPrijava() {
        return idPrijava;
    }


    public void setIdPrijava(Long idPrijava) {
        this.idPrijava = idPrijava;
    }


    public KorisnikDTO getKandidat() {
        return kandidat;
    }


    public void setKandidat(KorisnikDTO kandidat) {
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


    public List<StavkaPrijaveDTO> getStavke() {
        return stavke;
    }


    public void setStavke(List<StavkaPrijaveDTO> stavke) {
        this.stavke = stavke;
    }

    public UplataDTO getUplata() {
        return uplata;
    }

    public void setUplata(UplataDTO uplata) {
        this.uplata = uplata;
    }
}
