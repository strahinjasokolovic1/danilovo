package rs.ac.bg.fon.njt.prijemni.service.impl;

import com.lowagie.text.Document;
import com.lowagie.text.DocumentException;
import com.lowagie.text.Element;
import com.lowagie.text.Font;
import com.lowagie.text.Phrase;
import com.lowagie.text.Rectangle;
import com.lowagie.text.pdf.BaseFont;
import com.lowagie.text.pdf.ColumnText;
import com.lowagie.text.pdf.PdfContentByte;
import com.lowagie.text.pdf.PdfWriter;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.math.BigDecimal;
import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.util.Locale;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;
import rs.ac.bg.fon.njt.prijemni.domain.Korisnik;
import rs.ac.bg.fon.njt.prijemni.domain.Prijava;

/**
 * @Component koji generise popunjen "Nalog za uplatu" (Obrazac br. 1) kao PDF.
 * PDF se koristi kao prilog uz e-mail uplatnicu. Crtanje se radi rucno preko
 * OpenPDF (iText) API-ja, na fiksno dimenzionisanom obrascu. Font sa cirilicom
 * ucitava se iz sistemskog fajla; ako nije dostupan koristi se ugradjeni Helvetica.
 */
// crta popunjen "Nalog za uplatu" (Obrazac br. 1) kao PDF - prilog uz e-mail uplatnicu
@Component
public class UplatnicaPdfGenerator {

    // logger za upozorenja (npr. kada sistemski font nije dostupan)
    private static final Logger log = LoggerFactory.getLogger(UplatnicaPdfGenerator.class);

    // sistemski font sa cirilicom (ugradjeni Helvetica nema cirilicu ni nasa latinicna slova)
    // putanja do obicnog (regular) fonta
    private static final String FONT_PUTANJA = "C:/Windows/Fonts/arial.ttf";
    // putanja do podebljanog (bold) fonta
    private static final String FONT_BOLD_PUTANJA = "C:/Windows/Fonts/arialbd.ttf";

    // naziv primaoca uplate
    private static final String PRIMALAC_NAZIV = "Fakultet organizacionih nauka";
    // adresa primaoca uplate
    private static final String PRIMALAC_ADRESA = "Jove Ilića 154, Beograd";
    // broj racuna primaoca
    private static final String RACUN_PRIMAOCA = "840-1344666-69";
    // sifra placanja na nalogu
    private static final String SIFRA_PLACANJA = "189";
    // valuta iznosa
    private static final String VALUTA = "RSD";

    // dimenzije obrasca u tackama (sirok, nizak pravougaonik kao pravi nalog)
    // sirina obrasca u tackama
    private static final float SIRINA = 660f;
    // visina obrasca u tackama
    private static final float VISINA = 320f;

    // ucitani obican (regular) font za tekst
    private final BaseFont osnovni;
    // ucitani podebljani (bold) font za naslove/iznos
    private final BaseFont podebljani;

    /**
     * Konstruktor: ucitava obican i podebljani font pri kreiranju komponente.
     * Ako sistemski font nije dostupan, ucitajFont vraca ugradjeni Helvetica.
     */
    public UplatnicaPdfGenerator() {
        this.osnovni = ucitajFont(FONT_PUTANJA);
        this.podebljani = ucitajFont(FONT_BOLD_PUTANJA);
    }

    /**
     * Generise PDF nalog za uplatu za datu prijavu i kandidata.
     * Kreira dokument fiksnih dimenzija, upisuje ga u bajt-niz i crta tri celine:
     * levu kolonu (uplatilac/svrha/primalac), desnu kolonu (iznos, racun, poziv na broj)
     * i podnozje. Dokument se uvek zatvara u finally bloku.
     *
     * @param prijava prijava (izvor iznosa i poziva na broj)
     * @param kandidat kandidat (uplatilac: ime, prezime, email)
     * @return PDF sadrzaj kao niz bajtova
     * @throws IllegalStateException ako generisanje PDF-a ne uspe (DocumentException)
     */
    public byte[] generisi(Prijava prijava, Korisnik kandidat) {
        Document dokument = new Document(new Rectangle(SIRINA, VISINA));
        ByteArrayOutputStream izlaz = new ByteArrayOutputStream();
        try {
            PdfWriter writer = PdfWriter.getInstance(dokument, izlaz);
            dokument.open();
            PdfContentByte platno = writer.getDirectContent();
            nacrtajLevuKolonu(platno, prijava, kandidat);
            nacrtajDesnuKolonu(platno, prijava);
            nacrtajPodnozje(platno);
        } catch (DocumentException ex) {
            throw new IllegalStateException("Generisanje PDF uplatnice nije uspelo", ex);
        } finally {
            dokument.close();
        }
        return izlaz.toByteArray();
    }

