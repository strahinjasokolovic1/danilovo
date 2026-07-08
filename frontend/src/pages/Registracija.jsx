import { useState } from 'react';
import { Link, useNavigate } from 'react-router-dom';
import { registruj } from '../api/authApi';
import { izvuciPoruku } from '../utils/format';
import Card from '../components/ui/Card';
import Button from '../components/ui/Button';
import { Field, Input } from '../components/ui/Field';
import Poruka from '../components/Poruka';

const PRAZNA_FORMA = {
  ime: '',
  prezime: '',
  email: '',
  username: '',
  password: '',
  potvrdaLozinke: '',
};

export default function Registracija() {
  const [forma, setForma] = useState(PRAZNA_FORMA);
  const [greska, setGreska] = useState('');
  const [salje, setSalje] = useState(false);
  const navigate = useNavigate();

  const promeni = (event) => {
    setForma({ ...forma, [event.target.name]: event.target.value });
  };

  const posalji = async (event) => {
    event.preventDefault();
    setGreska('');
    if (forma.password !== forma.potvrdaLozinke) {
      setGreska('Lozinka i potvrda lozinke se ne poklapaju.');
      return;
    }
    setSalje(true);
    try {
      const { potvrdaLozinke, ...podaci } = forma;
      await registruj(podaci);
      navigate('/login', {
        state: { poruka: 'Registracija je uspešna. Prijavite se svojim nalogom.' },
      });
    } catch (err) {
      setGreska(izvuciPoruku(err, 'Registracija nije uspela.'));
    } finally {
      setSalje(false);
    }
  };

  return (
    <div className="w-full max-w-container-max mx-auto px-gutter py-xl flex justify-center">
      <div className="w-full max-w-lg flex flex-col gap-md">
        <div className="text-center flex flex-col gap-xs">
          <h1 className="font-headline-lg text-headline-lg text-primary">Registracija kandidata</h1>
          <p className="font-body-md text-body-md text-on-surface-variant">
            Kreirajte nalog kako biste se prijavili za probne prijemne ispite.
          </p>
        </div>

        <Poruka onZatvori={() => setGreska('')}>{greska}</Poruka>

        <Card as="form" onSubmit={posalji} className="p-lg flex flex-col gap-md">
          <div className="grid grid-cols-1 sm:grid-cols-2 gap-md">
            <Field label="Ime" htmlFor="ime">
              <Input id="ime" name="ime" value={forma.ime} onChange={promeni} required autoFocus />
            </Field>
            <Field label="Prezime" htmlFor="prezime">
              <Input id="prezime" name="prezime" value={forma.prezime} onChange={promeni} required />
            </Field>
          </div>
          <Field
            label="E-mail"
            htmlFor="email"
            hint="Na ovu adresu stiže uplatnica nakon prijave termina."
          >
            <Input
              id="email"
              name="email"
              type="email"
              value={forma.email}
              onChange={promeni}
              required
            />
          </Field>
          <Field label="Korisničko ime" htmlFor="username">
            <Input id="username" name="username" value={forma.username} onChange={promeni} required />
          </Field>
          <div className="grid grid-cols-1 sm:grid-cols-2 gap-md">
            <Field label="Lozinka" htmlFor="password">
              <Input
                id="password"
                name="password"
                type="password"
                value={forma.password}
                onChange={promeni}
                required
              />
            </Field>
            <Field label="Potvrda lozinke" htmlFor="potvrdaLozinke">
              <Input
                id="potvrdaLozinke"
                name="potvrdaLozinke"
                type="password"
                value={forma.potvrdaLozinke}
                onChange={promeni}
                required
              />
            </Field>
          </div>
          <Button type="submit" size="lg" className="w-full" disabled={salje}>
            {salje ? 'Registrovanje…' : 'Registruj se'}
          </Button>
        </Card>

        <p className="text-center font-body-md text-body-md text-on-surface-variant">
          Već imate nalog?{' '}
          <Link to="/login" className="text-primary font-label-md hover:underline">
            Prijavite se
          </Link>
        </p>
      </div>
    </div>
  );
}
