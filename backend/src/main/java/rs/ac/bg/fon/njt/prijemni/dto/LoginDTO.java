package rs.ac.bg.fon.njt.prijemni.dto;

import jakarta.validation.constraints.NotBlank;
import java.io.Serializable;
public class LoginDTO implements Serializable {
    @NotBlank(message = "Korisnicko ime je obavezno")
    private String username;
    @NotBlank(message = "Lozinka je obavezna")
    private String password;

    
    public LoginDTO() {
    }

    
    public LoginDTO(String username, String password) {
        this.username = username;
        this.password = password;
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
