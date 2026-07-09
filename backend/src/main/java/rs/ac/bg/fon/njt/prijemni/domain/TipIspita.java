package rs.ac.bg.fon.njt.prijemni.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "tipispita")
public class TipIspita {

    @Id
    @Column(name = "idtipispita")
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long idTipIspita;

    @Column(name = "naziv", nullable = false, unique = true)
    private String naziv;

    public TipIspita() {
    }

    public TipIspita(Long idTipIspita, String naziv) {
        this.idTipIspita = idTipIspita;
        this.naziv = naziv;
    }

    public Long getIdTipIspita() {
        return idTipIspita;
    }

    public void setIdTipIspita(Long idTipIspita) {
        this.idTipIspita = idTipIspita;
    }

    public String getNaziv() {
        return naziv;
    }

    public void setNaziv(String naziv) {
        this.naziv = naziv;
    }

    @Override
    public String toString() {
        return "TipIspita{" + "idTipIspita=" + idTipIspita + ", naziv=" + naziv + '}';
    }
}
