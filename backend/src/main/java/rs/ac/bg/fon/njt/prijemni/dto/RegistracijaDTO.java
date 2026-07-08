package rs.ac.bg.fon.njt.prijemni.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import java.io.Serializable;


public class RegistracijaDTO implements Serializable {
    @NotBlank(message = "Ime je obavezno")
    @Size(max = 100, message = "Ime moze imati najvise 100 karaktera")
    private String ime;
    @NotBlank(message = "Prezime je obavezno")
    @Size(max = 100, message = "Prezime moze imati najvise 100 karaktera")
    private String prezime;
    @NotBlank(message = "Email je obavezan")
    @Email(message = "Email nije u ispravnom formatu")
    @Size(max = 255, message = "Email moze imati najvise 255 karaktera")
    private String email;
    @NotBlank(message = "Korisnicko ime je obavezno")
    @Size(max = 100, message = "Korisnicko ime moze imati najvise 100 karaktera")
    private String username;
    @NotBlank(message = "Lozinka je obavezna")
    @Size(min = 6, max = 100, message = "Lozinka mora imati izmedju 6 i 100 karaktera")
    private String password;

    
    public RegistracijaDTO() {
    }

    
    public RegistracijaDTO(String ime, String prezime, String email, String username, String password) {
        this.ime = ime;
        this.prezime = prezime;
        this.email = email;
        this.username = username;
        this.password = password;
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

    
    public String getPassword() {
        return password;
    }

    
    public void setPassword(String password) {
        this.password = password;
    }
}
