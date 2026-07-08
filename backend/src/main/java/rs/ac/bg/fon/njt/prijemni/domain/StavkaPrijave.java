package rs.ac.bg.fon.njt.prijemni.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import java.math.BigDecimal;

@Entity
@Table(name = "stavkaprijave")
public class StavkaPrijave {

    @Id
    @Column(name = "idstavka")
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long idStavka;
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

    public StavkaPrijave(Long idStavka, Prijava prijava, Termin termin, BigDecimal cena) {
        this.idStavka = idStavka;
        this.prijava = prijava;
        this.termin = termin;
        this.cena = cena;
    }

    public Long getIdStavka() {
        return idStavka;
    }

    public void setIdStavka(Long idStavka) {
        this.idStavka = idStavka;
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
        return "StavkaPrijave{" + "idStavka=" + idStavka + ", termin=" + termin + ", cena=" + cena + '}';
    }
}
