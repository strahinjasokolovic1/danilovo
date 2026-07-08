package rs.ac.bg.fon.njt.prijemni.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import java.io.Serializable;
import java.math.BigDecimal;
import rs.ac.bg.fon.njt.prijemni.enums.VrstaIspita;


public class CenovnikDTO implements Serializable {
    private Long idCenovnik;
    private VrstaIspita vrstaIspita;
    @NotNull(message = "Cena je obavezna")
    @Positive(message = "Cena mora biti pozitivna")
    private BigDecimal cena;

    
    public CenovnikDTO() {
    }

    
    public CenovnikDTO(Long idCenovnik, VrstaIspita vrstaIspita, BigDecimal cena) {
        this.idCenovnik = idCenovnik;
        this.vrstaIspita = vrstaIspita;
        this.cena = cena;
    }

    
    public Long getIdCenovnik() {
        return idCenovnik;
    }

    
    public void setIdCenovnik(Long idCenovnik) {
        this.idCenovnik = idCenovnik;
    }

    
    public VrstaIspita getVrstaIspita() {
        return vrstaIspita;
    }

    
    public void setVrstaIspita(VrstaIspita vrstaIspita) {
        this.vrstaIspita = vrstaIspita;
    }

    
    public BigDecimal getCena() {
        return cena;
    }

    
    public void setCena(BigDecimal cena) {
        this.cena = cena;
    }
}
