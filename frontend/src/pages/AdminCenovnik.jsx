import { useEffect, useState } from 'react';
import { getCenovnik, izmeniCenu } from '../api/cenovnikApi';
import { VRSTA_ISPITA_LABELE, formatCena, izvuciPoruku } from '../utils/format';
import AdminHeader from '../components/AdminHeader';
import Card from '../components/ui/Card';
import Button from '../components/ui/Button';
import Icon from '../components/ui/Icon';
import { Input } from '../components/ui/Field';
import Poruka from '../components/Poruka';

// admin definise cenu po vrsti ispita; nove prijave snapshotuju vazecu cenu
export default function AdminCenovnik() {
  const [cenovnik, setCenovnik] = useState([]);
  // izmenjene (jos nesacuvane) cene po id-u stavke
  const [novaCena, setNovaCena] = useState({});
  const [greska, setGreska] = useState('');
  const [uspeh, setUspeh] = useState('');

  useEffect(() => {
    getCenovnik()
      .then(setCenovnik)
      .catch((err) => setGreska(izvuciPoruku(err, 'Neuspešno učitavanje cenovnika.')));
  }, []);

  const promeni = (idCenovnik, vrednost) => {
    setNovaCena({ ...novaCena, [idCenovnik]: vrednost });
  };

  const sacuvaj = async (stavka) => {
    setGreska('');
    setUspeh('');
    const cena = novaCena[stavka.idCenovnik];
    try {
      const izmenjena = await izmeniCenu(stavka.idCenovnik, {
        idCenovnik: stavka.idCenovnik,
        vrstaIspita: stavka.vrstaIspita,
        cena,
      });
      setCenovnik(
        cenovnik.map((postojeca) =>
          postojeca.idCenovnik === izmenjena.idCenovnik ? izmenjena : postojeca,
        ),
      );
      const { [stavka.idCenovnik]: _, ...ostale } = novaCena;
      setNovaCena(ostale);
      setUspeh(`Cena za "${VRSTA_ISPITA_LABELE[stavka.vrstaIspita]}" je izmenjena.`);
    } catch (err) {
      setGreska(izvuciPoruku(err, 'Izmena cene nije uspela.'));
    }
  };

  return (
    <>
      <AdminHeader title="Cenovnik" subtitle="Definisanje cena po vrsti ispita" />
      <div className="p-gutter">
        <div className="max-w-3xl mx-auto flex flex-col gap-lg">
          <Poruka tip="success" onZatvori={() => setUspeh('')}>
            {uspeh}
          </Poruka>
          <Poruka onZatvori={() => setGreska('')}>{greska}</Poruka>

          <div className="grid grid-cols-1 sm:grid-cols-2 gap-md">
            {cenovnik.map((stavka) => {
              const unos = novaCena[stavka.idCenovnik];
              const uToku = unos !== undefined;
              // cuvanje dozvoljeno tek kad je cena izmenjena i validna (pozitivan broj)
              const validna = uToku && unos !== '' && Number(unos) > 0;
              return (
                <Card key={stavka.idCenovnik} className="p-md flex flex-col gap-sm">
                  <div className="flex items-center gap-sm">
                    <div className="w-10 h-10 rounded-lg bg-secondary-container text-primary-container flex items-center justify-center shrink-0">
                      <Icon name={stavka.vrstaIspita === 'MATEMATIKA' ? 'calculate' : 'menu_book'} />
                    </div>
                    <div>
                      <h3 className="font-label-md text-label-md text-on-surface">
                        {VRSTA_ISPITA_LABELE[stavka.vrstaIspita]}
                      </h3>
                      <p className="font-caption text-caption text-on-surface-variant">
                        Trenutno: {formatCena(stavka.cena)}
                      </p>
                    </div>
                  </div>
                  <label
                    htmlFor={`cena-${stavka.idCenovnik}`}
                    className="font-caption text-caption text-on-surface-variant uppercase"
                  >
                    Nova cena (RSD)
                  </label>
                  <div className="flex gap-sm">
                    <Input
                      id={`cena-${stavka.idCenovnik}`}
                      type="number"
                      min="0"
                      step="100"
                      value={uToku ? unos : stavka.cena}
                      onChange={(event) => promeni(stavka.idCenovnik, event.target.value)}
                      aria-label={`Cena za ${VRSTA_ISPITA_LABELE[stavka.vrstaIspita]}`}
                    />
                    <Button icon="save" disabled={!validna} onClick={() => sacuvaj(stavka)}>
                      Sačuvaj
                    </Button>
                  </div>
                </Card>
              );
            })}
          </div>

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
