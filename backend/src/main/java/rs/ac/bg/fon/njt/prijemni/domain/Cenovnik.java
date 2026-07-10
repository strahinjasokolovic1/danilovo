package rs.ac.bg.fon.njt.prijemni.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.LocalDate;

/**
 * Cenovnik (jaki objekat) - jedan verzionisan cenovnik sa periodom vazenja
 * [datumOd, datumDo]. Cene po tipu ispita ne drze se ovde, vec u asocijativnoj
 * klasi {@link StavkaCenovnika} koja predstavlja vezu Cenovnik–TipIspita.
 * Prijava snapshotuje cenu iz cenovnika koji vazi na datum prijave.
 */
@Entity
@Table(name = "cenovnik")
public class Cenovnik {

    @Id
    @Column(name = "idcenovnik")
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long idCenovnik;

    // period vazenja cenovnika (null = otvorena granica)
    @Column(name = "datumod")
    private LocalDate datumOd;
    @Column(name = "datumdo")
    private LocalDate datumDo;

    public Cenovnik() {
    }

    public Cenovnik(Long idCenovnik, LocalDate datumOd, LocalDate datumDo) {
        this.idCenovnik = idCenovnik;
        this.datumOd = datumOd;
        this.datumDo = datumDo;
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

    @Override
    public String toString() {
        return "Cenovnik{" + "idCenovnik=" + idCenovnik + ", datumOd=" + datumOd + ", datumDo=" + datumDo + '}';
    }
}
