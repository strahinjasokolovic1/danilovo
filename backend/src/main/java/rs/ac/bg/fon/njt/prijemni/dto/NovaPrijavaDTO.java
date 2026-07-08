package rs.ac.bg.fon.njt.prijemni.dto;

import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import java.io.Serializable;
import java.util.List;
public class NovaPrijavaDTO implements Serializable {
    @NotEmpty(message = "Morate izabrati bar jedan termin")
    private List<@NotNull(message = "Id termina ne sme biti null") Long> terminIdList;

    
    public NovaPrijavaDTO() {
    }

    
    public NovaPrijavaDTO(List<Long> terminIdList) {
        this.terminIdList = terminIdList;
    }

    
    public List<Long> getTerminIdList() {
        return terminIdList;
    }

    
    public void setTerminIdList(List<Long> terminIdList) {
        this.terminIdList = terminIdList;
    }
}
