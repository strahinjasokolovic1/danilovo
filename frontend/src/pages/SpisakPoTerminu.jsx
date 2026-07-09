import { useEffect, useState } from 'react';
import { getTermini, getKandidatiZaTermin, exportKandidatiPdf } from '../api/terminApi';
import { formatDatum, formatVreme, izvuciPoruku, nazivVrsteIspita } from '../utils/format';
import AdminHeader from '../components/AdminHeader';
import Card from '../components/ui/Card';
import Button from '../components/ui/Button';
import Icon from '../components/ui/Icon';
import { Field, Select } from '../components/ui/Field';
import Poruka from '../components/Poruka';

// admin: spisak kandidata sa evidentiranom uplatom (PRIJAVLJEN) za izabrani termin
export default function SpisakPoTerminu() {
  const [termini, setTermini] = useState([]);
  // izbor u dva koraka: prvo vrsta ispita, pa datum (termin) te vrste
  const [tipFilter, setTipFilter] = useState('');
  const [izabraniId, setIzabraniId] = useState('');
  const [kandidati, setKandidati] = useState([]);
  const [greska, setGreska] = useState('');
  const [ucitava, setUcitava] = useState(false);
  const [exportujePdf, setExportujePdf] = useState(false);

  useEffect(() => {
    getTermini()
      .then(setTermini)
      .catch((err) => setGreska(izvuciPoruku(err, 'Neuspešno učitavanje termina.')));
  }, []);

  useEffect(() => {
    if (!izabraniId) {
      setKandidati([]);
      return undefined;
    }
    // aktivno stiti od zakasnelog odgovora kad se brzo menja izabrani termin
    let aktivno = true;
    setUcitava(true);
    getKandidatiZaTermin(izabraniId)
      .then((lista) => {
        if (aktivno) {
          setKandidati(lista);
          setGreska('');
        }
      })
      .catch((err) => {
        if (aktivno) {
          setGreska(izvuciPoruku(err, 'Neuspešno učitavanje spiska.'));
        }
      })
      .finally(() => {
        if (aktivno) {
          setUcitava(false);
        }
      });
    return () => {
      aktivno = false;
    };
  }, [izabraniId]);

  // datumi (termini) koji odgovaraju izabranoj vrsti ispita — pune drugi combobox
  const terminiZaVrstu = tipFilter
    ? termini.filter((termin) => String(termin.tipIspitaId) === tipFilter)
    : [];
  const tipoviZaFilter = Array.from(
    new Map(termini.map((termin) => [termin.tipIspitaId, termin.vrstaIspita])).entries(),
  );

  const izabraniTermin = termini.find((termin) => String(termin.idTermin) === izabraniId);

  // promena vrste ispita poništava izabrani datum (možda ne postoji za novu vrstu)
  const promeniVrstu = (event) => {
    setTipFilter(event.target.value);
    setIzabraniId('');
  };

  const preuzmiPdf = async () => {
    if (!izabraniId) {
      return;
    }

    setExportujePdf(true);
    setGreska('');
    try {
      await exportKandidatiPdf(izabraniId);
    } catch (err) {
      setGreska(izvuciPoruku(err, 'Preuzimanje PDF-a nije uspelo.'));
    } finally {
      setExportujePdf(false);
    }
  };

  const th =
    'p-md font-label-md text-label-md text-on-surface-variant uppercase tracking-wider whitespace-nowrap';
  const td = 'p-md font-body-md text-body-md text-on-surface';

  return (
    <>
      <AdminHeader title="Spisak po terminu" subtitle="Kandidati sa evidentiranom uplatom" />
      <div className="p-gutter">
        <div className="max-w-container-max mx-auto flex flex-col gap-lg">
          <Poruka onZatvori={() => setGreska('')}>{greska}</Poruka>

          <Card className="p-md">
            <div className="grid grid-cols-1 sm:grid-cols-2 gap-md">
              {/* 1. korak: vrsta ispita */}
              <Field label="Tip ispita" htmlFor="vrsta">
                <Select id="vrsta" value={tipFilter} onChange={promeniVrstu}>
                  <option value="">Izaberite tip ispita…</option>
                  {tipoviZaFilter.map(([id, naziv]) => (
                    <option key={id} value={id}>
                      {nazivVrsteIspita(naziv)}
                    </option>
                  ))}
                </Select>
              </Field>

              {/* 2. korak: datum termina za izabranu vrstu */}
              <Field
                label="Datum termina"
                htmlFor="termin"
                hint={tipFilter && terminiZaVrstu.length === 0 ? 'Nema termina za izabrani tip ispita.' : undefined}
              >
                <Select
                  id="termin"
                  value={izabraniId}
                  onChange={(event) => setIzabraniId(event.target.value)}
                  disabled={!tipFilter}
                >
                  <option value="">
                    {tipFilter ? 'Izaberite datum…' : 'Prvo izaberite tip ispita'}
                  </option>
                  {terminiZaVrstu.map((termin) => (
                    <option key={termin.idTermin} value={termin.idTermin}>
                      {formatDatum(termin.datum)} u {formatVreme(termin.vremePocetka)} — {termin.adresa}
                    </option>
                  ))}
                </Select>
              </Field>
            </div>

            {izabraniTermin && (
              <p className="font-body-md text-body-md text-on-surface-variant mt-md flex items-center gap-xs">
                <Icon name="event" className="text-primary text-[18px]" />
                <span>
                  <strong className="text-on-surface">
                    {nazivVrsteIspita(izabraniTermin.vrstaIspita)}
                  </strong>
                  , {formatDatum(izabraniTermin.datum)} u {formatVreme(izabraniTermin.vremePocetka)},{' '}
                  {izabraniTermin.adresa}
                </span>
              </p>
            )}
          </Card>

          {ucitava ? (
            <p className="text-on-surface-variant">Učitavanje…</p>
          ) : izabraniId && kandidati.length === 0 ? (
            <Card className="p-lg text-center text-on-surface-variant">
              Za ovaj termin još nema kandidata sa evidentiranom uplatom.
            </Card>
          ) : (
            kandidati.length > 0 && (
              <Card className="overflow-hidden">
                <div className="p-md border-b border-outline-variant flex flex-col gap-sm sm:flex-row sm:justify-between sm:items-center">
                  <h2 className="font-headline-md text-headline-md text-primary">Kandidati</h2>
                  <div className="flex items-center gap-sm flex-wrap">
                    <span className="font-caption text-caption text-on-surface-variant">
                      Ukupno: {kandidati.length}
                    </span>
                    <Button
                      variant="outline"
                      size="sm"
                      icon="download"
                      onClick={preuzmiPdf}
                      disabled={exportujePdf || !izabraniId}
                    >
                      {exportujePdf ? 'Preuzimam…' : 'Preuzmi PDF'}
                    </Button>
                  </div>
                </div>
                <div className="overflow-x-auto">
                  <table className="w-full text-left border-collapse min-w-[640px]">
                    <thead>
                      <tr className="bg-surface-container-low border-b border-outline-variant">
                        <th className={th}>#</th>
                        <th className={th}>Ime</th>
                        <th className={th}>Prezime</th>
                        <th className={th}>E-mail</th>
                        <th className={th}>Korisničko ime</th>
                      </tr>
                    </thead>
                    <tbody className="divide-y divide-outline-variant">
                      {kandidati.map((kandidat, indeks) => (
                        <tr key={kandidat.idKorisnik} className="hover:bg-surface-bright transition-colors">
                          <td className={`${td} text-on-surface-variant`}>{indeks + 1}</td>
                          <td className={td}>{kandidat.ime}</td>
                          <td className={td}>{kandidat.prezime}</td>
                          <td className={`${td} text-on-surface-variant`}>{kandidat.email}</td>
                          <td className={`${td} text-on-surface-variant`}>{kandidat.username}</td>
                        </tr>
                      ))}
                    </tbody>
                  </table>
                </div>
              </Card>
            )
          )}
        </div>
      </div>
    </>
  );
}