    /**
     * Crta levu kolonu obrasca: polja uplatioca, svrhe uplate i primaoca.
     *
     * @param platno PDF platno za crtanje
     * @param prijava prijava (broj prijave u svrsi uplate)
     * @param kandidat kandidat (ime, prezime, email uplatioca)
     */
    // uplatilac, svrha uplate, primalac
    private void nacrtajLevuKolonu(PdfContentByte platno, Prijava prijava, Korisnik kandidat) {
        tekst(platno, "уплатилац", 25, 292, osnovni, 8);
        okvir(platno, 25, 232, 320, 288);
        tekst(platno, kandidat.getIme() + " " + kandidat.getPrezime(), 32, 268, osnovni, 10);
        tekst(platno, kandidat.getEmail(), 32, 252, osnovni, 10);

        tekst(platno, "сврха уплате", 25, 222, osnovni, 8);
        okvir(platno, 25, 162, 320, 218);
        tekst(platno, "Prijava za probni prijemni ispit", 32, 198, osnovni, 10);
        tekst(platno, "prijava br. " + prijava.getIdPrijava(), 32, 182, osnovni, 10);

        tekst(platno, "прималац", 25, 152, osnovni, 8);
        okvir(platno, 25, 92, 320, 148);
        tekst(platno, PRIMALAC_NAZIV, 32, 128, osnovni, 10);
        tekst(platno, PRIMALAC_ADRESA, 32, 112, osnovni, 10);
    }

    /**
     * Crta desnu kolonu obrasca: naslov, sifru placanja, valutu i iznos,
     * racun primaoca, te model i poziv na broj (id prijave).
     *
     * @param platno PDF platno za crtanje
     * @param prijava prijava (iznos i poziv na broj)
     */
    // naslov, sifra placanja / valuta / iznos, racun primaoca, model i poziv na broj
    private void nacrtajDesnuKolonu(PdfContentByte platno, Prijava prijava) {
        tekstDesno(platno, "НАЛОГ ЗА УПЛАТУ", 635, 294, podebljani, 15);

        tekst(platno, "шифра", 340, 279, osnovni, 8);
        tekst(platno, "плаћања", 340, 270, osnovni, 8);
        tekst(platno, "валута", 430, 270, osnovni, 8);
        tekst(platno, "износ", 492, 270, osnovni, 8);
        okvir(platno, 340, 244, 420, 266);
        okvir(platno, 430, 244, 482, 266);
        okvir(platno, 492, 244, 635, 266);
        tekst(platno, SIFRA_PLACANJA, 348, 251, osnovni, 10);
        tekst(platno, VALUTA, 438, 251, osnovni, 10);
        tekstDesno(platno, "= " + formatirajIznos(prijava.getUkupnaCena()), 627, 251, podebljani, 10);

        tekst(platno, "рачун примаоца", 340, 232, osnovni, 8);
        okvir(platno, 340, 206, 635, 228);
        tekst(platno, RACUN_PRIMAOCA, 348, 213, osnovni, 10);

        tekst(platno, "модел и позив на број (одобрење)", 340, 194, osnovni, 8);
        okvir(platno, 340, 168, 380, 190);
        okvir(platno, 390, 168, 635, 190);
        tekst(platno, String.valueOf(prijava.getIdPrijava()), 398, 175, osnovni, 10);
    }

    /**
     * Crta podnozje obrasca: linije za potpis, mesto/datum prijema i datum valute,
     * te centriran naziv obrasca.
     *
     * @param platno PDF platno za crtanje
     */
    // potpis, mesto/datum prijema, datum valute, naziv obrasca
    private void nacrtajPodnozje(PdfContentByte platno) {
        linija(platno, 25, 58, 175);
        tekst(platno, "печат и потпис уплатиоца", 25, 47, osnovni, 8);

        linija(platno, 210, 38, 360);
        tekst(platno, "место и датум пријема", 245, 27, osnovni, 8);

        linija(platno, 480, 38, 610);
        tekst(platno, "датум валуте", 518, 27, osnovni, 8);

        tekstCentrirano(platno, "Образац бр. 1", SIRINA / 2, 10, osnovni, 8);
    }

