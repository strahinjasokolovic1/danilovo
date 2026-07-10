import { useEffect, useState } from 'react';
import { Link, useLocation, useNavigate } from 'react-router-dom';
import { getMojePrijave, otkaziPrijavu, priloziUplatu, preuzmiDokaz } from '../api/prijavaApi';
import { useAuth } from '../context/AuthContext';
import {
  STATUS_LABELE,
  formatDatum,
  formatVreme,
  formatDatumVreme,
  formatCena,
  izvuciPoruku,
  nazivVrsteIspita,
} from '../utils/format';
import { STATUS_BADGE, STATUS_BADGE_DEFAULT } from '../utils/statusStyle';
import Card from '../components/ui/Card';
import Button from '../components/ui/Button';
import Badge from '../components/ui/Badge';
import Icon from '../components/ui/Icon';
import { Field, Input } from '../components/ui/Field';
import Poruka from '../components/Poruka';

function StatusBadge({ status }) {
  const stil = STATUS_BADGE[status] ?? STATUS_BADGE_DEFAULT;
  return (
    <Badge className={stil.className} icon={stil.icon}>
      {STATUS_LABELE[status] ?? status}
    </Badge>
  );
}

export default function MojePrijave() {
  const [prijave, setPrijave] = useState([]);
  const [greska, setGreska] = useState('');
  const [uspeh, setUspeh] = useState(useLocation().state?.poruka ?? '');
  const [ucitava, setUcitava] = useState(true);
  // id prijave za koju je otvorena forma za prilaganje dokaza (null = nijedna)
  const [uploadId, setUploadId] = useState(null);
  const [banka, setBanka] = useState('');
  const [fajl, setFajl] = useState(null);
  const [salje, setSalje] = useState(false);
  const { korisnik } = useAuth();
  const navigate = useNavigate();

  const ucitaj = () => {
    setUcitava(true);
    getMojePrijave()
      .then(setPrijave)
      .catch((err) => setGreska(izvuciPoruku(err, 'Neuspešno učitavanje prijava.')))
      .finally(() => setUcitava(false));
  };

  useEffect(ucitaj, []);

  const otkazi = async (prijava) => {
    const potvrda = window.confirm(
      `Da li ste sigurni da želite da otkažete prijavu br. ${prijava.idPrijava}?`,
    );
    if (!potvrda) {
      return;
    }
    setGreska('');
    setUspeh('');
    try {
      await otkaziPrijavu(prijava.idPrijava);
      setUspeh(`Prijava br. ${prijava.idPrijava} je otkazana.`);
      ucitaj();
    } catch (err) {
      setGreska(izvuciPoruku(err, 'Otkazivanje nije uspelo.'));
    }
  };

  const obrisiDraft = async (prijava) => {
    const potvrda = window.confirm(
      `Da li ste sigurni da želite da obrišete nedovršenu prijavu br. ${prijava.idPrijava}?`,
    );
    if (!potvrda) {
      return;
    }
    setGreska('');
    setUspeh('');
    try {
      await otkaziPrijavu(prijava.idPrijava);
      setUspeh(`Nedovršena prijava br. ${prijava.idPrijava} je obrisana.`);
      ucitaj();
    } catch (err) {
      setGreska(izvuciPoruku(err, 'Brisanje nije uspelo.'));
    }
  };

  const otvoriUpload = (prijava) => {
    setUploadId(prijava.idPrijava);
    setBanka('');
    setFajl(null);
    setGreska('');
    setUspeh('');
  };

  const zatvoriUpload = () => {
    setUploadId(null);
    setBanka('');
    setFajl(null);
  };

  const posaljiDokaz = async (prijava) => {
    if (!fajl) {
      setGreska('Izaberite fajl (PDF ili sliku) kao dokaz o uplati.');
      return;
    }
    if (!banka.trim()) {
      setGreska('Unesite naziv banke.');
      return;
    }
    setSalje(true);
    setGreska('');
    setUspeh('');
    try {
      await priloziUplatu(prijava.idPrijava, fajl, banka.trim());
      setUspeh(
        `Dokaz o uplati za prijavu #${prijava.idPrijava} je poslat — čeka proveru administratora.`,
      );
      zatvoriUpload();
      ucitaj();
    } catch (err) {
      setGreska(izvuciPoruku(err, 'Slanje dokaza nije uspelo.'));
    } finally {
      setSalje(false);
    }
  };

  const pregledajDokaz = async (prijava) => {
    setGreska('');
    try {
      const blob = await preuzmiDokaz(prijava.idPrijava);
      const url = URL.createObjectURL(blob);
      window.open(url, '_blank', 'noopener');
      setTimeout(() => URL.revokeObjectURL(url), 60000);
    } catch (err) {
      setGreska(izvuciPoruku(err, 'Preuzimanje dokaza nije uspelo.'));
    }
  };

  return (
    <div className="w-full max-w-container-max mx-auto px-gutter py-lg flex flex-col gap-lg">
      {/* Profil kandidata */}
      <Card className="p-md flex flex-col sm:flex-row justify-between items-start sm:items-center gap-sm">
        <div className="flex items-center gap-md">
          <div className="w-16 h-16 rounded-[9999px] bg-primary-container text-on-primary flex items-center justify-center text-headline-md font-headline-md font-bold shrink-0">
            {korisnik?.ime?.[0] ?? 'K'}
          </div>
          <div>
            <h1 className="font-headline-md text-headline-md text-on-surface">
              {korisnik?.ime} {korisnik?.prezime}
            </h1>
            <p className="font-body-md text-body-md text-on-surface-variant">Kandidat</p>
          </div>
        </div>
        <Button icon="add" onClick={() => navigate('/nova-prijava')}>
          Nova prijava
        </Button>
      </Card>

      <Poruka tip="success" onZatvori={() => setUspeh('')}>
        {uspeh}
      </Poruka>
      <Poruka onZatvori={() => setGreska('')}>{greska}</Poruka>

      <section className="flex flex-col gap-sm">
        <h2 className="font-headline-md text-headline-md text-on-surface">Moje prijave</h2>

        {ucitava ? (
          <p className="text-on-surface-variant">Učitavanje…</p>
        ) : prijave.length === 0 ? (
          <Card className="p-lg flex flex-col items-center text-center gap-sm">
            <Icon name="assignment" className="text-[40px] text-on-surface-variant" />
            <p className="font-body-md text-body-md text-on-surface-variant">
              Još nemate nijednu prijavu.
            </p>
            <Link to="/nova-prijava">
              <Button icon="add">Prijavi se za termin</Button>
            </Link>
          </Card>
        ) : (
          <div className="flex flex-col gap-md">
            {prijave.map((prijava) => (
              <Card key={prijava.idPrijava} className="overflow-hidden">
                {/* Zaglavlje prijave — draft je klikabilan i vodi na nastavak */}
                <div
                  className={`flex flex-wrap justify-between items-center gap-sm p-md border-b border-surface-container-high bg-surface-container-low ${
                    prijava.status === 'U_KREIRANJU' ? 'cursor-pointer hover:bg-surface-container' : ''
                  }`}
                  onClick={
                    prijava.status === 'U_KREIRANJU'
                      ? () => navigate(`/prijava/${prijava.idPrijava}`)
                      : undefined
                  }
                >
                  <div className="flex items-center gap-sm">
                    <span className="font-label-md text-label-md text-on-surface">
                      Prijava #{prijava.idPrijava}
                    </span>
                    <span className="font-caption text-caption text-on-surface-variant">
                      {formatDatumVreme(prijava.datumPrijave)}
                    </span>
                  </div>
                  <StatusBadge status={prijava.status} />
                </div>

                {/* Stavke */}
                <div className="overflow-x-auto">
                  <table className="w-full text-left border-collapse min-w-[520px]">
                    <thead className="bg-surface-container-low border-b border-surface-container-high">
                      <tr>
                        <th className="py-sm px-md font-label-md text-label-md text-on-surface-variant uppercase tracking-wider">
                          Predmet
                        </th>
                        <th className="py-sm px-md font-label-md text-label-md text-on-surface-variant uppercase tracking-wider">
                          Datum
                        </th>
                        <th className="py-sm px-md font-label-md text-label-md text-on-surface-variant uppercase tracking-wider text-right">
                          Cena
                        </th>
                      </tr>
                    </thead>
                    <tbody className="font-body-md text-body-md text-on-surface">
                      {prijava.stavke.length === 0 ? (
                        <tr>
                          <td colSpan={3} className="py-md px-md text-center text-on-surface-variant">
                            Još nema izabranih ispita — kliknite „Nastavi“ da ih dodate.
                          </td>
                        </tr>
                      ) : (
                        prijava.stavke.map((stavka) => (
                          <tr key={stavka.idStavka} className="border-b border-surface-container-high last:border-b-0">
                            <td className="py-sm px-md">{nazivVrsteIspita(stavka.termin.vrstaIspita)}</td>
                            <td className="py-sm px-md text-on-surface-variant">
                              {formatDatum(stavka.termin.datum)} u {formatVreme(stavka.termin.vremePocetka)}
                            </td>
                            <td className="py-sm px-md text-right">{formatCena(stavka.cena)}</td>
                          </tr>
                        ))
                      )}
                    </tbody>
                  </table>
                </div>

                {/* Podnožje: ukupno + akcije */}
                <div className="flex flex-wrap justify-between items-center gap-sm p-md border-t border-surface-container-high">
                  <div className="font-body-md text-body-md text-on-surface-variant">
                    Ukupno:{' '}
                    <span className="font-headline-md text-headline-md text-primary-container align-middle">
                      {formatCena(prijava.ukupnaCena)}
                    </span>
                    {prijava.datumUplate && (
                      <span className="ml-md font-caption text-caption">
                        Uplaćeno: {formatDatumVreme(prijava.datumUplate)}
                      </span>
                    )}
                  </div>

                  {/* Akcije zavise od statusa */}
                  {prijava.status === 'U_KREIRANJU' && (
                    <div className="flex flex-wrap gap-sm">
                      <Button
                        variant="primary"
                        size="sm"
                        icon="edit"
                        onClick={() => navigate(`/prijava/${prijava.idPrijava}`)}
                      >
                        Nastavi
                      </Button>
                      <Button
                        variant="danger-outline"
                        size="sm"
                        icon="delete"
                        onClick={() => obrisiDraft(prijava)}
                      >
                        Obriši
                      </Button>
                    </div>
                  )}

                  {prijava.status === 'NA_CEKANJU' && (
                    <div className="flex flex-wrap gap-sm">
                      <Button
                        variant="outline"
                        size="sm"
                        icon="receipt_long"
                        onClick={() => navigate('/uplatnica', { state: { prijava } })}
                      >
                        Uplatnica
                      </Button>
                      <Button
                        variant="primary"
                        size="sm"
                        icon="upload_file"
                        onClick={() => otvoriUpload(prijava)}
                      >
                        Priloži dokaz
                      </Button>
                      <Button
                        variant="danger-outline"
                        size="sm"
                        icon="close"
                        onClick={() => otkazi(prijava)}
                      >
                        Otkaži
                      </Button>
                    </div>
                  )}

                  {prijava.status === 'NA_PROVERI' && (
                    <div className="flex flex-wrap items-center gap-sm">
                      <span className="font-caption text-caption text-on-surface-variant">
                        Dokaz priložen
                        {prijava.uplata?.nazivBanke ? ` · ${prijava.uplata.nazivBanke}` : ''} · čeka
                        proveru
                      </span>
                      <Button
                        variant="outline"
                        size="sm"
                        icon="visibility"
                        onClick={() => pregledajDokaz(prijava)}
                      >
                        Pregledaj dokaz
                      </Button>
                    </div>
                  )}

                  {prijava.status === 'ODBIJENA' && (
                    <span className="font-caption text-caption text-error flex items-center gap-xs">
                      <Icon name="block" className="text-[16px]" />
                      Uplata je odbijena.
                    </span>
                  )}
                </div>

                {/* Forma za prilaganje dokaza o uplati (samo za NA_CEKANJU) */}
                {uploadId === prijava.idPrijava && (
                  <div className="p-md border-t border-surface-container-high bg-surface-container-lowest flex flex-col gap-sm">
                    <h4 className="font-label-md text-label-md text-on-surface">Dokaz o uplati</h4>
                    <div className="grid grid-cols-1 sm:grid-cols-2 gap-sm">
                      <Field label="Naziv banke" htmlFor={`banka-${prijava.idPrijava}`}>
                        <Input
                          id={`banka-${prijava.idPrijava}`}
                          value={banka}
                          onChange={(e) => setBanka(e.target.value)}
                          placeholder="Npr. Poštanska štedionica"
                        />
                      </Field>
                      <Field label="Fajl (PDF ili slika)" htmlFor={`fajl-${prijava.idPrijava}`}>
                        <input
                          id={`fajl-${prijava.idPrijava}`}
                          type="file"
                          accept=".pdf,image/png,image/jpeg"
                          onChange={(e) => setFajl(e.target.files?.[0] ?? null)}
                          className="w-full text-body-md text-on-surface file:mr-sm file:py-xs file:px-sm file:rounded-lg file:border-0 file:bg-primary-container file:text-on-primary file:font-label-md file:cursor-pointer"
                        />
                      </Field>
                    </div>
                    <div className="flex justify-end gap-sm">
                      <Button variant="ghost" size="sm" onClick={zatvoriUpload}>
                        Odustani
                      </Button>
                      <Button
                        size="sm"
                        icon="send"
                        disabled={salje}
                        onClick={() => posaljiDokaz(prijava)}
                      >
                        Pošalji dokaz
                      </Button>
                    </div>
                  </div>
                )}
              </Card>
            ))}
          </div>
        )}

        <p className="font-caption text-caption text-on-surface-variant">
          Nedovršene prijave (u kreiranju) možete nastaviti ili obrisati. Prijava se može otkazati samo
          dok je na čekanju. Nakon uplate priložite dokaz — administrator ga proverava i odobrava ili
          odbija.
        </p>
      </section>
    </div>
  );
}
