package rs.ac.bg.fon.njt.prijemni.dto;

import jakarta.validation.Valid;
import java.io.Serializable;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * DTO cenovnika: zaglavlje sa periodom vazenja [datumOd, datumDo] i listom
 * stavki (cena po tipu ispita). Stavke su asocijativna klasa Cenovnik–TipIspita.
 */
public class CenovnikDTO implements Serializable {

    private Long idCenovnik;
    private LocalDate datumOd;
    private LocalDate datumDo;
    @Valid
    private List<StavkaCenovnikaDTO> stavke = new ArrayList<>();

    public CenovnikDTO() {
    }

    public CenovnikDTO(Long idCenovnik, LocalDate datumOd, LocalDate datumDo, List<StavkaCenovnikaDTO> stavke) {
        this.idCenovnik = idCenovnik;
        this.datumOd = datumOd;
        this.datumDo = datumDo;
        this.stavke = stavke;
    }

    public Long getIdCenovnik() {
        return idCenovnik;
    }

    public void setIdCenovnik(Long idCenovnik) {
        this.idCenovnik = idCenovnik;
    }

    public LocalDate getDatumOd() {
        return datumOd;
    }

    public void setDatumOd(LocalDate datumOd) {
        this.datumOd = datumOd;
    }

    public LocalDate getDatumDo() {
        return datumDo;
    }

    public void setDatumDo(LocalDate datumDo) {
        this.datumDo = datumDo;
    }

    public List<StavkaCenovnikaDTO> getStavke() {
        return stavke;
    }

    public void setStavke(List<StavkaCenovnikaDTO> stavke) {
        this.stavke = stavke;
    }
}
