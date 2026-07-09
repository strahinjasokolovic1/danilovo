package rs.ac.bg.fon.njt.prijemni.service;

import java.util.List;
import rs.ac.bg.fon.njt.prijemni.dto.TipIspitaDTO;

public interface TipIspitaService {

    List<TipIspitaDTO> getAll();

    TipIspitaDTO getById(Long idTipIspita);

    TipIspitaDTO dodaj(TipIspitaDTO tipIspita);

    TipIspitaDTO izmeni(Long idTipIspita, TipIspitaDTO tipIspita);

    void obrisi(Long idTipIspita);
}
