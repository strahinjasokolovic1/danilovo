package rs.ac.bg.fon.njt.prijemni.service;

import rs.ac.bg.fon.njt.prijemni.dto.StatistikaDTO;

/**
 * Apstraktni servis (ugovor biznis logike) za prikupljanje statistike i podataka za grafikone.
 * Koristi se od strane administatora za pregled stanja prijava, uplata i termina.
 */
public interface StatistikaService {

    /**
     * Prikuplja osnovnu statistiku o prijavama (administratorska operacija).
     * Uključuje: broj prijava po statusu, vrsti ispita, terminu,
     * te ukupan prihod od uplata.
     *
     * @return DTO sa svim podacima za grafikone
     */
    StatistikaDTO getStatistika();
}
