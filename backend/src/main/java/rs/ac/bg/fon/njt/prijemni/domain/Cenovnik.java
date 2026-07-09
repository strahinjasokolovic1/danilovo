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
@Table(name = "cenovnik")
public class Cenovnik {

    @Id
    @Column(name = "idcenovnik")
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long idCenovnik;
    @ManyToOne
    @JoinColumn(name = "tipispitaid")
    private TipIspita tipIspita;
    @Column(name = "vrstaispita", unique = true)
    private String vrstaIspita;
    @Column(name = "cena")
    private BigDecimal cena;

    public Cenovnik() {
    }

    public Cenovnik(Long idCenovnik, TipIspita tipIspita, BigDecimal cena) {
        this.idCenovnik = idCenovnik;
        setTipIspita(tipIspita);
        this.cena = cena;
    }

    public Long getIdCenovnik() {
        return idCenovnik;
    }

    public void setIdCenovnik(Long idCenovnik) {
        this.idCenovnik = idCenovnik;
    }

    public TipIspita getTipIspita() {
        return tipIspita;
    }

    public void setTipIspita(TipIspita tipIspita) {
        this.tipIspita = tipIspita;
        this.vrstaIspita = tipIspita == null ? null : tipIspita.getNaziv();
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

    @Override
    public String toString() {
        return "Cenovnik{" + "idCenovnik=" + idCenovnik + ", tipIspita=" + tipIspita + ", cena=" + cena + '}';
    }
}
