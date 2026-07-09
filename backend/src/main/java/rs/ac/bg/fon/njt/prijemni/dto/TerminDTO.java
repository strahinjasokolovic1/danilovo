package rs.ac.bg.fon.njt.prijemni.dto;

import jakarta.validation.constraints.FutureOrPresent;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.io.Serializable;
import java.time.LocalDate;
import java.time.LocalTime;


public class TerminDTO implements Serializable {
    private Long idTermin;
    @NotNull(message = "Datum je obavezan")
    @FutureOrPresent(message = "Datum ne sme biti u proslosti")
    private LocalDate datum;
    @NotNull(message = "Vreme pocetka je obavezno")
    private LocalTime vremePocetka;
    @NotNull(message = "Tip ispita je obavezan")
    private Long tipIspitaId;
    private String vrstaIspita;
    @NotBlank(message = "Adresa je obavezna")
    @Size(max = 255, message = "Adresa moze imati najvise 255 karaktera")
    private String adresa;

    
    public TerminDTO() {
    }

    
    public TerminDTO(Long idTermin, LocalDate datum, LocalTime vremePocetka,
            Long tipIspitaId, String vrstaIspita, String adresa) {
        this.idTermin = idTermin;
        this.datum = datum;
        this.vremePocetka = vremePocetka;
        this.tipIspitaId = tipIspitaId;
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

    public Long getTipIspitaId() {
        return tipIspitaId;
    }

    public void setTipIspitaId(Long tipIspitaId) {
        this.tipIspitaId = tipIspitaId;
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
}
