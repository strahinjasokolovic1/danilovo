package rs.ac.bg.fon.njt.prijemni.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.LocalDate;
import java.time.LocalTime;
import rs.ac.bg.fon.njt.prijemni.enums.VrstaIspita;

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
    @Column(name = "vrstaispita")
    @Enumerated(EnumType.STRING)
    private VrstaIspita vrstaIspita;
    @Column(name = "adresa")
    private String adresa;

    public Termin() {
    }

    public Termin(Long idTermin, LocalDate datum, LocalTime vremePocetka, VrstaIspita vrstaIspita, String adresa) {
        this.idTermin = idTermin;
        this.datum = datum;
        this.vremePocetka = vremePocetka;
        this.vrstaIspita = vrstaIspita;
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

    public VrstaIspita getVrstaIspita() {
        return vrstaIspita;
    }

    public void setVrstaIspita(VrstaIspita vrstaIspita) {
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
                + ", vrstaIspita=" + vrstaIspita + ", adresa=" + adresa + '}';
    }
}
