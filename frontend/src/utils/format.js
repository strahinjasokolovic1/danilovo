// labele i formatiranje - jedini izvor prevoda enum vrednosti sa backenda

export const VRSTA_ISPITA_LABELE = {
  MATEMATIKA: 'Matematika',
  OPSTA_INFORMISANOST: 'Opšta informisanost',
};

export function nazivVrsteIspita(vrednost) {
  return VRSTA_ISPITA_LABELE[vrednost] ?? vrednost ?? '';
}

export const STATUS_LABELE = {
  U_KREIRANJU: 'U kreiranju',
  NA_CEKANJU: 'Na čekanju',
  NA_PROVERI: 'Čeka proveru',
  PRIJAVLJEN: 'Prijavljen',
  ODBIJENA: 'Odbijena',
  OTKAZANA: 'Otkazana',
};

// status prilozene uplate (dokaza o uplati)
export const STATUS_UPLATE_LABELE = {
  NA_CEKANJU: 'Čeka proveru',
  ODOBRENA: 'Odobrena',
  ODBIJENA: 'Odbijena',
};

// napomena: vizuelni stil (boje/ikonice) statusa je u utils/statusStyle.js

// '2026-11-21' -> '21.11.2026.'
export function formatDatum(isoDatum) {
  if (!isoDatum) {
    return '';
  }
  const [godina, mesec, dan] = isoDatum.split('-');
  return `${dan}.${mesec}.${godina}.`;
}

// '10:00:00' -> '10:00'
export function formatVreme(vreme) {
  if (!vreme) {
    return '';
  }
  return vreme.slice(0, 5);
}

// '2026-06-20T09:15:00' -> '20.06.2026. 09:15'
export function formatDatumVreme(isoDatumVreme) {
  if (!isoDatumVreme) {
    return '';
  }
  const [datum, vreme] = isoDatumVreme.split('T');
  return `${formatDatum(datum)} ${formatVreme(vreme)}`;
}

// 3000 -> '3.000,00 RSD'
export function formatCena(cena) {
  if (cena === null || cena === undefined) {
    return '';
  }
  const broj = Number(cena).toLocaleString('sr-RS', {
    minimumFractionDigits: 2,
    maximumFractionDigits: 2,
  });
  return `${broj} RSD`;
}

// jedinstveno izvlacenje poruke iz GreskaDTO odgovora backenda
export function izvuciPoruku(greska, podrazumevana) {
  if (!greska.response) {
    return 'Server nije dostupan. Proverite da li je backend pokrenut.';
  }
  return greska.response.data?.poruka || podrazumevana || 'Došlo je do greške. Pokušajte ponovo.';
}
