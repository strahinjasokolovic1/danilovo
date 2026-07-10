package rs.ac.bg.fon.njt.prijemni.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import java.io.Serializable;
import java.math.BigDecimal;

/**
 * DTO jedne linije cenovnika (asocijativna klasa StavkaCenovnika):
 * tip ispita + cena tog tipa u datom cenovniku.
 */
public class StavkaCenovnikaDTO implements Serializable {

    @NotNull(message = "Tip ispita je obavezan")
    private Long tipIspitaId;
    private String naziv;
    @NotNull(message = "Cena je obavezna")
    @Positive(message = "Cena mora biti pozitivna")
    private BigDecimal cena;

    public StavkaCenovnikaDTO() {
    }

    public StavkaCenovnikaDTO(Long tipIspitaId, String naziv, BigDecimal cena) {
        this.tipIspitaId = tipIspitaId;
        this.naziv = naziv;
        this.cena = cena;
    }

    public Long getTipIspitaId() {
        return tipIspitaId;
    }

    public void setTipIspitaId(Long tipIspitaId) {
        this.tipIspitaId = tipIspitaId;
    }

    public String getNaziv() {
        return naziv;
    }

    public void setNaziv(String naziv) {
        this.naziv = naziv;
    }

    public BigDecimal getCena() {
        return cena;
    }

    public void setCena(BigDecimal cena) {
        this.cena = cena;
    }
}
