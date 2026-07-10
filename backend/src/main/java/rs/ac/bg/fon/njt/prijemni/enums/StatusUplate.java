package rs.ac.bg.fon.njt.prijemni.enums;

/**
 * Enum koji predstavlja status prilozene uplate (dokaza o uplati).
 * NA_CEKANJU = kandidat prilozio dokaz, ceka proveru administratora;
 * ODOBRENA = administrator prihvatio uplatu; ODBIJENA = administrator odbio.
 */
public enum StatusUplate {

    NA_CEKANJU, ODOBRENA, ODBIJENA;
}
