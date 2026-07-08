package rs.ac.bg.fon.njt.prijemni.dto;

import java.math.BigDecimal;
import java.util.Map;


public class StatistikaDTO {

    private long ukupnoPrijava;
    private long prijavjenih;
    private long naCekanju;
    private long otkazanih;
    private BigDecimal ukupnoUplata;
    private Map<String, Long> prijavePoVrstiIspita;
    private Map<String, Long> prijavePoStatusu;
    private Map<Long, Long> prijavePoTerminu;

    public StatistikaDTO() {
    }

    public StatistikaDTO(long ukupnoPrijava, long prijavjenih, long naCekanju, long otkazanih,
            BigDecimal ukupnoUplata, Map<String, Long> prijavePoVrstiIspita,
            Map<String, Long> prijavePoStatusu, Map<Long, Long> prijavePoTerminu) {
        this.ukupnoPrijava = ukupnoPrijava;
        this.prijavjenih = prijavjenih;
        this.naCekanju = naCekanju;
        this.otkazanih = otkazanih;
        this.ukupnoUplata = ukupnoUplata;
        this.prijavePoVrstiIspita = prijavePoVrstiIspita;
        this.prijavePoStatusu = prijavePoStatusu;
        this.prijavePoTerminu = prijavePoTerminu;
    }

    public long getUkupnoPrijava() {
        return ukupnoPrijava;
    }

    public void setUkupnoPrijava(long ukupnoPrijava) {
        this.ukupnoPrijava = ukupnoPrijava;
    }

    public long getPrijavjenih() {
        return prijavjenih;
    }

    public void setPrijavjenih(long prijavjenih) {
        this.prijavjenih = prijavjenih;
    }

    public long getNaCekanju() {
        return naCekanju;
    }

    public void setNaCekanju(long naCekanju) {
        this.naCekanju = naCekanju;
    }

    public long getOtkazanih() {
        return otkazanih;
    }

    public void setOtkazanih(long otkazanih) {
        this.otkazanih = otkazanih;
    }

    public BigDecimal getUkupnoUplata() {
        return ukupnoUplata;
    }

    public void setUkupnoUplata(BigDecimal ukupnoUplata) {
        this.ukupnoUplata = ukupnoUplata;
    }

    public Map<String, Long> getPrijavePoVrstiIspita() {
        return prijavePoVrstiIspita;
    }

    public void setPrijavePoVrstiIspita(Map<String, Long> prijavePoVrstiIspita) {
        this.prijavePoVrstiIspita = prijavePoVrstiIspita;
    }

    public Map<String, Long> getPrijavePoStatusu() {
        return prijavePoStatusu;
    }

    public void setPrijavePoStatusu(Map<String, Long> prijavePoStatusu) {
        this.prijavePoStatusu = prijavePoStatusu;
    }

    public Map<Long, Long> getPrijavePoTerminu() {
        return prijavePoTerminu;
    }

    public void setPrijavePoTerminu(Map<Long, Long> prijavePoTerminu) {
        this.prijavePoTerminu = prijavePoTerminu;
    }
}
