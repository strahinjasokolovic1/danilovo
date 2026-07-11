import { useEffect, useState } from 'react';
import { pretraziPrijave, odobriPrijavu, odbijPrijavu, preuzmiDokaz } from '../api/prijavaApi';
import { getTermini } from '../api/terminApi';
import { getTipoviIspita } from '../api/tipIspitaApi';
import {
  STATUS_LABELE,
  formatDatum,
  formatVreme,
  izvuciPoruku,
  nazivVrsteIspita,
} from '../utils/format';
import AdminHeader from '../components/AdminHeader';
import Card from '../components/ui/Card';
import Button from '../components/ui/Button';
import Icon from '../components/ui/Icon';
import { Field, Input, Select } from '../components/ui/Field';
import PrijavaTable from '../components/PrijavaTable';
import Poruka from '../components/Poruka';

const PRAZNI_FILTERI = {
  status: '',
  tipIspitaId: '',
  terminId: '',
  ime: '',
  prezime: '',
};

const VELICINA_STRANE = 10;

// admin pretraga prijava po kriterijumima + paginacija + evidentiranje uplate
export default function AdminPrijave() {
  const [filteri, setFilteri] = useState(PRAZNI_FILTERI);
  // filteri sa kojima je pokrenuta poslednja pretraga (da paginacija ne povuce izmene forme)
  const [aktivniFilteri, setAktivniFilteri] = useState(PRAZNI_FILTERI);
  const [strana, setStrana] = useState(0);
  const [rezultat, setRezultat] = useState({ prijave: [], ukupno: 0 });
  const [termini, setTermini] = useState([]);
  const [tipoviIspita, setTipoviIspita] = useState([]);
  const [greska, setGreska] = useState('');
  const [uspeh, setUspeh] = useState('');
  const [ucitava, setUcitava] = useState(true);

  useEffect(() => {
    getTermini()
      .then(setTermini)
      .catch((err) => {
        // filter po terminu ostaje prazan; pretraga radi i bez njega
        console.error('Neuspešno učitavanje termina za filter:', err);
      });
  }, []);

  useEffect(() => {
    getTipoviIspita()
      .then(setTipoviIspita)
      .catch((err) => {
        console.error('Neuspesno ucitavanje tipova ispita za filter:', err);
      });
  }, []);

  useEffect(() => {
    // aktivno stiti od "zakasnelog" odgovora starije pretrage koji bi pregazio noviji
    let aktivno = true;
    setUcitava(true);
    pretraziPrijave({ ...aktivniFilteri, strana, velicinaStrane: VELICINA_STRANE })
      .then((odgovor) => {
        if (!aktivno) {
          return;
        }
        // posle evidentiranja uplate rezultat moze da se smanji - ne ostajati na strani koja vise ne postoji
        const poslednjaStrana = Math.max(0, Math.ceil(odgovor.ukupno / VELICINA_STRANE) - 1);
        if (strana > poslednjaStrana) {
          setStrana(poslednjaStrana);
          return;
        }
        setRezultat(odgovor);
        setGreska('');
      })
      .catch((err) => {
        if (aktivno) {
          setGreska(izvuciPoruku(err, 'Pretraga prijava nije uspela.'));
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
  }, [aktivniFilteri, strana]);

  const promeniFilter = (event) => {
    setFilteri({ ...filteri, [event.target.name]: event.target.value });
  };

  const pretrazi = (event) => {
    event.preventDefault();
    setUspeh('');
    setStrana(0);
    setAktivniFilteri(filteri);
  };

  const ponisti = () => {
    setFilteri(PRAZNI_FILTERI);
    setAktivniFilteri(PRAZNI_FILTERI);
    setStrana(0);
    setUspeh('');
  };

  // ponovo povuci istu stranu da se vidi novi status
  const osveziIstuStranu = () => setAktivniFilteri({ ...aktivniFilteri });

  const odobri = async (prijava) => {
    const potvrda = window.confirm(
      `Odobriti uplatu za prijavu br. ${prijava.idPrijava} (${prijava.kandidat.ime} ${prijava.kandidat.prezime})?`,
    );
    if (!potvrda) {
      return;
    }
    setGreska('');
    setUspeh('');
    try {
      await odobriPrijavu(prijava.idPrijava);
      setUspeh(
        `Uplata za prijavu br. ${prijava.idPrijava} je odobrena — kandidat je na spisku za termine.`,
      );
      osveziIstuStranu();
    } catch (err) {
      setGreska(izvuciPoruku(err, 'Odobravanje uplate nije uspelo.'));
    }
  };

  const odbij = async (prijava) => {
    const potvrda = window.confirm(
      `Odbiti uplatu za prijavu br. ${prijava.idPrijava}? Ova akcija je konačna.`,
    );
    if (!potvrda) {
      return;
    }
    setGreska('');
    setUspeh('');
    try {
      await odbijPrijavu(prijava.idPrijava);
      setUspeh(`Uplata za prijavu br. ${prijava.idPrijava} je odbijena.`);
      osveziIstuStranu();
    } catch (err) {
      setGreska(izvuciPoruku(err, 'Odbijanje uplate nije uspelo.'));
    }
  };

  const pregledajDokaz = async (prijava) => {
    setGreska('');
    try {
      const blob = await preuzmiDokaz(prijava.idPrijava);
      const url = URL.createObjectURL(blob);
      window.open(url, '_blank', 'noopener');
      // oslobodi URL nakon kratkog vremena (novi tab je već preuzeo sadržaj)
      setTimeout(() => URL.revokeObjectURL(url), 60000);
    } catch (err) {
      setGreska(izvuciPoruku(err, 'Preuzimanje dokaza nije uspelo.'));
    }
  };

  const brojStrana = Math.ceil(rezultat.ukupno / VELICINA_STRANE);
  const prvi = rezultat.ukupno === 0 ? 0 : strana * VELICINA_STRANE + 1;
  const poslednji = Math.min((strana + 1) * VELICINA_STRANE, rezultat.ukupno);

  return (
    <>
      <AdminHeader title="Prijave kandidata" subtitle="Pretraga prijava i evidentiranje uplata" />
      <div className="p-gutter">
        <div className="max-w-container-max mx-auto flex flex-col gap-lg">
          {/* Filteri */}
          <Card as="form" onSubmit={pretrazi} className="p-md">
            <div className="grid grid-cols-1 sm:grid-cols-2 lg:grid-cols-3 gap-md">
              <Field label="Status" htmlFor="status">
                <Select id="status" name="status" value={filteri.status} onChange={promeniFilter}>
                  <option value="">Svi</option>
                  {Object.entries(STATUS_LABELE)
                    .filter(([vrednost]) => vrednost !== 'U_KREIRANJU')
                    .map(([vrednost, labela]) => (
                      <option key={vrednost} value={vrednost}>
                        {labela}
                      </option>
                    ))}
                </Select>
              </Field>
              <Field label="Vrsta ispita" htmlFor="tipIspitaId">
                <Select id="tipIspitaId" name="tipIspitaId" value={filteri.tipIspitaId} onChange={promeniFilter}>
                  <option value="">Sve</option>
                  {tipoviIspita.map((tip) => (
                    <option key={tip.idTipIspita} value={tip.idTipIspita}>
                      {tip.naziv}
                    </option>
                  ))}
                </Select>
              </Field>
              <Field label="Termin" htmlFor="terminId">
                <Select id="terminId" name="terminId" value={filteri.terminId} onChange={promeniFilter}>
                  <option value="">Svi termini</option>
                  {termini.map((termin) => (
                    <option key={termin.idTermin} value={termin.idTermin}>
                      {nazivVrsteIspita(termin.vrstaIspita)} — {formatDatum(termin.datum)}{' '}
                      {formatVreme(termin.vremePocetka)}
                    </option>
                  ))}
                </Select>
              </Field>
              <Field label="Ime" htmlFor="ime">
                <Input id="ime" name="ime" value={filteri.ime} onChange={promeniFilter} />
              </Field>
              <Field label="Prezime" htmlFor="prezime">
                <Input id="prezime" name="prezime" value={filteri.prezime} onChange={promeniFilter} />
              </Field>
              <div className="flex items-end gap-sm">
                <Button type="submit" icon="search" className="flex-1">
                  Traži
                </Button>
                <Button type="button" variant="ghost" onClick={ponisti}>
                  Poništi
                </Button>
              </div>
            </div>
          </Card>

          <Poruka tip="success" onZatvori={() => setUspeh('')}>
            {uspeh}
          </Poruka>
          <Poruka onZatvori={() => setGreska('')}>{greska}</Poruka>

          {/* Rezultati */}
          <Card className="overflow-hidden">
            <div className="p-md border-b border-outline-variant flex justify-between items-center">
              <h2 className="font-headline-md text-headline-md text-primary">Prijavljeni kandidati</h2>
              <span className="font-caption text-caption text-on-surface-variant">
                Ukupno: {rezultat.ukupno}
              </span>
            </div>

            {ucitava ? (
              <p className="p-lg text-center text-on-surface-variant">Učitavanje…</p>
            ) : (
              <PrijavaTable
                prijave={rezultat.prijave}
                prikaziKandidata
                renderAkcije={(prijava) =>
                  prijava.status === 'NA_PROVERI' && (
                    <div className="inline-flex gap-xs">
                      <Button
                        variant="outline"
                        size="sm"
                        icon="visibility"
                        onClick={() => pregledajDokaz(prijava)}
                      >
                        Dokaz
                      </Button>
                      <Button variant="success" size="sm" icon="check_circle" onClick={() => odobri(prijava)}>
                        Odobri
                      </Button>
                      <Button variant="danger-outline" size="sm" icon="block" onClick={() => odbij(prijava)}>
                        Odbij
                      </Button>
                    </div>
                  )
                }
              />
            )}

            {/* Paginacija */}
            {!ucitava && rezultat.ukupno > 0 && (
              <div className="p-md border-t border-outline-variant flex justify-between items-center">
                <span className="font-caption text-caption text-on-surface-variant">
                  Prikazano {prvi}–{poslednji} od {rezultat.ukupno}
                </span>
                <div className="flex items-center gap-xs">
                  <button
                    className="p-xs rounded-lg text-on-surface-variant hover:bg-surface-container-high disabled:opacity-40 disabled:cursor-not-allowed transition-colors"
                    onClick={() => setStrana(strana - 1)}
                    disabled={strana === 0}
                    aria-label="Prethodna strana"
                  >
                    <Icon name="chevron_left" />
                  </button>
                  <span className="font-label-md text-label-md text-on-surface px-sm">
                    {strana + 1} / {Math.max(brojStrana, 1)}
                  </span>
                  <button
                    className="p-xs rounded-lg text-on-surface-variant hover:bg-surface-container-high disabled:opacity-40 disabled:cursor-not-allowed transition-colors"
                    onClick={() => setStrana(strana + 1)}
                    disabled={strana >= brojStrana - 1}
                    aria-label="Sledeća strana"
                  >
                    <Icon name="chevron_right" />
                  </button>
                </div>
              </div>
            )}
          </Card>
        </div>
      </div>
    </>
  );
}
