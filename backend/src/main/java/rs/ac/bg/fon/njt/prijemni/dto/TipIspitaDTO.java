package rs.ac.bg.fon.njt.prijemni.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import java.io.Serializable;
import java.math.BigDecimal;

public class TipIspitaDTO implements Serializable {

    private Long idTipIspita;
    @NotBlank(message = "Naziv tipa ispita je obavezan")
    @Size(max = 255, message = "Naziv tipa ispita moze imati najvise 255 karaktera")
    private String naziv;
    @Positive(message = "Cena mora biti pozitivna")
    private BigDecimal cena;

    public TipIspitaDTO() {
    }

    public TipIspitaDTO(Long idTipIspita, String naziv, BigDecimal cena) {
        this.idTipIspita = idTipIspita;
        this.naziv = naziv;
        this.cena = cena;
    }

    public Long getIdTipIspita() {
        return idTipIspita;
    }

    public void setIdTipIspita(Long idTipIspita) {
        this.idTipIspita = idTipIspita;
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
