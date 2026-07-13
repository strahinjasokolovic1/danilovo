import { useEffect, useState } from 'react';
import { getCenovnik, kreirajCenovnik, izmeniCenovnik, obrisiCenovnik } from '../api/cenovnikApi';
import { getTipoviIspita } from '../api/tipIspitaApi';
import { formatCena, formatDatum, izvuciPoruku, nazivVrsteIspita } from '../utils/format';
import AdminHeader from '../components/AdminHeader';
import Card from '../components/ui/Card';
import Button from '../components/ui/Button';
import Icon from '../components/ui/Icon';
import { Field, Input } from '../components/ui/Field';
import Poruka from '../components/Poruka';

// današnji datum kao YYYY-MM-DD (poredi se leksikografski sa ISO datumima cenovnika)
function danasnjiDatum() {
  const sad = new Date();
  const offsetMs = sad.getTimezoneOffset() * 60 * 1000;
  return new Date(sad.getTime() - offsetMs).toISOString().slice(0, 10);
}

// da li cenovnik (ISO datumOd/datumDo, null = otvorena granica) važi na dati datum
function vaziNaDatum(cenovnik, danas) {
  const odOk = !cenovnik.datumOd || cenovnik.datumOd <= danas;
  const doOk = !cenovnik.datumDo || cenovnik.datumDo >= danas;
  return odOk && doOk;
}

// predlog za 'Važi od': dan posle najkasnijeg datumDo (da ne dođe do preklapanja);
// ako neki cenovnik ima otvoren kraj (datumDo null), slobodnog termina nema -> danas
function sledeciSlobodanDatum(cenovnici, danas) {
  if (cenovnici.some((c) => !c.datumDo)) return danas;
  let maxDo = null;
  for (const c of cenovnici) {
    if (c.datumDo && (!maxDo || c.datumDo > maxDo)) maxDo = c.datumDo;
  }
  if (!maxDo) return danas;
  const d = new Date(maxDo + 'T00:00:00Z');
  d.setUTCDate(d.getUTCDate() + 1);
  return d.toISOString().slice(0, 10);
}

// istorija: najnoviji (po datumOd) prvi; null datumOd (otvoreni početak) na dno
function poNajnovijem(a, b) {
  if (a.datumOd === b.datumOd) return (b.idCenovnik ?? 0) - (a.idCenovnik ?? 0);
  if (!a.datumOd) return 1;
  if (!b.datumOd) return -1;
  return a.datumOd < b.datumOd ? 1 : -1;
}

