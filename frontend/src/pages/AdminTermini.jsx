import { useEffect, useRef, useState } from 'react';
import { getTermini, dodajTermin, izmeniTermin, obrisiTermin } from '../api/terminApi';
import { VRSTA_ISPITA_LABELE, formatDatum, formatVreme, izvuciPoruku } from '../utils/format';
import AdminHeader from '../components/AdminHeader';
import Card from '../components/ui/Card';
import Button from '../components/ui/Button';
import Icon from '../components/ui/Icon';
import { Field, Input, Select } from '../components/ui/Field';
import Poruka from '../components/Poruka';

const PRAZNA_FORMA = {
  datum: '',
  vremePocetka: '',
  vrstaIspita: 'MATEMATIKA',
  adresa: '',
};

// admin CRUD nad terminima: forma za dodavanje/izmenu + tabela termina
export default function AdminTermini() {
  const [termini, setTermini] = useState([]);
  const [forma, setForma] = useState(PRAZNA_FORMA);
  // null = dodavanje, inace id termina koji se menja
  const [izmenaId, setIzmenaId] = useState(null);
  const [greska, setGreska] = useState('');
  const [uspeh, setUspeh] = useState('');
  const [salje, setSalje] = useState(false);
  // referenca na formu kako bismo skrolovali do nje pri pokretanju izmene
  const formaRef = useRef(null);

  const ucitaj = () => {
    getTermini()
      .then(setTermini)
      .catch((err) => setGreska(izvuciPoruku(err, 'Neuspešno učitavanje termina.')));
  };

  useEffect(ucitaj, []);

  const promeni = (event) => {
    setForma({ ...forma, [event.target.name]: event.target.value });
  };

  const pocniIzmenu = (termin) => {
    setIzmenaId(termin.idTermin);
    setForma({
      datum: termin.datum,
      vremePocetka: termin.vremePocetka.slice(0, 5),
      vrstaIspita: termin.vrstaIspita,
      adresa: termin.adresa,
    });
    setUspeh('');
    setGreska('');
    // skrol do forme na vrhu da korisnik vidi polja koja menja
    formaRef.current?.scrollIntoView({ behavior: 'smooth', block: 'start' });
  };

  const odustani = () => {
    setIzmenaId(null);
    setForma(PRAZNA_FORMA);
  };

  const posalji = async (event) => {
    event.preventDefault();
    setGreska('');
    setUspeh('');
    setSalje(true);
    try {
      if (izmenaId === null) {
        await dodajTermin(forma);
        setUspeh('Termin je uspešno dodat.');
      } else {
        await izmeniTermin(izmenaId, forma);
        setUspeh('Termin je uspešno izmenjen.');
      }
      odustani();
      ucitaj();
    } catch (err) {
      setGreska(izvuciPoruku(err, 'Čuvanje termina nije uspelo.'));
    } finally {
      setSalje(false);
    }
  };

  const obrisi = async (termin) => {
    const potvrda = window.confirm(
      `Obrisati termin ${VRSTA_ISPITA_LABELE[termin.vrstaIspita]} — ${formatDatum(termin.datum)}?`,
    );
    if (!potvrda) {
      return;
    }
    setGreska('');
    setUspeh('');
    try {
      await obrisiTermin(termin.idTermin);
      setUspeh('Termin je obrisan.');
      if (izmenaId === termin.idTermin) {
        odustani();
      }
      ucitaj();
    } catch (err) {
      // backend vraca 409 ako termin ima prijave
      setGreska(izvuciPoruku(err, 'Brisanje termina nije uspelo.'));
    }
  };

  const th =
    'p-md font-label-md text-label-md text-on-surface-variant uppercase tracking-wider whitespace-nowrap';
  const td = 'p-md font-body-md text-body-md text-on-surface whitespace-nowrap';

  return (
    <>
      <AdminHeader title="Upravljanje terminima" subtitle="Pregled i administracija prijemnih ispita" />
      <div className="p-gutter">
        <div className="max-w-container-max mx-auto flex flex-col gap-lg">
          <Poruka tip="success" onZatvori={() => setUspeh('')}>
            {uspeh}
          </Poruka>
          <Poruka onZatvori={() => setGreska('')}>{greska}</Poruka>

          {/* Forma za termin */}
          <Card ref={formaRef} className="p-md scroll-mt-lg">
            <h2 className="font-headline-md text-headline-md text-primary mb-md">
              {izmenaId === null ? 'Novi termin ispita' : `Izmena termina #${izmenaId}`}
            </h2>
            <form onSubmit={posalji} className="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-4 gap-md items-end">
              <Field label="Datum" htmlFor="datum">
                <Input id="datum" name="datum" type="date" value={forma.datum} onChange={promeni} required />
              </Field>
              <Field label="Vreme" htmlFor="vremePocetka">
                <Input
                  id="vremePocetka"
                  name="vremePocetka"
                  type="time"
                  value={forma.vremePocetka}
                  onChange={promeni}
                  required
                />
              </Field>
              <Field label="Tip ispita" htmlFor="vrstaIspita">
                <Select id="vrstaIspita" name="vrstaIspita" value={forma.vrstaIspita} onChange={promeni} required>
                  {Object.entries(VRSTA_ISPITA_LABELE).map(([vrednost, labela]) => (
                    <option key={vrednost} value={vrednost}>
                      {labela}
                    </option>
                  ))}
                </Select>
              </Field>
              <Field label="Adresa / Sala" htmlFor="adresa">
                <Input
                  id="adresa"
                  name="adresa"
                  value={forma.adresa}
                  onChange={promeni}
                  placeholder="Npr. Amfiteatar 1"
                  required
                />
              </Field>
              <div className="md:col-span-2 lg:col-span-4 flex justify-end gap-sm border-t border-outline-variant pt-md mt-sm">
                {izmenaId !== null && (
                  <Button type="button" variant="ghost" onClick={odustani}>
                    Odustani
                  </Button>
                )}
                <Button type="submit" icon={izmenaId === null ? 'add' : 'save'} disabled={salje}>
                  {izmenaId === null ? 'Dodaj termin' : 'Sačuvaj izmene'}
                </Button>
              </div>
            </form>
          </Card>

          {/* Tabela termina */}
          <Card className="overflow-hidden">
            <div className="p-md border-b border-outline-variant">
              <h2 className="font-headline-md text-headline-md text-primary">Postojeći termini</h2>
            </div>
            <div className="overflow-x-auto">
              <table className="w-full text-left border-collapse min-w-[640px]">
                <thead>
                  <tr className="bg-surface-container-low border-b border-outline-variant">
                    <th className={th}>ID</th>
                    <th className={th}>Tip ispita</th>
                    <th className={th}>Datum</th>
                    <th className={th}>Vreme</th>
                    <th className={th}>Sala</th>
                    <th className={`${th} text-right`}>Akcija</th>
                  </tr>
                </thead>
                <tbody className="divide-y divide-outline-variant">
                  {termini.length === 0 ? (
                    <tr>
                      <td colSpan={6} className="p-lg text-center text-on-surface-variant">
                        Nema unetih termina.
                      </td>
                    </tr>
                  ) : (
                    termini.map((termin) => (
                      <tr key={termin.idTermin} className="hover:bg-surface-bright transition-colors">
                        <td className={`${td} text-on-surface-variant`}>#{termin.idTermin}</td>
                        <td className={td}>{VRSTA_ISPITA_LABELE[termin.vrstaIspita]}</td>
                        <td className={td}>{formatDatum(termin.datum)}</td>
                        <td className={td}>{formatVreme(termin.vremePocetka)}</td>
                        <td className={`${td} text-on-surface-variant`}>{termin.adresa}</td>
                        <td className="p-md text-right whitespace-nowrap">
                          <div className="inline-flex gap-xs">
                            <button
                              onClick={() => pocniIzmenu(termin)}
                              className="p-xs rounded-lg text-primary-container hover:bg-surface-container-high transition-colors"
                              aria-label="Izmeni"
                            >
                              <Icon name="edit" className="text-[20px]" />
                            </button>
                            <button
                              onClick={() => obrisi(termin)}
                              className="p-xs rounded-lg text-error hover:bg-error-container transition-colors"
                              aria-label="Obriši"
                            >
                              <Icon name="delete" className="text-[20px]" />
                            </button>
                          </div>
                        </td>
                      </tr>
                    ))
                  )}
                </tbody>
              </table>
            </div>
          </Card>
        </div>
      </div>
    </>
  );
}
