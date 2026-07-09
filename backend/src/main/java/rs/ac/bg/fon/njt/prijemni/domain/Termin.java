package rs.ac.bg.fon.njt.prijemni.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import java.time.LocalDate;
import java.time.LocalTime;

@Entity
@Table(name = "termin")
public class Termin {

    @Id
    @Column(name = "idtermin")
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long idTermin;
    @Column(name = "datum")
    private LocalDate datum;
    @Column(name = "vremepocetka")
    private LocalTime vremePocetka;
    @ManyToOne
    @JoinColumn(name = "tipispitaid")
    private TipIspita tipIspita;
    @Column(name = "vrstaispita")
    private String vrstaIspita;
    @Column(name = "adresa")
    private String adresa;

    public Termin() {
    }

    public Termin(Long idTermin, LocalDate datum, LocalTime vremePocetka, TipIspita tipIspita, String adresa) {
        this.idTermin = idTermin;
        this.datum = datum;
        this.vremePocetka = vremePocetka;
        setTipIspita(tipIspita);
        this.adresa = adresa;
    }

    public Long getIdTermin() {
        return idTermin;
    }

    public void setIdTermin(Long idTermin) {
        this.idTermin = idTermin;
    }

    public LocalDate getDatum() {
        return datum;
    }

    public void setDatum(LocalDate datum) {
        this.datum = datum;
    }

    public LocalTime getVremePocetka() {
        return vremePocetka;
    }

    public void setVremePocetka(LocalTime vremePocetka) {
        this.vremePocetka = vremePocetka;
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

    public String getAdresa() {
        return adresa;
    }

    public void setAdresa(String adresa) {
        this.adresa = adresa;
    }

    @Override
    public String toString() {
        return "Termin{" + "idTermin=" + idTermin + ", datum=" + datum + ", vremePocetka=" + vremePocetka
                + ", tipIspita=" + tipIspita + ", adresa=" + adresa + '}';
    }
}
