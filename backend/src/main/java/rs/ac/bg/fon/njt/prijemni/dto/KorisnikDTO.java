package rs.ac.bg.fon.njt.prijemni.dto;

import java.io.Serializable;
import rs.ac.bg.fon.njt.prijemni.enums.Uloga;
public class KorisnikDTO implements Serializable {
    private Long idKorisnik;
    private String ime;
    private String prezime;
    private String email;
    private String username;
    private Uloga uloga;

    
    public KorisnikDTO() {
    }

    
    public KorisnikDTO(Long idKorisnik, String ime, String prezime, String email, String username, Uloga uloga) {
        this.idKorisnik = idKorisnik;
        this.ime = ime;
        this.prezime = prezime;
        this.email = email;
        this.username = username;
        this.uloga = uloga;
    }

    
    public Long getIdKorisnik() {
        return idKorisnik;
    }

    
    public void setIdKorisnik(Long idKorisnik) {
        this.idKorisnik = idKorisnik;
    }

    
    public String getIme() {
        return ime;
    }

    
    public void setIme(String ime) {
        this.ime = ime;
    }

    
    public String getPrezime() {
        return prezime;
    }

    
    public void setPrezime(String prezime) {
        this.prezime = prezime;
    }

    
    public String getEmail() {
        return email;
    }

    
    public void setEmail(String email) {
        this.email = email;
    }

    
    public String getUsername() {
        return username;
    }

    
    public void setUsername(String username) {
        this.username = username;
    }

    
    public Uloga getUloga() {
        return uloga;
    }

    
    public void setUloga(Uloga uloga) {
        this.uloga = uloga;
    }
}
