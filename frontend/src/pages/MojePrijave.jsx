import { useEffect, useState } from 'react';
import { Link, useLocation, useNavigate } from 'react-router-dom';
import { getMojePrijave, otkaziPrijavu } from '../api/prijavaApi';
import { useAuth } from '../context/AuthContext';
import {
  VRSTA_ISPITA_LABELE,
  STATUS_LABELE,
  formatDatum,
  formatVreme,
  formatDatumVreme,
  formatCena,
  izvuciPoruku,
} from '../utils/format';
import { STATUS_BADGE, STATUS_BADGE_DEFAULT } from '../utils/statusStyle';
import Card from '../components/ui/Card';
import Button from '../components/ui/Button';
import Badge from '../components/ui/Badge';
import Icon from '../components/ui/Icon';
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
                {/* Zaglavlje prijave */}
                <div className="flex flex-wrap justify-between items-center gap-sm p-md border-b border-surface-container-high bg-surface-container-low">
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
                      {prijava.stavke.map((stavka) => (
                        <tr key={stavka.idStavka} className="border-b border-surface-container-high last:border-b-0">
                          <td className="py-sm px-md">{VRSTA_ISPITA_LABELE[stavka.termin.vrstaIspita]}</td>
                          <td className="py-sm px-md text-on-surface-variant">
                            {formatDatum(stavka.termin.datum)} u {formatVreme(stavka.termin.vremePocetka)}
                          </td>
                          <td className="py-sm px-md text-right">{formatCena(stavka.cena)}</td>
                        </tr>
                      ))}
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
                  {prijava.status === 'NA_CEKANJU' && (
                    <div className="flex gap-sm">
                      <Button
                        variant="outline"
                        size="sm"
                        icon="receipt_long"
                        onClick={() =>
                          navigate('/uplatnica', { state: { prijava } })
                        }
                      >
                        Uplatnica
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
                </div>
              </Card>
            ))}
          </div>
        )}

        <p className="font-caption text-caption text-on-surface-variant">
          Prijava se može otkazati samo dok je na čekanju (dok uplata nije evidentirana).
        </p>
      </section>
    </div>
  );
}
