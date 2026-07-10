package rs.ac.bg.fon.njt.prijemni.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import java.io.Serializable;
import java.util.Objects;

/**
 * Slozeni (kompozitni) primarni kljuc slabog objekta {@link StavkaPrijave}.
 * Cine ga identifikator jakog objekta (prijavaId - popunjava se preko @MapsId
 * iz veze ka {@link Prijava}) i redni broj stavke unutar te prijave (idStavka).
 */
@Embeddable
public class StavkaPrijaveId implements Serializable {

    // id prijave (jaki objekat); mapira ga @MapsId preko join kolone 'prijavaid'
    private Long prijavaId;
    // redni broj stavke unutar prijave (1, 2, 3, ...)
    @Column(name = "idstavka")
    private Long idStavka;

    public StavkaPrijaveId() {
    }

    public StavkaPrijaveId(Long prijavaId, Long idStavka) {
        this.prijavaId = prijavaId;
        this.idStavka = idStavka;
    }

    public Long getPrijavaId() {
        return prijavaId;
    }

    public void setPrijavaId(Long prijavaId) {
        this.prijavaId = prijavaId;
    }

    public Long getIdStavka() {
        return idStavka;
    }

    public void setIdStavka(Long idStavka) {
        this.idStavka = idStavka;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (o == null || getClass() != o.getClass()) {
            return false;
        }
        StavkaPrijaveId that = (StavkaPrijaveId) o;
        return Objects.equals(prijavaId, that.prijavaId) && Objects.equals(idStavka, that.idStavka);
    }

    @Override
    public int hashCode() {
        return Objects.hash(prijavaId, idStavka);
    }

    @Override
    public String toString() {
        return "StavkaPrijaveId{" + "prijavaId=" + prijavaId + ", idStavka=" + idStavka + '}';
    }
}
