package rs.ac.bg.fon.njt.prijemni.domain;

import jakarta.persistence.Embeddable;
import java.io.Serializable;
import java.util.Objects;

/**
 * Slozeni primarni kljuc asocijativne klase {@link StavkaCenovnika}.
 * Cine ga identifikatori oba jaka objekta veze: cenovnika i tipa ispita.
 * Oba dela se popunjavaju preko @MapsId iz odgovarajucih @ManyToOne veza.
 */
@Embeddable
public class StavkaCenovnikaId implements Serializable {

    // id cenovnika; mapira ga @MapsId preko join kolone 'cenovnikid'
    private Long cenovnikId;
    // id tipa ispita; mapira ga @MapsId preko join kolone 'tipispitaid'
    private Long tipIspitaId;

    public StavkaCenovnikaId() {
    }

    public StavkaCenovnikaId(Long cenovnikId, Long tipIspitaId) {
        this.cenovnikId = cenovnikId;
        this.tipIspitaId = tipIspitaId;
    }

    public Long getCenovnikId() {
        return cenovnikId;
    }

    public void setCenovnikId(Long cenovnikId) {
        this.cenovnikId = cenovnikId;
    }

    public Long getTipIspitaId() {
        return tipIspitaId;
    }

    public void setTipIspitaId(Long tipIspitaId) {
        this.tipIspitaId = tipIspitaId;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (o == null || getClass() != o.getClass()) {
            return false;
        }
        StavkaCenovnikaId that = (StavkaCenovnikaId) o;
        return Objects.equals(cenovnikId, that.cenovnikId) && Objects.equals(tipIspitaId, that.tipIspitaId);
    }

    @Override
    public int hashCode() {
        return Objects.hash(cenovnikId, tipIspitaId);
    }

    @Override
    public String toString() {
        return "StavkaCenovnikaId{" + "cenovnikId=" + cenovnikId + ", tipIspitaId=" + tipIspitaId + '}';
    }
}
