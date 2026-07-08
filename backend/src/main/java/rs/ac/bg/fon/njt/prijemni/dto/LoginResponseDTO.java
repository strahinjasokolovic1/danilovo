package rs.ac.bg.fon.njt.prijemni.dto;

import java.io.Serializable;
import rs.ac.bg.fon.njt.prijemni.enums.Uloga;


public class LoginResponseDTO implements Serializable {
    private String token;
    private Long idKorisnik;
    private String ime;
    private String prezime;
    private String username;
    private Uloga uloga;

    
    public LoginResponseDTO() {
    }

    
    public LoginResponseDTO(String token, Long idKorisnik, String ime, String prezime, String username, Uloga uloga) {
        this.token = token;
        this.idKorisnik = idKorisnik;
        this.ime = ime;
        this.prezime = prezime;
        this.username = username;
        this.uloga = uloga;
    }

    
    public String getToken() {
        return token;
    }

    
    public void setToken(String token) {
        this.token = token;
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
