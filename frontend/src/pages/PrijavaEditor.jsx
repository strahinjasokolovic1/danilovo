import { useEffect, useMemo, useState } from 'react';
import { useNavigate, useParams } from 'react-router-dom';
import { getTermini } from '../api/terminApi';
import { getCenovnik } from '../api/cenovnikApi';
import {
  getPrijava,
  dodajStavku,
  ukloniStavku,
  finalizujPrijavu,
} from '../api/prijavaApi';
import {
  nazivVrsteIspita,
  formatDatum,
  formatVreme,
  formatCena,
  izvuciPoruku,
  STATUS_LABELE,
} from '../utils/format';
import { STATUS_BADGE, STATUS_BADGE_DEFAULT } from '../utils/statusStyle';
import Card from '../components/ui/Card';
import Button from '../components/ui/Button';
import Badge from '../components/ui/Badge';
import Icon from '../components/ui/Icon';
import Poruka from '../components/Poruka';

// Editor draft prijave (status U_KREIRANJU): kandidat cekira/odcekira termine, a
// svaka izmena se odmah snima kao stavka prijave na serveru (draft trajno ostaje
// u "Moje prijave"). Tek klik na "Prijavi se i plati" finalizuje (-> NA_CEKANJU).
export default function PrijavaEditor() {
  const { id } = useParams();
  const navigate = useNavigate();
  const [prijava, setPrijava] = useState(null);
  const [termini, setTermini] = useState([]);
  const [cenovnik, setCenovnik] = useState([]);
  const [greska, setGreska] = useState('');
  const [ucitava, setUcitava] = useState(true);
  // id termina za koji je trenutno u toku upis/brisanje stavke (blokira duple klikove)
  const [radiTermin, setRadiTermin] = useState(null);
  const [salje, setSalje] = useState(false);

  useEffect(() => {
    let aktivno = true;
    Promise.all([getTermini(), getCenovnik(), getPrijava(id)])
      .then(([listaTermina, listaCenovnika, ucitanaPrijava]) => {
        if (!aktivno) {
          return;
        }
        // editovati se moze samo draft; finalizovana prijava vodi nazad na listu
        if (ucitanaPrijava.status !== 'U_KREIRANJU') {
          navigate('/moje-prijave', { replace: true });
          return;
        }
        setTermini(listaTermina);
        setCenovnik(listaCenovnika.flatMap((c) => c.stavke ?? []));
        setPrijava(ucitanaPrijava);
      })
      .catch((err) => {
        if (aktivno) {
          setGreska(izvuciPoruku(err, 'Neuspešno učitavanje prijave.'));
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
  }, [id, navigate]);

  const cenaZa = (tipIspitaId) =>
    cenovnik.find((stavka) => String(stavka.tipIspitaId) === String(tipIspitaId))?.cena ?? 0;

  // redni broj (idStavka) stavke po id-u termina — potreban za uklanjanje
  const stavkaPoTerminu = useMemo(() => {
    const mapa = new Map();
    (prijava?.stavke ?? []).forEach((stavka) => mapa.set(stavka.termin.idTermin, stavka.idStavka));
    return mapa;
  }, [prijava]);

  const promeniIzbor = async (terminId) => {
    if (radiTermin !== null || !prijava) {
      return;
    }
    setGreska('');
    setRadiTermin(terminId);
    try {
      const azurirana = stavkaPoTerminu.has(terminId)
        ? await ukloniStavku(prijava.idPrijava, stavkaPoTerminu.get(terminId))
        : await dodajStavku(prijava.idPrijava, terminId);
      setPrijava(azurirana);
    } catch (err) {
      setGreska(izvuciPoruku(err, 'Izmena stavke nije uspela.'));
    } finally {
      setRadiTermin(null);
    }
  };

  const posalji = async () => {
    if (!prijava || (prijava.stavke?.length ?? 0) === 0) {
      setGreska('Izaberite bar jedan termin.');
      return;
    }
    setGreska('');
    setSalje(true);
    try {
      const finalizovana = await finalizujPrijavu(prijava.idPrijava);
      navigate('/uplatnica', { state: { prijava: finalizovana } });
    } catch (err) {
      setGreska(izvuciPoruku(err, 'Slanje prijave nije uspelo.'));
      setSalje(false);
    }
  };

  const stilStatusa = STATUS_BADGE.U_KREIRANJU ?? STATUS_BADGE_DEFAULT;
  const brojIzabranih = prijava?.stavke?.length ?? 0;

  return (
    <div className="w-full max-w-container-max mx-auto px-gutter py-lg flex flex-col gap-lg">
      <div className="flex flex-wrap items-center justify-between gap-sm">
        <div>
          <div className="flex items-center gap-sm">
            <h1 className="font-headline-lg text-headline-lg text-primary">
              Prijava{prijava ? ` #${prijava.idPrijava}` : ''}
            </h1>
            {prijava && (
              <Badge className={stilStatusa.className} icon={stilStatusa.icon}>
                {STATUS_LABELE.U_KREIRANJU}
              </Badge>
            )}
          </div>
          <p className="font-body-md text-body-md text-on-surface-variant mt-xs">
            Izaberite ispite — svaki izbor se odmah čuva. Kada završite, kliknite „Prijavi se i
            plati“ da biste generisali uplatnicu.
          </p>
        </div>
        <Button variant="ghost" size="sm" icon="arrow_back" onClick={() => navigate('/moje-prijave')}>
          Sačuvaj i izađi
        </Button>
      </div>

      <Poruka onZatvori={() => setGreska('')}>{greska}</Poruka>

      {ucitava ? (
        <p className="text-on-surface-variant">Učitavanje…</p>
      ) : !prijava ? null : termini.length === 0 ? (
        <Card className="p-lg text-center text-on-surface-variant">
          Trenutno nema termina za prijavu.
        </Card>
      ) : (
        <div className="flex flex-col md:flex-row gap-gutter items-start">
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
                const izabran = stavkaPoTerminu.has(termin.idTermin);
                const zauzet = radiTermin === termin.idTermin;
                return (
                  <label
                    key={termin.idTermin}
                    className={`bg-surface-container-lowest border rounded-xl p-md flex items-center gap-md cursor-pointer transition-all hover:shadow-[0_4px_12px_rgba(0,51,102,0.05)] ${
                      izabran ? 'border-primary-container ring-1 ring-primary-container' : 'border-outline-variant'
                    } ${radiTermin !== null && !zauzet ? 'opacity-60' : ''}`}
                  >
                    <input
                      type="checkbox"
                      className="h-5 w-5 rounded border-outline-variant text-primary-container focus:ring-primary-container"
                      checked={izabran}
                      disabled={radiTermin !== null}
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
                    {zauzet && <Icon name="progress_activity" className="text-primary animate-spin" />}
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
                  <span className="font-label-md text-label-md text-on-surface">{brojIzabranih}</span>
                </div>
                <div className="flex justify-between items-center mt-sm">
                  <span className="font-label-md text-label-md text-on-surface">Ukupno za uplatu</span>
                  <span className="font-headline-md text-headline-md text-primary-container">
                    {formatCena(prijava.ukupnaCena ?? 0)}
                  </span>
                </div>
              </div>
              <Button
                type="button"
                className="w-full"
                iconRight="arrow_forward"
                disabled={salje || brojIzabranih === 0}
                onClick={posalji}
              >
                {salje ? 'Slanje…' : 'Prijavi se i plati'}
              </Button>
              <p className="font-caption text-caption text-on-surface-variant mt-md flex items-start gap-xs">
                <Icon name="info" className="text-[16px] mt-[1px]" />
                Prijava je sačuvana kao nedovršena i čeka vas u „Moje prijave“. Nakon slanja generiše
                se uplatnica koju plaćate u pošti ili banci; uplatnica se šalje i na vašu e-mail
                adresu.
              </p>
            </Card>
          </aside>
        </div>
      )}
    </div>
  );
}
