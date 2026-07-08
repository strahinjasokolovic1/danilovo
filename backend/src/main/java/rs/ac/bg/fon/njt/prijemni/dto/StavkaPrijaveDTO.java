package rs.ac.bg.fon.njt.prijemni.dto;

import java.io.Serializable;
import java.math.BigDecimal;


public class StavkaPrijaveDTO implements Serializable {
    private Long idStavka;
    private TerminDTO termin;
    private BigDecimal cena;

    
    public StavkaPrijaveDTO() {
    }

    
    public StavkaPrijaveDTO(Long idStavka, TerminDTO termin, BigDecimal cena) {
        this.idStavka = idStavka;
        this.termin = termin;
        this.cena = cena;
    }

    
    public Long getIdStavka() {
        return idStavka;
    }

    
    public void setIdStavka(Long idStavka) {
        this.idStavka = idStavka;
    }

    
    public TerminDTO getTermin() {
        return termin;
    }

    
    public void setTermin(TerminDTO termin) {
        this.termin = termin;
    }

    
    public BigDecimal getCena() {
        return cena;
    }

    
    public void setCena(BigDecimal cena) {
        this.cena = cena;
    }
}
