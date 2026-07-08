package rs.ac.bg.fon.njt.prijemni.service;

import java.util.List;
import rs.ac.bg.fon.njt.prijemni.dto.KorisnikDTO;
import rs.ac.bg.fon.njt.prijemni.dto.TerminDTO;
import rs.ac.bg.fon.njt.prijemni.enums.VrstaIspita;

/**
 * Apstraktni servis (ugovor biznis logike) za rad sa terminima probnog prijemnog ispita.
 * Definise CRUD operacije nad terminima i dobavljanje spiska prijavljenih kandidata.
 */
public interface TerminService {

    /**
     * Vraca sve termine, opciono filtrirane po vrsti ispita.
     *
     * @param vrstaIspita vrsta ispita za filtriranje; ako je null vracaju se svi termini
     * @return lista termina kao DTO
     */
    // vrstaIspita moze biti null = svi termini
    List<TerminDTO> getAll(VrstaIspita vrstaIspita);

    /**
     * Vraca jedan termin po identifikatoru.
     *
     * @param idTermin identifikator termina
     * @return trazeni termin kao DTO
     * @throws rs.ac.bg.fon.njt.prijemni.exception.NotFoundException ako termin ne postoji
     */
    TerminDTO getById(Long idTermin);

    /**
     * Dodaje novi termin.
     *
     * @param termin podaci novog termina (id se ignorise, dodeljuje ga baza)
     * @return sacuvani termin kao DTO
     */
    TerminDTO dodaj(TerminDTO termin);

    /**
     * Menja postojeci termin.
     *
     * @param idTermin identifikator termina koji se menja
     * @param termin novi podaci termina
     * @return izmenjeni termin kao DTO
     * @throws rs.ac.bg.fon.njt.prijemni.exception.NotFoundException ako termin ne postoji
     */
    TerminDTO izmeni(Long idTermin, TerminDTO termin);

    /**
     * Brise termin.
     *
     * @param idTermin identifikator termina
     * @throws rs.ac.bg.fon.njt.prijemni.exception.NotFoundException ako termin ne postoji
     * @throws rs.ac.bg.fon.njt.prijemni.exception.ConflictException ako termin ima vezane prijave
     */
    void obrisi(Long idTermin);

    /**
     * Vraca spisak kandidata koji su prijavljeni (sa evidentiranom uplatom) za dati termin.
     *
     * @param idTermin identifikator termina
     * @return lista kandidata kao DTO, bez duplikata
     * @throws rs.ac.bg.fon.njt.prijemni.exception.NotFoundException ako termin ne postoji
     */
    // spisak kandidata sa statusom PRIJAVLJEN za dati termin
    List<KorisnikDTO> getPrijavljeneKandidate(Long idTermin);

    /**
     * Generiše PDF sa spiskom prijavljenih kandidata za dati termin.
     *
     * @param idTermin identifikator termina
     * @return PDF sadržaj kao niz bajtova
     */
    byte[] exportPrijavljeneKandidatePdf(Long idTermin);
}
