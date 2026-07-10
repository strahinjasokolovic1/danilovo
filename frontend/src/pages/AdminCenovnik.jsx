import { useEffect, useState } from 'react';
import { getCenovnik, izmeniCenovnik } from '../api/cenovnikApi';
import { formatCena, izvuciPoruku, nazivVrsteIspita } from '../utils/format';
import AdminHeader from '../components/AdminHeader';
import Card from '../components/ui/Card';
import Button from '../components/ui/Button';
import Icon from '../components/ui/Icon';
import { Field, Input } from '../components/ui/Field';
import Poruka from '../components/Poruka';

// admin definise cene po tipu ispita i period vazenja cenovnika;
// nove prijave snapshotuju cenu iz vazeceg cenovnika
export default function AdminCenovnik() {
  // radna (editabilna) kopija cenovnika sa backenda
  const [cenovnici, setCenovnici] = useState([]);
  // id cenovnika koji se trenutno cuva (za disable dugmeta)
  const [cuvaId, setCuvaId] = useState(null);
  const [greska, setGreska] = useState('');
  const [uspeh, setUspeh] = useState('');

  const ucitaj = () => {
    getCenovnik()
      .then(setCenovnici)
      .catch((err) => setGreska(izvuciPoruku(err, 'Neuspešno učitavanje cenovnika.')));
  };

  useEffect(ucitaj, []);

  const promeniDatum = (idCenovnik, polje, vrednost) => {
    setCenovnici((prethodni) =>
      prethodni.map((c) => (c.idCenovnik === idCenovnik ? { ...c, [polje]: vrednost } : c)),
    );
  };

  const promeniCenu = (idCenovnik, tipIspitaId, vrednost) => {
    setCenovnici((prethodni) =>
      prethodni.map((c) =>
        c.idCenovnik === idCenovnik
          ? {
              ...c,
              stavke: c.stavke.map((s) =>
                s.tipIspitaId === tipIspitaId ? { ...s, cena: vrednost } : s,
              ),
            }
          : c,
      ),
    );
  };

  // cuvanje dozvoljeno tek kad su sve cene pozitivne
  const validan = (cenovnik) =>
    cenovnik.stavke.length > 0 &&
    cenovnik.stavke.every((s) => s.cena !== '' && s.cena !== null && Number(s.cena) > 0);

  const sacuvaj = async (cenovnik) => {
    setGreska('');
    setUspeh('');
    setCuvaId(cenovnik.idCenovnik);
    try {
      const telo = {
        datumOd: cenovnik.datumOd || null,
        datumDo: cenovnik.datumDo || null,
        stavke: cenovnik.stavke.map((s) => ({ tipIspitaId: s.tipIspitaId, cena: Number(s.cena) })),
      };
      const izmenjen = await izmeniCenovnik(cenovnik.idCenovnik, telo);
      setCenovnici((prethodni) =>
        prethodni.map((c) => (c.idCenovnik === izmenjen.idCenovnik ? izmenjen : c)),
      );
      setUspeh(`Cenovnik #${cenovnik.idCenovnik} je sačuvan.`);
    } catch (err) {
      setGreska(izvuciPoruku(err, 'Čuvanje cenovnika nije uspelo.'));
    } finally {
      setCuvaId(null);
    }
  };

  return (
    <>
      <AdminHeader title="Cenovnik" subtitle="Cene po tipu ispita i period važenja cenovnika" />
      <div className="p-gutter">
        <div className="max-w-3xl mx-auto flex flex-col gap-lg">
          <Poruka tip="success" onZatvori={() => setUspeh('')}>
            {uspeh}
          </Poruka>
          <Poruka onZatvori={() => setGreska('')}>{greska}</Poruka>

          {cenovnici.length === 0 ? (
            <Card className="p-lg text-center font-body-md text-body-md text-on-surface-variant">
              Nema definisanih cenovnika. Dodaj tip ispita sa cenom (na stranici Termini) da se
              kreira cenovnik.
            </Card>
          ) : (
            cenovnici.map((cenovnik) => (
              <Card key={cenovnik.idCenovnik} className="p-md flex flex-col gap-md">
                <div className="flex items-center gap-sm">
                  <div className="w-10 h-10 rounded-lg bg-secondary-container text-primary-container flex items-center justify-center shrink-0">
                    <Icon name="sell" />
                  </div>
                  <h3 className="font-headline-md text-headline-md text-primary">
                    Cenovnik #{cenovnik.idCenovnik}
                  </h3>
                </div>

                {/* Period važenja */}
                <div className="grid grid-cols-1 sm:grid-cols-2 gap-md">
                  <Field label="Važi od" htmlFor={`od-${cenovnik.idCenovnik}`}>
                    <Input
                      id={`od-${cenovnik.idCenovnik}`}
                      type="date"
                      value={cenovnik.datumOd ?? ''}
                      onChange={(e) => promeniDatum(cenovnik.idCenovnik, 'datumOd', e.target.value)}
                    />
                  </Field>
                  <Field label="Važi do" htmlFor={`do-${cenovnik.idCenovnik}`}>
                    <Input
                      id={`do-${cenovnik.idCenovnik}`}
                      type="date"
                      value={cenovnik.datumDo ?? ''}
                      onChange={(e) => promeniDatum(cenovnik.idCenovnik, 'datumDo', e.target.value)}
                    />
                  </Field>
                </div>

                {/* Cene po tipu ispita (stavke cenovnika) */}
                <div className="flex flex-col gap-sm">
                  <h4 className="font-label-md text-label-md text-on-surface-variant uppercase tracking-wider">
                    Cene po tipu ispita
                  </h4>
                  {cenovnik.stavke.length === 0 ? (
                    <p className="font-caption text-caption text-on-surface-variant">
                      Nema stavki u ovom cenovniku.
                    </p>
                  ) : (
                    cenovnik.stavke.map((stavka) => (
                      <div
                        key={stavka.tipIspitaId}
                        className="flex items-center gap-sm border-b border-surface-container-high last:border-b-0 pb-sm last:pb-0"
                      >
                        <div className="flex-1">
                          <p className="font-body-md text-body-md text-on-surface">
                            {nazivVrsteIspita(stavka.naziv)}
                          </p>
                          <p className="font-caption text-caption text-on-surface-variant">
                            Trenutno: {formatCena(stavka.cena)}
                          </p>
                        </div>
                        <div className="w-40 shrink-0">
                          <Input
                            type="number"
                            min="0"
                            step="100"
                            value={stavka.cena ?? ''}
                            aria-label={`Cena za ${stavka.naziv}`}
                            onChange={(e) =>
                              promeniCenu(cenovnik.idCenovnik, stavka.tipIspitaId, e.target.value)
                            }
                          />
                        </div>
                      </div>
                    ))
                  )}
                </div>

                <div className="flex justify-end border-t border-outline-variant pt-md">
                  <Button
                    icon="save"
                    disabled={!validan(cenovnik) || cuvaId === cenovnik.idCenovnik}
                    onClick={() => sacuvaj(cenovnik)}
                  >
                    Sačuvaj cenovnik
                  </Button>
                </div>
              </Card>
            ))
          )}

          <p className="font-caption text-caption text-on-surface-variant flex items-start gap-xs">
            <Icon name="info" className="text-[16px] mt-[1px]" />
            Izmena cene važi za nove prijave — postojeće prijave zadržavaju cenu iz trenutka
            prijavljivanja.
          </p>
        </div>
      </div>
    </>
  );
}