    /**
     * Formatira iznos u srpski zapis ('2500.00' -> '2.500,00').
     *
     * @param iznos iznos za formatiranje
     * @return iznos kao string u srpskom formatu
     */
    // '2500.00' -> '2.500,00' (srpski format iznosa)
    private String formatirajIznos(BigDecimal iznos) {
        DecimalFormat format = new DecimalFormat("#,##0.00",
                DecimalFormatSymbols.getInstance(Locale.forLanguageTag("sr-RS")));
        return format.format(iznos);
    }

    /**
     * Ucitava TrueType font sa date putanje (sa cirilicom, ugradjen u PDF).
     * Ako font nije dostupan, loguje upozorenje i vraca ugradjeni Helvetica;
     * ako ni on nije dostupan, baca IllegalStateException.
     *
     * @param putanja putanja do fajla fonta
     * @return ucitani BaseFont
     * @throws IllegalStateException ako ni ugradjeni PDF font nije dostupan
     */
    private BaseFont ucitajFont(String putanja) {
        try {
            return BaseFont.createFont(putanja, BaseFont.IDENTITY_H, BaseFont.EMBEDDED);
        } catch (DocumentException | IOException ex) {
            // bez sistemskog fonta cirilica se ne iscrtava, ali generisanje ne sme da pukne
            log.warn("Font {} nije dostupan, koristi se ugradjeni Helvetica: {}", putanja, ex.getMessage());
            try {
                return BaseFont.createFont();
            } catch (DocumentException | IOException neocekivana) {
                throw new IllegalStateException("Ni ugradjeni PDF font nije dostupan", neocekivana);
            }
        }
    }

    /**
     * Ispisuje tekst levo poravnat na datoj poziciji.
     *
     * @param platno PDF platno
     * @param sadrzaj tekst za ispis
     * @param x x koordinata (leva ivica)
     * @param y y koordinata
     * @param font font teksta
     * @param velicina velicina fonta
     */
    private void tekst(PdfContentByte platno, String sadrzaj, float x, float y, BaseFont font, float velicina) {
        ColumnText.showTextAligned(platno, Element.ALIGN_LEFT,
                new Phrase(sadrzaj, new Font(font, velicina)), x, y, 0);
    }

    /**
     * Ispisuje tekst desno poravnat u odnosu na datu x poziciju.
     *
     * @param platno PDF platno
     * @param sadrzaj tekst za ispis
     * @param x x koordinata (desna ivica)
     * @param y y koordinata
     * @param font font teksta
     * @param velicina velicina fonta
     */
    private void tekstDesno(PdfContentByte platno, String sadrzaj, float x, float y, BaseFont font, float velicina) {
        ColumnText.showTextAligned(platno, Element.ALIGN_RIGHT,
                new Phrase(sadrzaj, new Font(font, velicina)), x, y, 0);
    }

    /**
     * Ispisuje tekst centrirano oko date x pozicije.
     *
     * @param platno PDF platno
     * @param sadrzaj tekst za ispis
     * @param x x koordinata (centar)
     * @param y y koordinata
     * @param font font teksta
     * @param velicina velicina fonta
     */
    private void tekstCentrirano(PdfContentByte platno, String sadrzaj, float x, float y, BaseFont font, float velicina) {
        ColumnText.showTextAligned(platno, Element.ALIGN_CENTER,
                new Phrase(sadrzaj, new Font(font, velicina)), x, y, 0);
    }

    /**
     * Crta pravougaoni okvir (od donjeg-levog do gornjeg-desnog ugla).
     *
     * @param platno PDF platno
     * @param x1 leva x koordinata
     * @param y1 donja y koordinata
     * @param x2 desna x koordinata
     * @param y2 gornja y koordinata
     */
    private void okvir(PdfContentByte platno, float x1, float y1, float x2, float y2) {
        platno.rectangle(x1, y1, x2 - x1, y2 - y1);
        platno.stroke();
    }

    /**
     * Crta horizontalnu liniju na datoj visini.
     *
     * @param platno PDF platno
     * @param x1 pocetna x koordinata
     * @param y y koordinata (visina linije)
     * @param x2 krajnja x koordinata
     */
    private void linija(PdfContentByte platno, float x1, float y, float x2) {
        platno.moveTo(x1, y);
        platno.lineTo(x2, y);
        platno.stroke();
    }
}
