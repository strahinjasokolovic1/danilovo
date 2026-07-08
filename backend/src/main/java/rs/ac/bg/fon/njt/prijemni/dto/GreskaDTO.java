package rs.ac.bg.fon.njt.prijemni.dto;

import java.io.Serializable;
import java.time.LocalDateTime;
public class GreskaDTO implements Serializable {
    private LocalDateTime timestamp;
    private int status;
    private String poruka;

    
    public GreskaDTO() {
    }

    
    public GreskaDTO(LocalDateTime timestamp, int status, String poruka) {
        this.timestamp = timestamp;
        this.status = status;
        this.poruka = poruka;
    }

    
    public LocalDateTime getTimestamp() {
        return timestamp;
    }

    
    public void setTimestamp(LocalDateTime timestamp) {
        this.timestamp = timestamp;
    }

    
    public int getStatus() {
        return status;
    }

    
    public void setStatus(int status) {
        this.status = status;
    }

    
    public String getPoruka() {
        return poruka;
    }

    
    public void setPoruka(String poruka) {
        this.poruka = poruka;
    }
}