// admin definiše novu verziju cenovnika (period važenja + cene po tipu ispita);
// postojeći cenovnici su read-only istorija, nove prijave snapshotuju cenu iz
// cenovnika koji važi na datum prijave
export default function AdminCenovnik() {
  const danas = danasnjiDatum();
  const [cenovnici, setCenovnici] = useState([]);
  // radna kopija nove verzije: period + cene po tipu ispita
  const [datumOd, setDatumOd] = useState(danas);
  const [datumDo, setDatumDo] = useState('');
  const [stavke, setStavke] = useState([]); // [{tipIspitaId, naziv, cena}]
  const [cuva, setCuva] = useState(false);
  const [greska, setGreska] = useState('');
  const [uspeh, setUspeh] = useState('');
  // inline izmena postojeceg (nevažećeg) cenovnika
  const [izmenaId, setIzmenaId] = useState(null); // idCenovnik koji se menja ili null
  const [izmenaOd, setIzmenaOd] = useState('');
  const [izmenaDo, setIzmenaDo] = useState('');
  const [izmenaStavke, setIzmenaStavke] = useState([]); // [{tipIspitaId, naziv, cena}]
  const [izmenaCuva, setIzmenaCuva] = useState(false);

  const ucitaj = () => {
    Promise.all([getCenovnik(), getTipoviIspita()])
      .then(([listaCenovnika, tipovi]) => {
        setCenovnici(listaCenovnika);
        // predloži prvi slobodan datum da se ne preklapa sa postojećim cenovnicima
        setDatumOd(sledeciSlobodanDatum(listaCenovnika, danas));
        // cene prepopuni iz trenutno važećih (getTipoviIspita vraća cenu iz važećeg cenovnika)
        setStavke(
          tipovi.map((t) => ({
            tipIspitaId: t.idTipIspita,
            naziv: t.naziv,
            cena: t.cena ?? '',
          })),
        );
      })
      .catch((err) => setGreska(izvuciPoruku(err, 'Neuspešno učitavanje cenovnika.')));
  };

  useEffect(ucitaj, []);

  const promeniCenu = (tipIspitaId, vrednost) => {
    setStavke((prethodne) =>
      prethodne.map((s) => (s.tipIspitaId === tipIspitaId ? { ...s, cena: vrednost } : s)),
    );
  };

  // kreiranje dozvoljeno tek kad je 'Važi od' zadat i sve cene pozitivne
  const validno =
    !!datumOd &&
    (!datumDo || datumDo >= datumOd) &&
    stavke.length > 0 &&
    stavke.every((s) => s.cena !== '' && s.cena !== null && Number(s.cena) > 0);

  const sacuvaj = async () => {
    setGreska('');
    setUspeh('');
    setCuva(true);
    try {
      const telo = {
        datumOd: datumOd || null,
        datumDo: datumDo || null,
        stavke: stavke.map((s) => ({ tipIspitaId: s.tipIspitaId, cena: Number(s.cena) })),
      };
      const kreiran = await kreirajCenovnik(telo);
      setCenovnici((prethodni) => [...prethodni, kreiran]);
      setUspeh(`Kreiran je novi cenovnik #${kreiran.idCenovnik} (važi od ${formatDatum(kreiran.datumOd)}).`);
    } catch (err) {
      setGreska(izvuciPoruku(err, 'Kreiranje cenovnika nije uspelo.'));
    } finally {
      setCuva(false);
    }
  };

  // učitava samo listu cenovnika (bez diranja forme za novu verziju)
  const osveziListu = () =>
    getCenovnik()
      .then(setCenovnici)
      .catch((err) => setGreska(izvuciPoruku(err, 'Neuspešno učitavanje cenovnika.')));

  // otvara inline izmenu za dati (nevažeći) cenovnik
  const pocniIzmenu = (cenovnik) => {
    setGreska('');
    setUspeh('');
    setIzmenaId(cenovnik.idCenovnik);
    setIzmenaOd(cenovnik.datumOd ?? '');
    setIzmenaDo(cenovnik.datumDo ?? '');
    setIzmenaStavke(
      cenovnik.stavke.map((s) => ({ tipIspitaId: s.tipIspitaId, naziv: s.naziv, cena: s.cena ?? '' })),
    );
  };

  const otkaziIzmenu = () => {
    setIzmenaId(null);
    setIzmenaStavke([]);
  };

  const promeniIzmenuCenu = (tipIspitaId, vrednost) => {
    setIzmenaStavke((prethodne) =>
      prethodne.map((s) => (s.tipIspitaId === tipIspitaId ? { ...s, cena: vrednost } : s)),
    );
  };

  // izmena dozvoljena kad je period konzistentan i sve cene pozitivne
  const izmenaValidna =
    (!izmenaDo || !izmenaOd || izmenaDo >= izmenaOd) &&
    izmenaStavke.length > 0 &&
    izmenaStavke.every((s) => s.cena !== '' && s.cena !== null && Number(s.cena) > 0);

  const sacuvajIzmenu = async () => {
    setGreska('');
    setUspeh('');
    setIzmenaCuva(true);
    try {
      const telo = {
        datumOd: izmenaOd || null,
        datumDo: izmenaDo || null,
        stavke: izmenaStavke.map((s) => ({ tipIspitaId: s.tipIspitaId, cena: Number(s.cena) })),
      };
      const izmenjen = await izmeniCenovnik(izmenaId, telo);
      setUspeh(`Cenovnik #${izmenjen.idCenovnik} je izmenjen.`);
      otkaziIzmenu();
      await osveziListu();
    } catch (err) {
      setGreska(izvuciPoruku(err, 'Izmena cenovnika nije uspela.'));
    } finally {
      setIzmenaCuva(false);
    }
  };

  const obrisi = async (cenovnik) => {
    const potvrda = window.confirm(`Obrisati cenovnik #${cenovnik.idCenovnik}?`);
    if (!potvrda) return;
    setGreska('');
    setUspeh('');
    try {
      await obrisiCenovnik(cenovnik.idCenovnik);
      setUspeh(`Cenovnik #${cenovnik.idCenovnik} je obrisan.`);
      if (izmenaId === cenovnik.idCenovnik) otkaziIzmenu();
      await osveziListu();
    } catch (err) {
      setGreska(izvuciPoruku(err, 'Brisanje cenovnika nije uspelo.'));
    }
  };

  const istorija = [...cenovnici].sort(poNajnovijem);

  return (
    <>
      <AdminHeader title="Cenovnik" subtitle="Nova verzija cenovnika i istorija cena po tipu ispita" />
      <div className="p-gutter">
        <div className="max-w-3xl mx-auto flex flex-col gap-lg">
          <Poruka tip="success" onZatvori={() => setUspeh('')}>
            {uspeh}
          </Poruka>
          <Poruka onZatvori={() => setGreska('')}>{greska}</Poruka>

          {/* Nova verzija cenovnika */}
          <Card className="p-md flex flex-col gap-md">
            <div className="flex items-center gap-sm">
              <div className="w-10 h-10 rounded-lg bg-primary-container text-on-primary-container flex items-center justify-center shrink-0">
                <Icon name="add" />
              </div>
              <div>
                <h3 className="font-headline-md text-headline-md text-primary">Novi cenovnik</h3>
                <p className="font-caption text-caption text-on-surface-variant">
                  Zadaj period važenja i cene — kreira se nova verzija.
                </p>
              </div>
            </div>

            {/* Period važenja */}
            <div className="grid grid-cols-1 sm:grid-cols-2 gap-md">
              <Field label="Važi od" htmlFor="novi-od">
                <Input
                  id="novi-od"
                  type="date"
                  value={datumOd}
                  onChange={(e) => setDatumOd(e.target.value)}
                />
              </Field>
              <Field label="Važi do (opciono)" htmlFor="novi-do">
                <Input
                  id="novi-do"
                  type="date"
                  min={datumOd || undefined}
                  value={datumDo}
                  onChange={(e) => setDatumDo(e.target.value)}
                />
              </Field>
            </div>

            {/* Cene po tipu ispita */}
            <div className="flex flex-col gap-sm">
              <h4 className="font-label-md text-label-md text-on-surface-variant uppercase tracking-wider">
                Cene po tipu ispita
              </h4>
              {stavke.length === 0 ? (
                <p className="font-caption text-caption text-on-surface-variant">
                  Nema tipova ispita. Dodaj tip ispita (na stranici Termini) da bi mogao da zadaš
                  cenu.
                </p>
              ) : (
                stavke.map((stavka) => (
                  <div
                    key={stavka.tipIspitaId}
                    className="flex items-center gap-sm border-b border-surface-container-high last:border-b-0 pb-sm last:pb-0"
                  >
                    <div className="flex-1">
                      <p className="font-body-md text-body-md text-on-surface">
                        {nazivVrsteIspita(stavka.naziv)}
                      </p>
                    </div>
                    <div className="w-40 shrink-0">
                      <Input
                        type="number"
                        min="0"
                        step="100"
                        value={stavka.cena ?? ''}
                        aria-label={`Cena za ${stavka.naziv}`}
                        onChange={(e) => promeniCenu(stavka.tipIspitaId, e.target.value)}
                      />
                    </div>
                  </div>
                ))
              )}
            </div>

            <div className="flex justify-end border-t border-outline-variant pt-md">
              <Button icon="save" disabled={!validno || cuva} onClick={sacuvaj}>
                Sačuvaj novi cenovnik
              </Button>
            </div>
          </Card>

          {/* Istorija cenovnika (read-only) */}
          <div className="flex flex-col gap-md">
            <h3 className="font-headline-md text-headline-md text-primary">Istorija cenovnika</h3>
            {istorija.length === 0 ? (
              <Card className="p-lg text-center font-body-md text-body-md text-on-surface-variant">
                Još nema definisanih cenovnika.
              </Card>
            ) : (
              istorija.map((cenovnik) => {
                const vazeci = vaziNaDatum(cenovnik, danas);
                const uIzmeni = izmenaId === cenovnik.idCenovnik;
                return (
                  <Card key={cenovnik.idCenovnik} className="p-md flex flex-col gap-sm">
                    <div className="flex items-center gap-sm">
                      <div className="w-10 h-10 rounded-lg bg-secondary-container text-primary-container flex items-center justify-center shrink-0">
                        <Icon name="sell" />
                      </div>
                      <div className="flex-1">
                        <h4 className="font-headline-md text-headline-md text-primary">
                          Cenovnik #{cenovnik.idCenovnik}
                        </h4>
                        <p className="font-caption text-caption text-on-surface-variant">
                          Važi: {cenovnik.datumOd ? formatDatum(cenovnik.datumOd) : '—'} –{' '}
                          {cenovnik.datumDo ? formatDatum(cenovnik.datumDo) : '∞'}
                        </p>
                      </div>
                      {vazeci ? (
                        <span className="shrink-0 px-sm py-xs rounded-full bg-primary-container text-on-primary-container font-label-md text-label-md">
                          Važeći
                        </span>
                      ) : (
                        // nevažeći (budući/istekli) cenovnik: admin ga može izmeniti ili obrisati
                        !uIzmeni && (
                          <div className="flex items-center gap-xs shrink-0">
                            <Button
                              variant="ghost"
                              size="sm"
                              icon="edit"
                              onClick={() => pocniIzmenu(cenovnik)}
                            >
                              Izmeni
                            </Button>
                            <Button
                              variant="danger-outline"
                              size="sm"
                              icon="delete"
                              onClick={() => obrisi(cenovnik)}
                            >
                              Obriši
                            </Button>
                          </div>
                        )
                      )}
                    </div>

                    {uIzmeni ? (
                      // inline forma za izmenu perioda i cena
                      <div className="flex flex-col gap-md border-t border-outline-variant pt-md">
                        <div className="grid grid-cols-1 sm:grid-cols-2 gap-md">
                          <Field label="Važi od" htmlFor={`izmena-od-${cenovnik.idCenovnik}`}>
                            <Input
                              id={`izmena-od-${cenovnik.idCenovnik}`}
                              type="date"
                              value={izmenaOd}
                              onChange={(e) => setIzmenaOd(e.target.value)}
                            />
                          </Field>
                          <Field label="Važi do (opciono)" htmlFor={`izmena-do-${cenovnik.idCenovnik}`}>
                            <Input
                              id={`izmena-do-${cenovnik.idCenovnik}`}
                              type="date"
                              min={izmenaOd || undefined}
                              value={izmenaDo}
                              onChange={(e) => setIzmenaDo(e.target.value)}
                            />
                          </Field>
                        </div>
                        <div className="flex flex-col gap-sm">
                          {izmenaStavke.map((stavka) => (
                            <div
                              key={stavka.tipIspitaId}
                              className="flex items-center gap-sm border-b border-surface-container-high last:border-b-0 pb-sm last:pb-0"
                            >
                              <p className="flex-1 font-body-md text-body-md text-on-surface">
                                {nazivVrsteIspita(stavka.naziv)}
                              </p>
                              <div className="w-40 shrink-0">
                                <Input
                                  type="number"
                                  min="0"
                                  step="100"
                                  value={stavka.cena ?? ''}
                                  aria-label={`Cena za ${stavka.naziv}`}
                                  onChange={(e) => promeniIzmenuCenu(stavka.tipIspitaId, e.target.value)}
                                />
                              </div>
                            </div>
                          ))}
                        </div>
                        <div className="flex justify-end gap-sm border-t border-outline-variant pt-md">
                          <Button variant="ghost" onClick={otkaziIzmenu} disabled={izmenaCuva}>
                            Otkaži
                          </Button>
                          <Button
                            icon="save"
                            disabled={!izmenaValidna || izmenaCuva}
                            onClick={sacuvajIzmenu}
                          >
                            Sačuvaj izmene
                          </Button>
                        </div>
                      </div>
                    ) : (
                      <div className="flex flex-col gap-xs">
                        {cenovnik.stavke.length === 0 ? (
                          <p className="font-caption text-caption text-on-surface-variant">
                            Nema stavki u ovom cenovniku.
                          </p>
                        ) : (
                          cenovnik.stavke.map((stavka) => (
                            <div
                              key={stavka.tipIspitaId}
                              className="flex items-center justify-between border-b border-surface-container-high last:border-b-0 pb-xs last:pb-0"
                            >
                              <p className="font-body-md text-body-md text-on-surface">
                                {nazivVrsteIspita(stavka.naziv)}
                              </p>
                              <p className="font-body-md text-body-md font-semibold text-on-surface">
                                {formatCena(stavka.cena)}
                              </p>
                            </div>
                          ))
                        )}
                      </div>
                    )}
                  </Card>
                );
              })
            )}
          </div>

          <p className="font-caption text-caption text-on-surface-variant flex items-start gap-xs">
            <Icon name="info" className="text-[16px] mt-[1px]" />
            Cena se određuje po datumu prijave — svaka nova prijava (i njen ukupan iznos / uplatnica)
            koristi cenovnik koji važi na taj datum, a zatim zadržava tu cenu.
          </p>
        </div>
      </div>
    </>
  );
}
