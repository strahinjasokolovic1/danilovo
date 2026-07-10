package rs.ac.bg.fon.njt.prijemni.dto;

import jakarta.validation.constraints.NotNull;
import java.io.Serializable;

/**
 * Ulazni DTO za dodavanje jedne stavke (termina) u prijavu koja je u kreiranju.
 */
public class DodajStavkuDTO implements Serializable {

    @NotNull(message = "Id termina je obavezan")
    private Long terminId;

    public DodajStavkuDTO() {
    }

    public DodajStavkuDTO(Long terminId) {
        this.terminId = terminId;
    }

    public Long getTerminId() {
        return terminId;
    }

    public void setTerminId(Long terminId) {
        this.terminId = terminId;
    }
}
