import { useEffect, useState } from 'react';
import { Link, useNavigate } from 'react-router-dom';
import { getTermini } from '../api/terminApi';
import { useAuth } from '../context/AuthContext';
import { formatDatum, formatVreme, izvuciPoruku, nazivVrsteIspita } from '../utils/format';
import Card from '../components/ui/Card';
import Button from '../components/ui/Button';
import Badge from '../components/ui/Badge';
import Icon from '../components/ui/Icon';
import Poruka from '../components/Poruka';

export default function Home() {
  const [termini, setTermini] = useState([]);
  const [greska, setGreska] = useState('');
  const [ucitava, setUcitava] = useState(true);
  const [filterTipa, setFilterTipa] = useState('');
  const { jeKandidat } = useAuth();
  const navigate = useNavigate();

  useEffect(() => {
    let aktivno = true;
    getTermini()
      .then((listaTermina) => {
        if (aktivno) {
          setTermini(listaTermina);
        }
      })
      .catch((err) => {
        if (aktivno) {
          setGreska(izvuciPoruku(err, 'Neuspešno učitavanje termina.'));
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
  }, []);

  const prikazaniTermini = filterTipa
    ? termini.filter((termin) => String(termin.tipIspitaId) === filterTipa)
    : termini;
  const tipoviZaFilter = Array.from(
    new Map(termini.map((termin) => [termin.tipIspitaId, termin.vrstaIspita])).entries(),
  );

  const kaPrijavi = () => navigate(jeKandidat ? '/nova-prijava' : '/registracija');

  return (
    <div className="flex flex-col items-center w-full pb-xl">
      <section className="w-full bg-surface-container-lowest">
        <div className="py-xl px-gutter flex flex-col lg:flex-row items-start justify-between max-w-container-max mx-auto gap-lg">
          <div className="flex-1 flex flex-col gap-md items-start max-w-2xl">
            <h1 className="font-display-lg text-headline-lg-mobile md:text-display-lg text-primary">
              Prijava za probni prijemni ispit
            </h1>
            <p className="font-body-lg text-body-lg text-on-surface-variant">
              Registrujte se, filtrirajte termine, kreirajte prijavu i pratite njen status.
            </p>
            <div className="flex flex-wrap gap-sm mt-sm">
              <Button size="lg" onClick={kaPrijavi}>
                {jeKandidat ? 'Napravi prijavu' : 'Registruj se'}
              </Button>
              <Link to="/login">
                <Button variant="outline" size="lg">
                  Prijava
                </Button>
              </Link>
            </div>
          </div>

          <Card className="flex-1 w-full max-w-xl p-lg">
            <p className="font-body-md text-body-md text-on-surface-variant">
              Registruj nalog, izaberi termin, potvrdi prijavu i prati njen status.
            </p>
          </Card>
        </div>
      </section>

      <section className="w-full max-w-container-max mx-auto py-xl px-gutter flex flex-col gap-lg">
        <div className="flex flex-col gap-sm md:flex-row md:items-end md:justify-between">
          <div>
            <h2 className="font-headline-lg text-headline-md md:text-headline-lg text-primary">Termini</h2>
            <p className="font-body-md text-body-md text-on-surface-variant">
              Izaberite termin i nastavite sa prijavom.
            </p>
          </div>
          <div className="flex flex-wrap gap-xs" role="group" aria-label="Filter po vrsti ispita">
            {[
              { vrednost: '', labela: 'Svi' },
              ...tipoviZaFilter.map(([id, naziv]) => ({ vrednost: String(id), labela: nazivVrsteIspita(naziv) })),
            ].map((opcija) => {
              const aktivan = filterTipa === opcija.vrednost;
              return (
                <button
                  key={opcija.vrednost || 'svi'}
                  type="button"
                  onClick={() => setFilterTipa(opcija.vrednost)}
                  aria-pressed={aktivan}
                  className={`px-md py-xs rounded-full font-label-md text-label-md border transition-colors ${
                    aktivan
                      ? 'bg-primary-container text-on-primary border-primary-container'
                      : 'bg-surface-container-lowest text-secondary border-outline-variant hover:text-primary'
                  }`}
                >
                  {opcija.labela}
                </button>
              );
            })}
          </div>
        </div>

        <Poruka onZatvori={() => setGreska('')}>{greska}</Poruka>

        {ucitava ? (
          <p className="text-center text-on-surface-variant">Učitavanje termina…</p>
        ) : prikazaniTermini.length === 0 ? (
          <Card className="p-lg text-center text-on-surface-variant">
            Trenutno nema dostupnih termina za izabrani filter.
          </Card>
        ) : (
          <Card className="overflow-hidden">
            <div className="overflow-x-auto">
              <table className="w-full text-left border-collapse min-w-[640px]">
                <thead>
                  <tr className="bg-surface-container-low border-b border-outline-variant">
                    <th className="p-md font-label-md text-label-md text-on-surface uppercase tracking-wider">Datum</th>
                    <th className="p-md font-label-md text-label-md text-on-surface uppercase tracking-wider">Tip</th>
                    <th className="p-md font-label-md text-label-md text-on-surface uppercase tracking-wider">Vreme</th>
                    <th className="p-md font-label-md text-label-md text-on-surface uppercase tracking-wider">Sala</th>
                    <th className="p-md font-label-md text-label-md text-on-surface uppercase tracking-wider">Status</th>
                    <th className="p-md font-label-md text-label-md text-on-surface uppercase tracking-wider text-right">Akcija</th>
                  </tr>
                </thead>
                <tbody>
                  {prikazaniTermini.map((termin) => (
                    <tr key={termin.idTermin} className="border-b border-outline-variant last:border-b-0 hover:bg-surface-bright transition-colors">
                      <td className="p-md font-body-md text-body-md text-on-surface">{formatDatum(termin.datum)}</td>
                      <td className="p-md font-body-md text-body-md text-on-surface">
                        {nazivVrsteIspita(termin.vrstaIspita)}
                      </td>
                      <td className="p-md font-body-md text-body-md text-on-surface">{formatVreme(termin.vremePocetka)}</td>
                      <td className="p-md font-body-md text-body-md text-on-surface-variant">{termin.adresa}</td>
                      <td className="p-md">
                        <Badge className="bg-success-container text-on-success-container">Otvoren</Badge>
                      </td>
                      <td className="p-md text-right">
                        <button onClick={kaPrijavi} className="text-primary font-label-md text-label-md hover:underline">
                          {jeKandidat ? 'Prijavi se' : 'Registruj se'}
                        </button>
                      </td>
                    </tr>
                  ))}
                </tbody>
              </table>
            </div>
          </Card>
        )}

        <p className="text-center font-body-md text-body-md text-on-surface-variant">
          Imate nalog?{' '}
          <Link to="/login" className="text-primary font-label-md hover:underline">
            Prijavite se
          </Link>{' '}
          ili{' '}
          <Link to="/registracija" className="text-primary font-label-md hover:underline">
            otvorite novi nalog
          </Link>
          .
        </p>
      </section>
    </div>
  );
}
