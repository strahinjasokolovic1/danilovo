import { useState } from 'react';
import { Link, useLocation, Navigate } from 'react-router-dom';
import { useAuth } from '../context/AuthContext';
import { VRSTA_ISPITA_LABELE, formatDatum, formatVreme } from '../utils/format';
import NalogZaUplatu from '../components/NalogZaUplatu';
import Card from '../components/ui/Card';
import Button from '../components/ui/Button';
import Badge from '../components/ui/Badge';
import Icon from '../components/ui/Icon';
import Poruka from '../components/Poruka';

// podaci primaoca (fiksni — kao na zvaničnoj uplatnici FON-a)
const RACUN_PRIMAOCA = '840-0000001344666-69';
const PRIMALAC = 'Fakultet organizacionih nauka, Jove Ilića 154, Beograd';
const SIFRA_PLACANJA = '189';
const MODEL = '97';
const MESTO = 'Beograd';

// današnji datum u obliku YYYY-MM-DD (za <input type="date">)
function danasnjiDatum() {
  const sad = new Date();
  const offsetMs = sad.getTimezoneOffset() * 60 * 1000;
  return new Date(sad.getTime() - offsetMs).toISOString().slice(0, 10);
}

export default function Uplatnica() {
  const { korisnik } = useAuth();
  const { state } = useLocation();
  const prijava = state?.prijava;
  const [datumUplate, setDatumUplate] = useState(danasnjiDatum());

  // bez prosleđene prijave (npr. direktan ulazak na URL) — nazad na listu prijava
  if (!prijava) {
    return <Navigate to="/moje-prijave" replace />;
  }

  const iznos = prijava.ukupnaCena ?? state?.ukupnaCenaFallback ?? 0;
  const pozivNaBroj = String(prijava.idPrijava ?? '').padStart(9, '0');
  const uplatilac = `${korisnik?.ime ?? ''} ${korisnik?.prezime ?? ''}`.trim();
  const stavke = prijava.stavke ?? [];

  const stampaj = () => window.print();

  return (
    <div className="w-full max-w-container-max mx-auto px-gutter py-lg flex flex-col items-center print:p-0">
      <div className="w-full max-w-3xl flex flex-col gap-md">
        {/* Zaglavlje + kontekst — samo na ekranu, ne štampa se */}
        <div className="print:hidden flex flex-col gap-md">
          <div className="text-center mb-sm">
            <h1 className="font-headline-lg text-headline-lg text-primary mb-base">
              Prijava za probni prijemni ispit
            </h1>
            <p className="font-body-md text-body-md text-on-surface-variant">
              Prijava je kreirana. Izvršite uplatu prema nalogu ispod da biste potvrdili učešće.
            </p>
          </div>

          <Poruka tip="success">
            Prijava #{prijava.idPrijava} je uspešno kreirana — uplatnica je poslata i na vašu e-mail
            adresu.
          </Poruka>

          {/* Detalji prijave */}
          <Card className="p-md">
            <h2 className="font-headline-md text-headline-md text-primary mb-md border-b border-surface-container-high pb-sm">
              Detalji prijave
            </h2>
            <div className="grid grid-cols-1 md:grid-cols-2 gap-md mb-md">
              <div>
                <p className="font-caption text-caption text-on-surface-variant mb-xs">Ime i prezime</p>
                <p className="font-body-md text-body-md font-semibold text-on-surface">
                  {uplatilac || '—'}
                </p>
              </div>
              <div>
                <p className="font-caption text-caption text-on-surface-variant mb-xs">Broj prijave</p>
                <p className="font-body-md text-body-md font-semibold text-on-surface">
                  #{prijava.idPrijava}
                </p>
              </div>
              <div className="md:col-span-2">
                <p className="font-caption text-caption text-on-surface-variant mb-xs">
                  Izabrani ispiti
                </p>
                {stavke.length > 0 ? (
                  <ul className="flex flex-col gap-xs">
                    {stavke.map((stavka) => (
                      <li
                        key={stavka.idStavka}
                        className="font-body-md text-body-md font-semibold text-on-surface flex items-center gap-xs"
                      >
                        <Icon name="check_circle" className="text-primary text-[18px]" />
                        {VRSTA_ISPITA_LABELE[stavka.termin.vrstaIspita]} —{' '}
                        {formatDatum(stavka.termin.datum)} u {formatVreme(stavka.termin.vremePocetka)}
                      </li>
                    ))}
                  </ul>
                ) : (
                  <p className="font-body-md text-body-md font-semibold text-on-surface">
                    Probni prijemni ispit
                  </p>
                )}
              </div>
            </div>
            <div className="flex items-center gap-sm bg-surface-container-low p-sm rounded-lg border border-surface-container-high">
              <Icon name="info" className="text-primary" />
              <p className="font-caption text-caption text-on-surface-variant">
                Molimo vas da pažljivo proverite podatke i iskoristite tačan poziv na broj prilikom
                uplate.
              </p>
            </div>
          </Card>

          {/* Kontrole: datum uplate + štampanje — ne štampaju se */}
          <Card className="p-md flex flex-col sm:flex-row sm:items-end justify-between gap-md">
            <div className="flex flex-col gap-xs">
              <label
                htmlFor="datum-uplate"
                className="font-label-md text-label-md text-on-surface-variant"
              >
                Datum uplate
              </label>
              <input
                id="datum-uplate"
                type="date"
                value={datumUplate}
                onChange={(e) => setDatumUplate(e.target.value)}
                className="fon-focus border border-outline-variant rounded-lg px-sm py-sm font-body-md text-body-md text-on-surface bg-surface-container-lowest"
              />
            </div>
            <Button variant="primary" icon="download" onClick={stampaj} className="w-full sm:w-auto">
              Preuzmi / Štampaj uplatnicu
            </Button>
          </Card>

          <div className="flex items-center gap-sm">
            <Badge className="bg-tertiary-fixed text-on-tertiary-fixed-variant font-bold">
              Čeka uplatu
            </Badge>
            <span className="font-caption text-caption text-on-surface-variant">
              Ispod je zvanični nalog za uplatu koji se štampa / preuzima.
            </span>
          </div>
        </div>

        {/* Zvanični nalog za uplatu — jedini deo koji se štampa */}
        <NalogZaUplatu
          uplatilac={`${uplatilac || '—'}, ${MESTO}`}
          svrhaUplate="Пријава за пробни пријемни испит"
          primalac={PRIMALAC}
          sifraPlacanja={SIFRA_PLACANJA}
          valuta="RSD"
          iznos={iznos}
          racunPrimaoca={RACUN_PRIMAOCA}
          brojModela={MODEL}
          pozivNaBroj={pozivNaBroj}
          mesto={MESTO}
          datum={formatDatum(datumUplate)}
        />

        <p className="text-center font-body-md text-body-md text-on-surface-variant print:hidden">
          <Link to="/moje-prijave" className="text-primary font-label-md hover:underline">
            Nazad na moje prijave
          </Link>
        </p>
      </div>
    </div>
  );
}
