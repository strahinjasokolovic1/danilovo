package rs.ac.bg.fon.njt.prijemni.domain;

import jakarta.persistence.Column;
import jakarta.persistence.EmbeddedId;
import jakarta.persistence.Entity;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.MapsId;
import jakarta.persistence.Table;
import java.math.BigDecimal;
import rs.ac.bg.fon.njt.prijemni.id.StavkaCenovnikaId;

/**
 * Asocijativna klasa koja predstavlja vezu izmedju {@link Cenovnik}-a i
 * {@link TipIspita}-e, zajedno sa cenom tog tipa ispita u tom cenovniku.
 * Slozeni primarni kljuc {@link StavkaCenovnikaId} cine id cenovnika i id tipa
 * ispita; obe veze su @ManyToOne sa strane ove (slabe) klase i oba FK su ujedno
 * deo primarnog kljuca (@MapsId). Nema sopstveni repozitorijum - operacije idu
 * preko jakih objekata (Cenovnik), u okviru servisa cenovnika.
 */
@Entity
@Table(name = "stavkacenovnika")
public class StavkaCenovnika {

    @EmbeddedId
    private StavkaCenovnikaId id;

    @MapsId("cenovnikId")
    @ManyToOne
    @JoinColumn(name = "cenovnikid")
    private Cenovnik cenovnik;

    @MapsId("tipIspitaId")
    @ManyToOne
    @JoinColumn(name = "tipispitaid")
    private TipIspita tipIspita;

    @Column(name = "cena")
    private BigDecimal cena;

    public StavkaCenovnika() {
    }

    public StavkaCenovnika(StavkaCenovnikaId id, Cenovnik cenovnik, TipIspita tipIspita, BigDecimal cena) {
        this.id = id;
        this.cenovnik = cenovnik;
        this.tipIspita = tipIspita;
        this.cena = cena;
    }

    public StavkaCenovnikaId getId() {
        return id;
    }

    public void setId(StavkaCenovnikaId id) {
        this.id = id;
    }

    public Cenovnik getCenovnik() {
        return cenovnik;
    }

    public void setCenovnik(Cenovnik cenovnik) {
        this.cenovnik = cenovnik;
    }

    public TipIspita getTipIspita() {
        return tipIspita;
    }

    public void setTipIspita(TipIspita tipIspita) {
        this.tipIspita = tipIspita;
    }

    public BigDecimal getCena() {
        return cena;
    }

    public void setCena(BigDecimal cena) {
        this.cena = cena;
    }

    @Override
    public String toString() {
        return "StavkaCenovnika{" + "id=" + id + ", tipIspita=" + tipIspita + ", cena=" + cena + '}';
    }
}
