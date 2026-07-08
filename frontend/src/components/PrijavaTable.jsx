import {
  VRSTA_ISPITA_LABELE,
  STATUS_LABELE,
  formatDatum,
  formatVreme,
  formatDatumVreme,
  formatCena,
} from '../utils/format';
import { STATUS_BADGE, STATUS_BADGE_DEFAULT } from '../utils/statusStyle';
import Badge from './ui/Badge';

// zajednicka tabela prijava - kandidat (bez kolone kandidata) i admin (sa njom);
// renderAkcije(prijava) vraca dugmad specificna za stranicu
export default function PrijavaTable({ prijave, prikaziKandidata = false, renderAkcije }) {
  if (prijave.length === 0) {
    return (
      <div className="p-lg text-center font-body-md text-body-md text-on-surface-variant">
        Nema prijava za prikaz.
      </div>
    );
  }

  const th =
    'px-sm py-sm font-label-md text-label-md text-on-surface-variant uppercase tracking-wider whitespace-nowrap';
  const td = 'px-sm py-sm font-body-md text-body-md text-on-surface align-top';

  return (
    <div className="overflow-x-auto">
      <table className="w-full text-left border-collapse min-w-[720px]">
        <thead>
          <tr className="bg-surface-container-low border-b border-outline-variant">
            <th className={th}>Br.</th>
            {prikaziKandidata && <th className={th}>Kandidat</th>}
            <th className={th}>Datum prijave</th>
            <th className={th}>Termini</th>
            <th className={th}>Ukupno</th>
            <th className={th}>Status</th>
            <th className={th}>Datum uplate</th>
            {renderAkcije && <th className={`${th} text-right`}>Akcija</th>}
          </tr>
        </thead>
        <tbody className="divide-y divide-outline-variant">
          {prijave.map((prijava) => {
            const stil = STATUS_BADGE[prijava.status] ?? STATUS_BADGE_DEFAULT;
            return (
              <tr key={prijava.idPrijava} className="hover:bg-surface-bright transition-colors">
                <td className={td}>#{prijava.idPrijava}</td>
                {prikaziKandidata && (
                  <td className={td}>
                    <div className="font-label-md text-label-md text-on-background">
                      {prijava.kandidat.ime} {prijava.kandidat.prezime}
                    </div>
                    <div className="font-caption text-caption text-on-surface-variant">
                      {prijava.kandidat.email}
                    </div>
                  </td>
                )}
                <td className={`${td} text-on-surface-variant whitespace-nowrap`}>
                  {formatDatumVreme(prijava.datumPrijave)}
                </td>
                <td className={td}>
                  <ul className="flex flex-col gap-xs">
                    {prijava.stavke.map((stavka) => (
                      <li key={stavka.idStavka}>
                        {VRSTA_ISPITA_LABELE[stavka.termin.vrstaIspita]} —{' '}
                        {formatDatum(stavka.termin.datum)} u {formatVreme(stavka.termin.vremePocetka)}{' '}
                        <span className="text-on-surface-variant">({formatCena(stavka.cena)})</span>
                      </li>
                    ))}
                  </ul>
                </td>
                <td className={`${td} whitespace-nowrap font-label-md`}>{formatCena(prijava.ukupnaCena)}</td>
                <td className={td}>
                  <Badge className={stil.className} icon={stil.icon}>
                    {STATUS_LABELE[prijava.status] ?? prijava.status}
                  </Badge>
                </td>
                <td className={`${td} text-on-surface-variant whitespace-nowrap`}>
                  {prijava.datumUplate ? formatDatumVreme(prijava.datumUplate) : '—'}
                </td>
                {renderAkcije && <td className={`${td} text-right`}>{renderAkcije(prijava)}</td>}
              </tr>
            );
          })}
        </tbody>
      </table>
    </div>
  );
}
