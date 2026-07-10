package rs.ac.bg.fon.njt.prijemni.domain;

import jakarta.persistence.Column;
import jakarta.persistence.EmbeddedId;
import jakarta.persistence.Entity;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.MapsId;
import jakarta.persistence.Table;
import java.math.BigDecimal;
import rs.ac.bg.fon.njt.prijemni.id.StavkaPrijaveId;

/**
 * Slab objekat - stavka prijave koja ne moze da postoji bez svoje {@link Prijava}.
 * Ima slozeni primarni kljuc {@link StavkaPrijaveId} (id prijave + redni broj
 * stavke). Veze se resavaju kao @ManyToOne sa strane slabog objekta: FK
 * 'prijavaid' je ujedno deo primarnog kljuca (@MapsId), a 'terminid' je obicna
 * referenca. Nema sopstveni repozitorijum - sve operacije nad stavkom idu preko
 * jakog objekta (Prijave), u okviru servisa prijave.
 */
@Entity
@Table(name = "stavkaprijave")
public class StavkaPrijave {

    @EmbeddedId
    private StavkaPrijaveId id;

    // veza ka jakom objektu: FK 'prijavaid' je ujedno deo primarnog kljuca
    @MapsId("prijavaId")
    @ManyToOne
    @JoinColumn(name = "prijavaid")
    private Prijava prijava;

    @ManyToOne
    @JoinColumn(name = "terminid")
    private Termin termin;

    @Column(name = "cena")
    private BigDecimal cena;

    public StavkaPrijave() {
    }

    public StavkaPrijave(StavkaPrijaveId id, Prijava prijava, Termin termin, BigDecimal cena) {
        this.id = id;
        this.prijava = prijava;
        this.termin = termin;
        this.cena = cena;
    }

    public StavkaPrijaveId getId() {
        return id;
    }

    public void setId(StavkaPrijaveId id) {
        this.id = id;
    }

    /** Pomocni pristup rednom broju stavke iz slozenog kljuca (moze biti null). */
    public Long getIdStavka() {
        return id == null ? null : id.getIdStavka();
    }

    public Prijava getPrijava() {
        return prijava;
    }

    public void setPrijava(Prijava prijava) {
        this.prijava = prijava;
    }

    public Termin getTermin() {
        return termin;
    }

    public void setTermin(Termin termin) {
        this.termin = termin;
    }

    public BigDecimal getCena() {
        return cena;
    }

    public void setCena(BigDecimal cena) {
        this.cena = cena;
    }

    @Override
    public String toString() {
        return "StavkaPrijave{" + "id=" + id + ", termin=" + termin + ", cena=" + cena + '}';
    }
}
