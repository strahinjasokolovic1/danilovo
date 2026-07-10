import { useEffect, useMemo, useState } from 'react';
import { useNavigate } from 'react-router-dom';
import { getTermini } from '../api/terminApi';
import { getCenovnik } from '../api/cenovnikApi';
import { dodajPrijavu } from '../api/prijavaApi';
import {
  nazivVrsteIspita,
  formatDatum,
  formatVreme,
  formatCena,
  izvuciPoruku,
} from '../utils/format';
import Card from '../components/ui/Card';
import Button from '../components/ui/Button';
import Icon from '../components/ui/Icon';
import Poruka from '../components/Poruka';

// kandidat bira jedan ili vise termina; ukupna cena se prikazuje uzivo iz
// cenovnika, a konacnu cenu svakako racuna server
export default function NovaPrijava() {
  const [termini, setTermini] = useState([]);
  const [cenovnik, setCenovnik] = useState([]);
  const [izabraniIds, setIzabraniIds] = useState([]);
  const [greska, setGreska] = useState('');
  const [salje, setSalje] = useState(false);
  const [ucitava, setUcitava] = useState(true);
  const navigate = useNavigate();

  useEffect(() => {
    Promise.all([getTermini(), getCenovnik()])
      .then(([listaTermina, listaCenovnika]) => {
        setTermini(listaTermina);
        // spljošti stavke svih cenovnika u listu {tipIspitaId, naziv, cena} za procenu cene
        setCenovnik(listaCenovnika.flatMap((cenovnik) => cenovnik.stavke ?? []));
      })
      .catch((err) => setGreska(izvuciPoruku(err, 'Neuspešno učitavanje termina.')))
      .finally(() => setUcitava(false));
  }, []);

  const cenaZa = (tipIspitaId) =>
    cenovnik.find((stavka) => String(stavka.tipIspitaId) === String(tipIspitaId))?.cena ?? 0;

  const ukupnaCena = useMemo(
    () =>
      termini
        .filter((termin) => izabraniIds.includes(termin.idTermin))
        .reduce((zbir, termin) => zbir + Number(cenaZa(termin.tipIspitaId)), 0),
    [termini, cenovnik, izabraniIds],
  );

  const promeniIzbor = (idTermin) => {
    setIzabraniIds(
      izabraniIds.includes(idTermin)
        ? izabraniIds.filter((id) => id !== idTermin)
        : [...izabraniIds, idTermin],
    );
  };

  const posalji = async (event) => {
    event.preventDefault();
    if (izabraniIds.length === 0) {
      setGreska('Izaberite bar jedan termin.');
      return;
    }
    setGreska('');
    setSalje(true);
    try {
      const prijava = await dodajPrijavu(izabraniIds);
      // vodi kandidata pravo na uplatnicu (uz rezervu ukupne cene ako je server ne vrati)
      navigate('/uplatnica', { state: { prijava, ukupnaCenaFallback: ukupnaCena } });
    } catch (err) {
      setGreska(izvuciPoruku(err, 'Kreiranje prijave nije uspelo.'));
      setSalje(false);
    }
  };

  return (
    <div className="w-full max-w-container-max mx-auto px-gutter py-lg flex flex-col gap-lg">
      <div>
        <h1 className="font-headline-lg text-headline-lg text-primary">Nova prijava</h1>
        <p className="font-body-md text-body-md text-on-surface-variant mt-xs">
          Izaberite ispite za koje želite da se prijavite i generišite uplatnicu.
        </p>
      </div>

      <Poruka onZatvori={() => setGreska('')}>{greska}</Poruka>

      {ucitava ? (
        <p className="text-on-surface-variant">Učitavanje…</p>
      ) : termini.length === 0 ? (
        <Card className="p-lg text-center text-on-surface-variant">
          Trenutno nema termina za prijavu.
        </Card>
      ) : (
        <form onSubmit={posalji} className="flex flex-col md:flex-row gap-gutter items-start">
          {/* Lista dostupnih termina */}
          <div className="flex-grow w-full md:w-2/3 flex flex-col gap-sm">
            <div className="flex justify-between items-center">
              <h2 className="font-headline-md text-headline-md text-on-surface">Dostupni termini</h2>
              <span className="font-caption text-caption text-on-surface-variant">
                Izaberite ispite za prijavu
              </span>
            </div>

            <div className="flex flex-col gap-sm">
              {termini.map((termin) => {
                const izabran = izabraniIds.includes(termin.idTermin);
                return (
                  <label
                    key={termin.idTermin}
                    className={`bg-surface-container-lowest border rounded-xl p-md flex items-center gap-md cursor-pointer transition-all hover:shadow-[0_4px_12px_rgba(0,51,102,0.05)] ${
                      izabran ? 'border-primary-container ring-1 ring-primary-container' : 'border-outline-variant'
                    }`}
                  >
                    <input
                      type="checkbox"
                      className="h-5 w-5 rounded border-outline-variant text-primary-container focus:ring-primary-container"
                      checked={izabran}
                      onChange={() => promeniIzbor(termin.idTermin)}
                    />
                    <div className="flex-grow min-w-0">
                      <div className="flex justify-between items-start gap-sm">
                        <span className="font-label-md text-label-md text-on-surface">
                          {nazivVrsteIspita(termin.vrstaIspita)}
                        </span>
                        <span className="font-label-md text-label-md text-primary font-bold whitespace-nowrap">
                          {formatCena(cenaZa(termin.tipIspitaId))}
                        </span>
                      </div>
                      <span className="font-body-md text-body-md text-on-surface-variant block mt-xs">
                        {formatDatum(termin.datum)} u {formatVreme(termin.vremePocetka)} · {termin.adresa}
                      </span>
                    </div>
                  </label>
                );
              })}
            </div>
          </div>

          {/* Sažetak / naplata */}
          <aside className="w-full md:w-1/3">
            <Card className="p-md sticky top-24">
              <h3 className="font-headline-md text-headline-md text-on-surface mb-md">
                Pregled prijave
              </h3>
              <div className="flex flex-col gap-sm border-b border-surface-container-high pb-md mb-md">
                <div className="flex justify-between font-body-md text-body-md text-on-surface-variant">
                  <span>Odabrani ispiti</span>
                  <span className="font-label-md text-label-md text-on-surface">
                    {izabraniIds.length}
                  </span>
                </div>
                <div className="flex justify-between items-center mt-sm">
                  <span className="font-label-md text-label-md text-on-surface">Ukupno za uplatu</span>
                  <span className="font-headline-md text-headline-md text-primary-container">
                    {formatCena(ukupnaCena)}
                  </span>
                </div>
              </div>
              <Button
                type="submit"
                className="w-full"
                iconRight="arrow_forward"
                disabled={salje || izabraniIds.length === 0}
              >
                {salje ? 'Slanje…' : 'Prijavi se i plati'}
              </Button>
              <p className="font-caption text-caption text-on-surface-variant mt-md flex items-start gap-xs">
                <Icon name="info" className="text-[16px] mt-[1px]" />
                Nakon prijave generiše se uplatnica koju plaćate u pošti ili banci; uplatnica se
                takođe šalje na vašu e-mail adresu.
              </p>
            </Card>
          </aside>
        </form>
      )}
    </div>
  );
}
