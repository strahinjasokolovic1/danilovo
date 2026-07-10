package rs.ac.bg.fon.njt.prijemni.dto;

import java.io.Serializable;
import java.time.LocalDateTime;
import rs.ac.bg.fon.njt.prijemni.enums.StatusUplate;

/**
 * DTO prilozene uplate (dokaza o uplati) uz prijavu. Ne nosi sam sadrzaj fajla,
 * vec metapodatke (naziv banke, naziv i tip fajla, datum, status provere).
 */
public class UplataDTO implements Serializable {

    private Long idUplata;
    private String nazivBanke;
    private String nazivFajla;
    private String tipFajla;
    private LocalDateTime datumUplate;
    private StatusUplate status;

    public UplataDTO() {
    }

    public UplataDTO(Long idUplata, String nazivBanke, String nazivFajla, String tipFajla,
            LocalDateTime datumUplate, StatusUplate status) {
        this.idUplata = idUplata;
        this.nazivBanke = nazivBanke;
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

    public String getNazivBanke() {
        return nazivBanke;
    }

    public void setNazivBanke(String nazivBanke) {
        this.nazivBanke = nazivBanke;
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
}
