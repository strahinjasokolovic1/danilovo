package rs.ac.bg.fon.njt.prijemni.service.impl;

import jakarta.mail.MessagingException;
import jakarta.mail.internet.MimeMessage;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.mail.MailPreparationException;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Service;
import rs.ac.bg.fon.njt.prijemni.domain.Korisnik;
import rs.ac.bg.fon.njt.prijemni.domain.Prijava;
import rs.ac.bg.fon.njt.prijemni.service.EmailService;

/**
 * @Service implementacija {@link EmailService}.
 * Sastavlja i salje e-mail kandidatu sa popunjenim nalogom za uplatu (PDF) u prilogu.
 * Zavisnosti (JavaMailSender, generator PDF-a i adresa posiljaoca) ubrizgavaju se
 * kroz konstruktor (constructor injection). Poziva se iz transakcione metode prijave,
 * ali eventualni neuspeh slanja hvata pozivalac (ne obara transakciju prijave).
 */
@Service
public class EmailServiceImpl implements EmailService {

    // Spring apstrakcija za slanje e-mail poruka (SMTP)
    private final JavaMailSender mailSender;
    // generator PDF naloga za uplatu (prilog e-maila)
    private final UplatnicaPdfGenerator uplatnicaPdfGenerator;
    // adresa posiljaoca, cita se iz konfiguracije (@Value ${mail.from})
    private final String posiljalac;

    /**
     * Konstruktor sa injektovanjem zavisnosti (constructor injection).
     *
     * @param mailSender Spring JavaMailSender za slanje e-maila
     * @param uplatnicaPdfGenerator generator PDF uplatnice
     * @param posiljalac adresa posiljaoca iz konfiguracije (@Value ${mail.from})
     */
    @Autowired
    public EmailServiceImpl(JavaMailSender mailSender, UplatnicaPdfGenerator uplatnicaPdfGenerator,
            @Value("${mail.from}") String posiljalac) {
        this.mailSender = mailSender;
        this.uplatnicaPdfGenerator = uplatnicaPdfGenerator;
        this.posiljalac = posiljalac;
    }

    /**
     * Salje kandidatu e-mail sa uplatnicom za datu prijavu.
     * Tok: (1) kreira MIME poruku; (2) pomocu MimeMessageHelper-a (multipart, UTF-8)
     * postavlja posiljaoca, primaoca (email kandidata), naslov i tekst sa podacima za
     * uplatu (primalac, svrha, iznos = ukupna cena, poziv na broj = id prijave);
     * (3) generise PDF nalog za uplatu i dodaje ga kao prilog; (4) salje poruku.
     * Greska u pripremi poruke (MessagingException) se pretvara u MailPreparationException.
     *
     * @param prijava prijava za koju se salje uplatnica (iznos, poziv na broj)
     * @param kandidat kandidat kome se salje e-mail (email, ime, prezime)
     * @throws MailPreparationException ako priprema poruke ne uspe
     */
    @Override
    public void posaljiUplatnicu(Prijava prijava, Korisnik kandidat) {
        MimeMessage poruka = mailSender.createMimeMessage();
        try {
            // multipart poruka: tekst + popunjen nalog za uplatu (PDF) u prilogu
            MimeMessageHelper pomocnik = new MimeMessageHelper(poruka, true, "UTF-8");
            pomocnik.setFrom(posiljalac);
            pomocnik.setTo(kandidat.getEmail());
            pomocnik.setSubject("Uplatnica za prijavu br. " + prijava.getIdPrijava());
            pomocnik.setText("Postovani/a " + kandidat.getIme() + " " + kandidat.getPrezime() + ",\n\n"
                    + "Uspesno ste se prijavili za probni prijemni ispit. U prilogu je popunjen nalog"
                    + " za uplatu (PDF). Podaci za uplatu:\n\n"
                    + "Primalac: Fakultet organizacionih nauka, Jove Ilica 154, Beograd\n"
                    + "Svrha uplate: Prijava za probni prijemni ispit\n"
                    + "Iznos: " + prijava.getUkupnaCena() + " RSD\n"
                    + "Poziv na broj: " + prijava.getIdPrijava() + "\n\n"
                    + "Nakon sto uplata bude evidentirana, naci cete se na spisku kandidata za izabrane termine.\n");
            byte[] pdf = uplatnicaPdfGenerator.generisi(prijava, kandidat);
            pomocnik.addAttachment("uplatnica-prijava-" + prijava.getIdPrijava() + ".pdf",
                    new ByteArrayResource(pdf));
        } catch (MessagingException ex) {
            throw new MailPreparationException("Priprema e-maila sa uplatnicom nije uspela", ex);
        }
        mailSender.send(poruka);
    }
}
