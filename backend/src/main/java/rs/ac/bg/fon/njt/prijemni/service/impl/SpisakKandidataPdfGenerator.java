package rs.ac.bg.fon.njt.prijemni.service.impl;

import com.lowagie.text.Document;
import com.lowagie.text.DocumentException;
import com.lowagie.text.Element;
import com.lowagie.text.Font;
import com.lowagie.text.PageSize;
import com.lowagie.text.Paragraph;
import com.lowagie.text.Phrase;
import com.lowagie.text.pdf.BaseFont;
import com.lowagie.text.pdf.PdfPCell;
import com.lowagie.text.pdf.PdfPTable;
import com.lowagie.text.pdf.PdfWriter;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.util.List;
import org.springframework.stereotype.Component;
import rs.ac.bg.fon.njt.prijemni.dto.KorisnikDTO;

/**
 * Generiše PDF sa spiskom prijavljenih kandidata za dati termin.
 */
@Component
public class SpisakKandidataPdfGenerator {

    private static final String FONT_PATH = "C:/Windows/Fonts/arial.ttf";

    public byte[] generisi(String nazivTermina, String datumTermina, List<KorisnikDTO> kandidati) {
        Document dokument = new Document(PageSize.A4);
        ByteArrayOutputStream izlaz = new ByteArrayOutputStream();
        try {
            PdfWriter.getInstance(dokument, izlaz);
            dokument.open();

            BaseFont font = ucitajFont();
            Font naslovFont = new Font(font, 16, Font.BOLD);
            Font tekstFont = new Font(font, 11, Font.NORMAL);
            Font zaglavljeFont = new Font(font, 11, Font.BOLD);

            dokument.add(new Paragraph("Spisak prijavljenih kandidata", naslovFont));
            dokument.add(new Paragraph(" "));
            dokument.add(new Paragraph("Termin: " + nazivTermina, tekstFont));
            dokument.add(new Paragraph("Datum: " + datumTermina, tekstFont));
            dokument.add(new Paragraph(" "));

            PdfPTable tabela = new PdfPTable(4);
            tabela.setWidthPercentage(100);
            tabela.setWidths(new float[]{1f, 2.5f, 2.5f, 3f});

            dodajCeliju(tabela, "#", zaglavljeFont);
            dodajCeliju(tabela, "Ime", zaglavljeFont);
            dodajCeliju(tabela, "Prezime", zaglavljeFont);
            dodajCeliju(tabela, "Email", zaglavljeFont);

            for (int i = 0; i < kandidati.size(); i++) {
                KorisnikDTO kandidat = kandidati.get(i);
                dodajCeliju(tabela, String.valueOf(i + 1), tekstFont);
                dodajCeliju(tabela, kandidat.getIme() == null ? "-" : kandidat.getIme(), tekstFont);
                dodajCeliju(tabela, kandidat.getPrezime() == null ? "-" : kandidat.getPrezime(), tekstFont);
                dodajCeliju(tabela, kandidat.getEmail() == null ? "-" : kandidat.getEmail(), tekstFont);
            }

            dokument.add(tabela);
        } catch (DocumentException ex) {
            throw new IllegalStateException("Generisanje PDF spiska kandidata nije uspelo", ex);
        } finally {
            dokument.close();
        }
        return izlaz.toByteArray();
    }

    private void dodajCeliju(PdfPTable tabela, String tekst, Font font) {
        PdfPCell celija = new PdfPCell(new Phrase(tekst, font));
        celija.setPadding(5);
        celija.setHorizontalAlignment(Element.ALIGN_LEFT);
        tabela.addCell(celija);
    }

    private BaseFont ucitajFont() {
        try {
            return BaseFont.createFont(FONT_PATH, BaseFont.IDENTITY_H, BaseFont.EMBEDDED);
        } catch (DocumentException | IOException ex) {
            try {
                return BaseFont.createFont(BaseFont.HELVETICA, BaseFont.WINANSI, BaseFont.NOT_EMBEDDED);
            } catch (DocumentException | IOException fallback) {
                throw new IllegalStateException("Neuspesno ucitavanje fonta za PDF", fallback);
            }
        }
    }
}
