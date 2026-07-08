package rs.ac.bg.fon.njt.prijemni.dto;

import java.io.Serializable;
import java.util.List;
public class PretragaRezultatDTO implements Serializable {
    private List<PrijavaDTO> prijave;
    private long ukupno;
    private int strana;
    private int velicinaStrane;

    
    public PretragaRezultatDTO() {
    }

    
    public PretragaRezultatDTO(List<PrijavaDTO> prijave, long ukupno, int strana, int velicinaStrane) {
        this.prijave = prijave;
        this.ukupno = ukupno;
        this.strana = strana;
        this.velicinaStrane = velicinaStrane;
    }

    
    public List<PrijavaDTO> getPrijave() {
        return prijave;
    }

    
    public void setPrijave(List<PrijavaDTO> prijave) {
        this.prijave = prijave;
    }

    
    public long getUkupno() {
        return ukupno;
    }

    
    public void setUkupno(long ukupno) {
        this.ukupno = ukupno;
    }

    
    public int getStrana() {
        return strana;
    }

    
    public void setStrana(int strana) {
        this.strana = strana;
    }

    
    public int getVelicinaStrane() {
        return velicinaStrane;
    }

    
    public void setVelicinaStrane(int velicinaStrane) {
        this.velicinaStrane = velicinaStrane;
    }
}
