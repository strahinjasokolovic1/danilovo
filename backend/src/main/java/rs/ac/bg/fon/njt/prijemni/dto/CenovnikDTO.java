package rs.ac.bg.fon.njt.prijemni.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import java.io.Serializable;
import java.math.BigDecimal;


public class CenovnikDTO implements Serializable {
    private Long idCenovnik;
    private Long tipIspitaId;
    private String vrstaIspita;
    @NotNull(message = "Cena je obavezna")
    @Positive(message = "Cena mora biti pozitivna")
    private BigDecimal cena;

    
    public CenovnikDTO() {
    }

    
    public CenovnikDTO(Long idCenovnik, Long tipIspitaId, String vrstaIspita, BigDecimal cena) {
        this.idCenovnik = idCenovnik;
        this.tipIspitaId = tipIspitaId;
        this.vrstaIspita = vrstaIspita;
        this.cena = cena;
    }

    
    public Long getIdCenovnik() {
        return idCenovnik;
    }

    
    public void setIdCenovnik(Long idCenovnik) {
        this.idCenovnik = idCenovnik;
    }

    public Long getTipIspitaId() {
        return tipIspitaId;
    }

    public void setTipIspitaId(Long tipIspitaId) {
        this.tipIspitaId = tipIspitaId;
    }

    public String getVrstaIspita() {
        return vrstaIspita;
    }

    public void setVrstaIspita(String vrstaIspita) {
        this.vrstaIspita = vrstaIspita;
    }

    public BigDecimal getCena() {
        return cena;
    }

    
    public void setCena(BigDecimal cena) {
        this.cena = cena;
    }
}
