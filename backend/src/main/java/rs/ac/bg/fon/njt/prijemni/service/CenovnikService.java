package rs.ac.bg.fon.njt.prijemni.service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import rs.ac.bg.fon.njt.prijemni.dto.CenovnikDTO;

/**
 * Apstraktni servis (ugovor biznis logike) za rad sa cenovnikom.
 * Pored citanja i izmene cenovnika, izlaze i operacije nad asocijativnom klasom
 * StavkaCenovnika (cena po tipu ispita) koje koriste drugi servisi - stavka
 * cenovnika nema svoj repozitorijum, pa se njome upravlja preko jakog objekta
 * (Cenovnik), u ovom servisu.
 */
public interface CenovnikService {

    /**
     * Vraca sve cenovnike sa njihovim stavkama (cenama po tipu ispita).
     *
     * @return lista cenovnika kao DTO
     */
    List<CenovnikDTO> getAll();

    /**
     * Kreira novu verziju cenovnika sa datim periodom vazenja i stavkama
     * (cene po tipu ispita). Kreiraju se novi red cenovnika i nove stavke.
     * Period ne sme da se preklapa sa nekim postojecim cenovnikom.
     *
     * @param cenovnik novi cenovnik (datum od/do i stavke sa cenama)
     * @return kreiran cenovnik kao DTO
     * @throws rs.ac.bg.fon.njt.prijemni.exception.ConflictException ako se period preklapa sa postojecim cenovnikom
     */
    CenovnikDTO kreiraj(CenovnikDTO cenovnik);

    /**
     * Menja period vazenja cenovnika i cene njegovih stavki. Dozvoljeno samo za
     * cenovnike koji trenutno ne vaze (buduce ili istekle verzije) - vazeci
     * cenovnik se ne sme menjati jer nove prijave snapshotuju cenu iz njega.
     * Novi period ne sme da se preklapa sa nekim drugim cenovnikom.
     *
     * @param idCenovnik identifikator cenovnika
     * @param cenovnik novi podaci (datum od/do i stavke sa cenama)
     * @return izmenjen cenovnik kao DTO
     * @throws rs.ac.bg.fon.njt.prijemni.exception.NotFoundException ako cenovnik ne postoji
     * @throws rs.ac.bg.fon.njt.prijemni.exception.ConflictException ako je cenovnik vazeci ili se novi period preklapa
     */
    CenovnikDTO izmeni(Long idCenovnik, CenovnikDTO cenovnik);

    /**
     * Brise cenovnik (i sve njegove stavke). Dozvoljeno samo za cenovnike koji
     * trenutno ne vaze (buduce ili istekle verzije) - vazeci cenovnik se ne sme
     * brisati.
     *
     * @param idCenovnik identifikator cenovnika
     * @throws rs.ac.bg.fon.njt.prijemni.exception.NotFoundException ako cenovnik ne postoji
     * @throws rs.ac.bg.fon.njt.prijemni.exception.ConflictException ako je cenovnik vazeci
     */
    void obrisi(Long idCenovnik);

    /**
     * Cena za dati tip ispita iz cenovnika koji vazi na dati datum (ili null).
     *
     * @param tipIspitaId identifikator tipa ispita
     * @param datum datum za koji se trazi vazeca cena
     * @return cena ili null ako nije definisana
     */
    BigDecimal cenaZa(Long tipIspitaId, LocalDate datum);

    /**
     * Postavlja (upsert) cenu za tip ispita u trenutno vazecem cenovniku;
     * ako vazeci cenovnik ne postoji, kreira ga (otvorenog kraja).
     *
     * @param tipIspitaId identifikator tipa ispita
     * @param cena cena tog tipa ispita
     */
    void postaviCenu(Long tipIspitaId, BigDecimal cena);

    /**
     * Brise sve stavke cenovnika (u svim cenovnicima) za dati tip ispita.
     *
     * @param tipIspitaId identifikator tipa ispita
     */
    void obrisiStavkeZaTip(Long tipIspitaId);
}
