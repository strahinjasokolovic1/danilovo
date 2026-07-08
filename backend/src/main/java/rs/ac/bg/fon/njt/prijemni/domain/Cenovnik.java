package rs.ac.bg.fon.njt.prijemni.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.math.BigDecimal;
import rs.ac.bg.fon.njt.prijemni.enums.VrstaIspita;

@Entity
@Table(name = "cenovnik")
public class Cenovnik {

    @Id
    @Column(name = "idcenovnik")
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long idCenovnik;
    @Column(name = "vrstaispita", unique = true)
    @Enumerated(EnumType.STRING)
    private VrstaIspita vrstaIspita;
    @Column(name = "cena")
    private BigDecimal cena;

    public Cenovnik() {
    }

    public Cenovnik(Long idCenovnik, VrstaIspita vrstaIspita, BigDecimal cena) {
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

    @Override
    public String toString() {
        return "Cenovnik{" + "idCenovnik=" + idCenovnik + ", vrstaIspita=" + vrstaIspita + ", cena=" + cena + '}';
    }
}
