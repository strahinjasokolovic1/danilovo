package rs.ac.bg.fon.njt.prijemni.enums;

/**
 * Enum koji predstavlja status prijave.
 *
 * Tok: U_KREIRANJU (draft, prijava se jos gradi) -&gt; NA_CEKANJU (finalizovana,
 * ceka uplatu) -&gt; NA_PROVERI (kandidat prilozio dokaz o uplati) -&gt; PRIJAVLJEN
 * (administrator odobrio uplatu) ili ODBIJENA (administrator odbio, konacno).
 * OTKAZANA = kandidat otkazao pre uplate.
 */
public enum StatusPrijave {

    U_KREIRANJU, NA_CEKANJU, NA_PROVERI, PRIJAVLJEN, ODBIJENA, OTKAZANA;
}
